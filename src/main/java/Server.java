import java.io.*;
import java.net.*;
import java.sql.*;
import com.sun.net.httpserver.*;

// Just ONE single file for the entire project Backend!
public class Server {
    
    // 1. Starts the Web Server
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", new MasterHandler());
        server.start();
        System.out.println("Super Simple Server running at http://localhost:8080/");
    }

    // 2. Handles everything (Web pages and Database data)
    static class MasterHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            OutputStream os = ex.getResponseBody();
            
            try {
                // ---> Part A: Send Website Files to User's browser
                if (!path.startsWith("/api/")) {
                    if (path.equals("/")) path = "/index.html";
                    File file = new File("src/main/webapp" + path);
                    
                    if (file.exists()) {
                        ex.sendResponseHeaders(200, file.length());
                        FileInputStream fs = new FileInputStream(file);
                        fs.transferTo(os);
                        fs.close();
                    } else {
                        ex.sendResponseHeaders(404, 0); // Not Found
                    }
                    os.close();
                    return;
                }

                // ---> Part B: Connect to Database
                String response = "[]";
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection db = DriverManager.getConnection("jdbc:mysql://localhost:3306/lost_and_found_db", "root", "harsu@9948");

                // ---> B-1: Save Item Request
                if (path.equals("/api/report")) {
                    String data = URLDecoder.decode(new String(ex.getRequestBody().readAllBytes()), "UTF-8");
                    
                    String type = getValue(data, "type");
                    String name = getValue(data, "itemName");
                    String cat = getValue(data, "category");
                    String loc = getValue(data, "location");
                    String date = getValue(data, "date");
                    String desc = getValue(data, "description");
                    String email = getValue(data, "contactEmail");
                    String mobile = getValue(data, "mobileNumber");
                    String address = getValue(data, "homeAddress");

                    String table = type.equals("lost") ? "lost_items" : "found_items";
                    String dateCol = type.equals("lost") ? "date_lost" : "date_found";
                    
                    String sql = "INSERT INTO " + table + " (item_name, category, description, location, " + dateCol + ", contact_email, mobile_number, home_address) VALUES (?,?,?,?,?,?,?,?)";
                    PreparedStatement st = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    st.setString(1, name); st.setString(2, cat); st.setString(3, desc); 
                    st.setString(4, loc); st.setString(5, date); st.setString(6, email);
                    st.setString(7, mobile); st.setString(8, address);
                    st.executeUpdate(); 
                    
                    ResultSet rsKey = st.getGeneratedKeys();
                    int generatedId = -1;
                    if (rsKey.next()) {
                        generatedId = rsKey.getInt(1);
                        matching_service.Matcher.processNewItem(generatedId, type);
                    }
                    
                    response = "{\"success\": true, \"id\": " + generatedId + ", \"type\": \"" + type + "\"}";
                }
                
                // ---> B-2: Get Items Request
                else if (path.equals("/api/items")) {
                    String type = getValue(ex.getRequestURI().getQuery(), "type");
                    if (type.equals("lost") || type.equals("found")) {
                        String table = type.equals("lost") ? "lost_items" : "found_items";
                        ResultSet rs = db.createStatement().executeQuery("SELECT * FROM " + table + " ORDER BY created_at DESC");
                        response = buildJson(rs, type, type.equals("lost") ? "date_lost" : "date_found");
                    }
                }
                
                // ---> B-2b: Get Single Item Request
                else if (path.equals("/api/item")) {
                    String type = getValue(ex.getRequestURI().getQuery(), "type");
                    String idStr = getValue(ex.getRequestURI().getQuery(), "id");
                    if (type != null && (type.equals("lost") || type.equals("found")) && idStr != null && !idStr.isEmpty()) {
                        int id = Integer.parseInt(idStr);
                        String table = type.equals("lost") ? "lost_items" : "found_items";
                        String dtCol = type.equals("lost") ? "date_lost" : "date_found";
                        PreparedStatement sel = db.prepareStatement("SELECT * FROM " + table + " WHERE id = ?");
                        sel.setInt(1, id);
                        ResultSet rs = sel.executeQuery();
                        String jsonRes = buildJson(rs, type, dtCol);
                        if (jsonRes.length() > 2) {
                            response = jsonRes.substring(1, jsonRes.length() - 1); // Extract json object from array
                        } else {
                            response = "{}";
                        }
                    }
                }
                
                // ---> B-2c: Edit Item Request
                else if (path.equals("/api/report/edit")) {
                    String data = URLDecoder.decode(new String(ex.getRequestBody().readAllBytes()), "UTF-8");
                    
                    String idStr = getValue(data, "id");
                    String type = getValue(data, "type");
                    String name = getValue(data, "itemName");
                    String cat = getValue(data, "category");
                    String loc = getValue(data, "location");
                    String date = getValue(data, "date");
                    String desc = getValue(data, "description");
                    String email = getValue(data, "contactEmail");
                    String mobile = getValue(data, "mobileNumber");
                    String address = getValue(data, "homeAddress");

                    if (!idStr.isEmpty() && (type.equals("lost") || type.equals("found"))) {
                        int id = Integer.parseInt(idStr);
                        String table = type.equals("lost") ? "lost_items" : "found_items";
                        String dateCol = type.equals("lost") ? "date_lost" : "date_found";
                        
                        String sql = "UPDATE " + table + " SET item_name=?, category=?, description=?, location=?, " + dateCol + "=?, contact_email=?, mobile_number=?, home_address=? WHERE id=?";
                        PreparedStatement st = db.prepareStatement(sql);
                        st.setString(1, name); st.setString(2, cat); st.setString(3, desc); 
                        st.setString(4, loc); st.setString(5, date); st.setString(6, email);
                        st.setString(7, mobile); st.setString(8, address); st.setInt(9, id);
                        st.executeUpdate(); 
                        
                        response = "{\"success\": true}";
                    }
                }
                
                // ---> B-3: Search Items Request
                else if (path.equals("/api/search")) {
                    String query = "%" + getValue(ex.getRequestURI().getQuery(), "q") + "%";
                    
                    PreparedStatement s1 = db.prepareStatement("SELECT *, 'lost' as type, date_lost as dt FROM lost_items WHERE item_name LIKE ? OR description LIKE ?");
                    s1.setString(1, query); s1.setString(2, query);
                    
                    PreparedStatement s2 = db.prepareStatement("SELECT *, 'found' as type, date_found as dt FROM found_items WHERE item_name LIKE ? OR description LIKE ?");
                    s2.setString(1, query); s2.setString(2, query);
                    
                    String r1 = buildJson(s1.executeQuery(), "lost", "dt");
                    String r2 = buildJson(s2.executeQuery(), "found", "dt");
                    
                    if (r1.length() > 2 && r2.length() > 2) response = r1.substring(0, r1.length() - 1) + "," + r2.substring(1);
                    else if (r1.length() > 2) response = r1;
                    else response = r2;
                }

                // ---> Admin: Matches List
                else if (path.equals("/api/admin/matches")) {
                    ResultSet rs = db.createStatement().executeQuery("SELECT * FROM item_matches ORDER BY created_at DESC");
                    StringBuilder json = new StringBuilder("[");
                    while (rs.next()) {
                        if (json.length() > 1) json.append(",");
                        json.append("{\"id\":").append(rs.getInt("id")).append(",");
                        json.append("\"lostItemId\":").append(rs.getInt("lost_item_id")).append(",");
                        json.append("\"foundItemId\":").append(rs.getInt("found_item_id")).append(",");
                        json.append("\"createdAt\":\"").append(rs.getString("created_at")).append("\"}");
                    }
                    response = json.append("]").toString();
                }
                
                // ---> Admin: Clear Item
                else if (path.equals("/api/admin/clear")) {
                    String data = URLDecoder.decode(new String(ex.getRequestBody().readAllBytes()), "UTF-8");
                    String idStr = getValue(data, "id");
                    String itemType = getValue(data, "type");
                    
                    if (!idStr.isEmpty() && !itemType.isEmpty()) {
                        int id = Integer.parseInt(idStr);
                        String srcTable = itemType.equals("lost") ? "lost_items" : "found_items";
                        
                        PreparedStatement sel = db.prepareStatement("SELECT * FROM " + srcTable + " WHERE id = ?");
                        sel.setInt(1, id);
                        ResultSet rs = sel.executeQuery();
                        if (rs.next()) {
                            PreparedStatement ins = db.prepareStatement(
                                "INSERT INTO cleared_items (item_name, category, description, location, contact_email, mobile_number, home_address, original_type) VALUES (?,?,?,?,?,?,?,?)"
                            );
                            ins.setString(1, rs.getString("item_name"));
                            ins.setString(2, rs.getString("category"));
                            ins.setString(3, rs.getString("description"));
                            ins.setString(4, rs.getString("location"));
                            ins.setString(5, rs.getString("contact_email"));
                            ins.setString(6, rs.getString("mobile_number"));
                            ins.setString(7, rs.getString("home_address"));
                            ins.setString(8, itemType);
                            ins.executeUpdate();
                            
                            PreparedStatement del = db.prepareStatement("DELETE FROM " + srcTable + " WHERE id = ?");
                            del.setInt(1, id);
                            del.executeUpdate();
                            
                            response = "{\"success\": true}";
                        }
                    }
                }
                
                // ---> Admin: Cleared List
                else if (path.equals("/api/admin/cleared_list")) {
                    ResultSet rs = db.createStatement().executeQuery("SELECT * FROM cleared_items ORDER BY date_cleared DESC");
                    StringBuilder json = new StringBuilder("[");
                    while (rs.next()) {
                        if (json.length() > 1) json.append(",");
                        json.append("{\"id\":").append(rs.getInt("id")).append(",");
                        json.append("\"itemName\":\"").append(clean(rs.getString("item_name"))).append("\",");
                        json.append("\"category\":\"").append(clean(rs.getString("category"))).append("\",");
                        json.append("\"originalType\":\"").append(clean(rs.getString("original_type"))).append("\",");
                        json.append("\"date\":\"").append(rs.getString("date_cleared")).append("\"}");
                    }
                    response = json.append("]").toString();
                }

                db.close();

                // Send response
                ex.sendResponseHeaders(200, response.length());
                os.write(response.getBytes());
                os.close();

            } catch (Exception e) {
                ex.sendResponseHeaders(500, 0); // Error
                os.close();
            }
        }
    }

    // Helper 1: Extract form inputs
    static String getValue(String text, String key) {
        if (text == null) return "";
        for (String pair : text.split("&")) {
            String[] parts = pair.split("=");
            if (parts.length == 2 && parts[0].equals(key)) return parts[1];
        }
        return "";
    }

    // Helper 2: Make JSON text
    static String buildJson(ResultSet rs, String type, String dtCol) throws Exception {
        String json = "[";
        while (rs.next()) {
            if (json.length() > 1) json += ",";
            json += "{\"id\":" + rs.getInt("id") + ",";
            json += "\"itemName\":\"" + clean(rs.getString("item_name")) + "\",";
            json += "\"category\":\"" + clean(rs.getString("category")) + "\",";
            json += "\"description\":\"" + clean(rs.getString("description")) + "\",";
            json += "\"location\":\"" + clean(rs.getString("location")) + "\",";
            json += "\"date\":\"" + rs.getString(dtCol) + "\",";
            json += "\"contactEmail\":\"" + clean(rs.getString("contact_email")) + "\",";
            json += "\"mobileNumber\":\"" + clean(rs.getString("mobile_number")) + "\",";
            json += "\"homeAddress\":\"" + clean(rs.getString("home_address")) + "\",";
            json += "\"type\":\"" + type + "\"}";
        }
        return json + "]";
    }
    
    // Helper 3: Clean text
    static String clean(String t) {
        return t != null ? t.replace("\"", "'").replace("\n", " ") : "";
    }
}
