package matching_service;

import java.sql.*;

public class Matcher {
    
    public static void processNewItem(int itemId, String type) {
        // Run this in a new thread so it doesn't block the HTTP request
        new Thread(() -> {
            try {
                System.out.println("[Matcher] Processing new " + type + " item ID: " + itemId);
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection db = DriverManager.getConnection("jdbc:mysql://localhost:3306/lost_and_found_db", "root", "harsu@9948")) {
                    
                    String oppositeTable = type.equals("lost") ? "found_items" : "lost_items";
                    String currentTable = type.equals("lost") ? "lost_items" : "found_items";
                    
                    // Fetch the current item details
                    PreparedStatement st = db.prepareStatement("SELECT * FROM " + currentTable + " WHERE id = ?");
                    st.setInt(1, itemId);
                    ResultSet rs = st.executeQuery();
                    
                    if (!rs.next()) return;
                    
                    String cat = rs.getString("category");
                    String desc = rs.getString("description");
                    String name = rs.getString("item_name");
                    String myMobile = rs.getString("mobile_number");
                    String myAddress = rs.getString("home_address");
                    
                    // Simple Match Logic: Same category AND (similar name OR similar description)
                    String qLabel = "%" + name + "%";
                    PreparedStatement matchSt = db.prepareStatement(
                        "SELECT * FROM " + oppositeTable + " WHERE category = ? AND (item_name LIKE ? OR description LIKE ?)"
                    );
                    matchSt.setString(1, cat);
                    matchSt.setString(2, qLabel);
                    matchSt.setString(3, qLabel);
                    
                    ResultSet matches = matchSt.executeQuery();
                    while (matches.next()) {
                        int oppositeId = matches.getInt("id");
                        String theirMobile = matches.getString("mobile_number");
                        String theirAddress = matches.getString("home_address");
                        
                        // Record the match
                        PreparedStatement insertMatch = db.prepareStatement(
                            "INSERT INTO item_matches (lost_item_id, found_item_id, match_score) VALUES (?, ?, ?)"
                        );
                        if (type.equals("lost")) {
                            insertMatch.setInt(1, itemId);
                            insertMatch.setInt(2, oppositeId);
                        } else {
                            insertMatch.setInt(1, oppositeId);
                            insertMatch.setInt(2, itemId);
                        }
                        insertMatch.setInt(3, 100);
                        insertMatch.executeUpdate();
                        
                        // Simulate Notification
                        System.out.println("\n=======================================================");
                        System.out.println("  *** MATCH DETECTED ***");
                        System.out.println("  Lost Item ID: " + (type.equals("lost") ? itemId : oppositeId));
                        System.out.println("  Found Item ID: " + (type.equals("found") ? itemId : oppositeId));
                        System.out.println("  Sending SMS to both parties to exchange details:");
                        System.out.println("   -> Party 1 Mobile: " + myMobile + " lives at " + myAddress);
                        System.out.println("   -> Party 2 Mobile: " + theirMobile + " lives at " + theirAddress);
                        System.out.println("=======================================================\n");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
