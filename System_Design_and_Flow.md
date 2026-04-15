# System Design and Architecture: Campus Lost and Found

This document provides a comprehensive overview of the design, technology stack, and functional data flow of the Campus Lost and Found web application.

---

## 1. Technology Stack (Tech Stack)

The system is built using a lightweight and standard Java Web architecture suitable for first-year college projects.

### Frontend (Client-Side)
- **HTML5:** Structures the web pages (Forms, Navigation, Lists).
- **CSS3:** Styles the components providing a clean and responsive user interface layout.
- **JavaScript (Vanilla):** Handles form submissions and dynamic data fetching using the modern `fetch()` API. It communicates with the backend asynchronously without reloading the page (AJAX concept).

### Backend (Server-Side)
- **Java (JDK 8+ / 17 / 21):** The core programming language used for backend logic.
- **Jakarta Servlets (Tomcat 10+):** Maps HTTP requests (GET, POST) from the frontend to specific Java methods. Replaced the older `javax.servlet` to conform with modern Tomcat containers.
- **Apache Tomcat (v10+):** The Web Server and Servlet Container that hosts the application and manages the lifecycle of the Servlets.

### Database (Data Layer)
- **MySQL:** A relational database management system (RDBMS) used to store the persistent data (the lost and found items).
- **JDBC (Java Database Connectivity):** The standard Java API used to connect and execute SQL queries against the MySQL database.

---

## 2. System Architecture

The project follows a standard **Client-Server Architecture** utilizing a **3-Tier Design**:

1. **Presentation Tier (Frontend):** The browser rendering HTML/CSS/JS. It captures user inputs and displays items.
2. **Application Tier (Backend Servlets):** Tomcat server running Java Servlets. It acts as the middleman—receiving requests from the browser, processing business logic, and querying the database.
3. **Data Tier (MySQL):** The database securely stores tables for `lost_items` and `found_items`.

---

## 3. Complete Flow of the Application

### A. Reporting an Item (POST Request Flow)
1. **User Action:** A student fills out the "Report Lost Item" HTML form and clicks "Submit".
2. **JavaScript Intercept:** The `app.js` file intercepts the form submission, prevents the default page reload, and packages the data into a URL-encoded string.
3. **HTTP Request:** `app.js` sends an HTTP `POST` request to `http://localhost:8080/api/report`.
4. **Servlet Processing (`ReportItemServlet.java`):**
    - Tomcat routes the `/api/report` URL to the `ReportItemServlet`.
    - The `doPost()` method extracts the incoming data (`itemName`, `category`, `location`, etc.) using `request.getParameter()`.
5. **Database Interaction:**
    - The Servlet calls `DBConnection.getConnection()` to open a link to MySQL.
    - An `INSERT INTO` SQL statement is prepared.
    - The Java `PreparedStatement` safely injects the form data into the query and executes it.
6. **Response:** 
    - MySQL saves the item and confirms success to the Java code.
    - The Servlet writes a JSON response `{"success": true}` back to the frontend.
7. **UI Update:** The JavaScript receives the JSON and updates the webpage to say "Successfully reported!"

### B. Viewing / Searching Items (GET Request Flow)
1. **User Action:** A student visits the "Lost Items" page or types in the Search Bar.
2. **JavaScript Intercept:** When the page loads, `app.js` automatically calls the `fetchItems()` or `searchItems()` function.
3. **HTTP Request:** A `GET` request is sent to `http://localhost:8080/api/items?type=lost` (or `/api/search?q=phone`).
4. **Servlet Processing (`GetItemsServlet.java` / `SearchItemsServlet.java`):**
    - Tomcat routes the request to the matching Servlet.
    - The `doGet()` method reads the URL parameters to determine whether to fetch "lost" or "found" items, and grabs a search query if applicable.
5. **Database Interaction:**
    - The Servlet connects to MySQL.
    - A `SELECT * FROM lost_items ORDER BY created_at DESC` (or a `LIKE %query%` search) SQL query is executed.
6. **Data Formatting:**
    - A `ResultSet` is returned from MySQL containing the table rows.
    - The Java code loops through the `ResultSet` and constructs a JSON Array string mimicking the `Item.java` model properties dynamically.
7. **Response:** The JSON array is sent back to the browser.
8. **UI Update:** `app.js` loops through the JSON objects and dynamically generates HTML Cards for each item, rendering them on the screen.

---

## 4. Understanding the Java Backend (Code Breakdown)

### 1. `DBConnection.java`
This utility class is responsible for loading the MySQL Driver (`com.mysql.cj.jdbc.Driver`) and establishing a connection using the `DriverManager` with the correct URL, Username, and Password. It returns a `Connection` object used by the Servlets.

### 2. `Item.java` (Model)
This is a simple POJO (Plain Old Java Object). It mirrors the structure of the database tables. It has private variables (`id`, `itemName`, `description`, etc.) and public Getters and Setters. While not heavily strictly utilized for JSON in this minimal setup, it represents the standard OOP design for passing data around.

### 3. Servlets (`ReportItemServlet`, `GetItemsServlet`, `SearchItemsServlet`)
These classes extend `HttpServlet`. 
- They use the `@WebServlet("/path")` annotation (or `web.xml` mapping) to tell Tomcat which URLs they are responsible for listening to.
- They override `doGet()` for handling data retrieval, and `doPost()` for handling data submission.
- They are responsible for SQL Execution and translating database results (`ResultSet`) into universally readable JSON for the frontend.
