# First-Year College Project: Lost and Found System

This is a simple Java Servlets based project designed for first-year IT/CS students. It provides a clean, minimalistic interface for students to report and search for lost and found items on campus.

## Technologies Used
* **Frontend**: Vanilla HTML5, CSS3, JavaScript (Fetch API)
* **Backend**: Java Servlets
* **Database**: MySQL

## Prerequisites
To run this project, make sure you have the following installed on your machine:
1. **Java Development Kit (JDK)** - Minimum version 8, preferably 17 or 21.
2. **VS Code** with the **"Extension Pack for Java"** and **"Tomcat for Java"** extensions installed.
3. **Tomcat Server** (e.g., Apache Tomcat 9 or 10).
4. **MySQL Database Source**.

## Project Setup Instructions

### 1. Database Setup
1. Open your MySQL client (like MySQL Workbench, phpMyAdmin, or terminal).
2. Copy and run the queries from the `database.sql` file provided in this folder.
3. This will create the database `lost_and_found_db`, the `lost_items` and `found_items` tables, and insert a few sample records.

### 2. VS Code Setup & Dependencies
You need to add two `.jar` files to run Servlets and MySQL:
1. Create a folder named `lib` inside the `src/main/webapp/WEB-INF/` folder.
2. Download **MySQL Connector/J** (e.g., `mysql-connector-j-8.0.33.jar`) and place it in the `lib` folder.
3. Your VS Code Java project should automatically recognize jars inside `WEB-INF/lib/`. If you see errors on `Servlet`, you might also need the **Servlet API** jar (e.g., `javax.servlet-api-4.0.1.jar`) for compiling.

### 3. Database Credentials Configuration
Open `src/main/java/com/lostandfound/util/DBConnection.java` and make sure your MySQL database credentials match your local setup:
```java
private static final String URL = "jdbc:mysql://localhost:3306/lost_and_found_db";
private static final String USER = "root";       // Change to your MySQL username
private static final String PASSWORD = "harsu@9948"; // Change to your MySQL password
```

### 4. Running the Application
1. In VS Code, navigate to the **Tomcat Server** explorer sidebar (ensure the Tomcat for Java extension is installed).
2. Click the `+` icon to add your downloaded Tomcat server directory.
3. Right-click your project or Tomcat server and run it. You should map your web app to Tomcat. 
4. Alternatively, use a build tool plugin if you transition to Maven, or export a `.war` file and drop it into Tomcat's `webapps` folder.
5. In your browser, open `http://localhost:8080/` (or whatever path Tomcat deployed it to) to view the homepage.

## Features Overview
- **Home Page**: Displays clear actions to Report items.
- **Report Forms**: Clean forms with necessary fields to capture item details.
- **View Listings**: Card-based interface showing currently reported lost or found items.
- **Search System**: Find specific items by name dynamically.

## Code Stucture
* `src/main/java/`: Contains all Java files organized by packages.
* `src/main/webapp/`: Contains all frontend files including HTML, CSS (`style.css`), and JavaScript (`app.js`).
# Trace_Mate
