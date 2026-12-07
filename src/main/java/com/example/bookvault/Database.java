package com.example.bookvault;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure JDBC Database Manager for Corporate / Enterprise Library Management System.
 * Supports both MySQL and SQLite with automatic fallback.
 */
public class Database {

    // Set to true to store all library information in MySQL (port 3306)
    // Set to false to use embedded SQLite (library.db)
    public static boolean USE_MYSQL = false;

    // MySQL Configuration
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/project1?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASS = System.getenv().getOrDefault("MYSQL_PASS", "");

    // SQLite Configuration
    private static final String SQLITE_URL = "jdbc:sqlite:library.db";

    static {
        initDatabase();
    }

    public static Connection getConnection() throws SQLException {
        if (USE_MYSQL) {
            try {
                return DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASS);
            } catch (SQLException e) {
                System.err.println("Notice: Could not connect to MySQL (" + e.getMessage() + "). Falling back to SQLite.");
                return DriverManager.getConnection(SQLITE_URL);
            }
        }
        return DriverManager.getConnection(SQLITE_URL);
    }

    private static void initDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            boolean isMySQL = isMySQL(conn);
            String autoInc = isMySQL ? "INT AUTO_INCREMENT PRIMARY KEY" : "INTEGER PRIMARY KEY AUTOINCREMENT";

            // 1. Employees / Corporate Users Table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id " + autoInc + ", " +
                    "name VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(150) NOT NULL UNIQUE, " +
                    "phone VARCHAR(30), " +
                    "department VARCHAR(50), " +
                    "password VARCHAR(100) NOT NULL" +
                    ");";
            stmt.execute(createUsersTable);

            // 2. Corporate Books Inventory Table
            String createBooksTable = "CREATE TABLE IF NOT EXISTS books (" +
                    "id " + autoInc + ", " +
                    "title VARCHAR(255) NOT NULL, " +
                    "author VARCHAR(255) NOT NULL, " +
                    "genre VARCHAR(100), " +
                    "isbn VARCHAR(50), " +
                    "quantity INT DEFAULT 1, " +
                    "status VARCHAR(50) DEFAULT 'Available', " +
                    "rating INT DEFAULT 5, " +
                    "notes TEXT, " +
                    "lent_to VARCHAR(150), " +
                    "department VARCHAR(100), " +
                    "lent_date VARCHAR(50), " +
                    "due_date VARCHAR(50)" +
                    ");";
            stmt.execute(createBooksTable);

            // Self-healing columns
            ensureColumnExists(conn, "books", "isbn", "VARCHAR(50)");
            ensureColumnExists(conn, "books", "quantity", "INT DEFAULT 1");
            ensureColumnExists(conn, "books", "department", "VARCHAR(100)");
            ensureColumnExists(conn, "books", "due_date", "VARCHAR(50)");
            ensureColumnExists(conn, "books", "lent_to", "VARCHAR(150)");
            ensureColumnExists(conn, "books", "lent_date", "VARCHAR(50)");
            ensureColumnExists(conn, "books", "status", "VARCHAR(50) DEFAULT 'Available'");
            ensureColumnExists(conn, "books", "notes", "TEXT");

            // Seed corporate library sample books if empty
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM books")) {
                if (rs.next() && rs.getInt("count") == 0) {
                    seedCorporateBooks(conn);
                }
            }

        } catch (SQLException e) {
            System.err.println("Database init notice: " + e.getMessage());
        }
    }

    private static boolean isMySQL(Connection conn) {
        try {
            return conn.getMetaData().getDatabaseProductName().toLowerCase().contains("mysql");
        } catch (Exception e) {
            return false;
        }
    }

    private static void ensureColumnExists(Connection conn, String table, String column, String definition) {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        } catch (SQLException ignored) {
        }
    }

    private static void seedCorporateBooks(Connection conn) {
        String insertSQL = "INSERT INTO books (title, author, genre, isbn, quantity, status, rating, notes, lent_to, department, lent_date, due_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSQL)) {
            Object[][] corporateBooks = {
                    {"Designing Data-Intensive Applications", "Martin Kleppmann", "Technology & Cloud", "978-1449373320", 3, "Available", 5, "Core distributed systems architecture reference.", null, null, null, null},
                    {"Clean Architecture", "Robert C. Martin", "Software Engineering", "978-0134494164", 2, "Issued", 5, "Software structure and design guide.", "EMP-1024 - Sarah Chen", "Engineering", "2024-05-01", "2024-05-22"},
                    {"The Lean Startup", "Eric Ries", "Business Strategy", "978-0307887894", 4, "Available", 4, "Corporate innovation and agile operations.", null, null, null, null},
                    {"Artificial Intelligence: A Modern Approach", "Stuart Russell", "AI & Machine Learning", "978-0134610993", 2, "Issued", 5, "Standard AI foundation textbook.", "EMP-2089 - David Patel", "R&D", "2024-05-05", "2024-05-26"},
                    {"Zero to One", "Peter Thiel", "Business Strategy", "978-0804139298", 3, "Available", 4, "Startup economics and strategic advantage.", null, null, null, null},
                    {"Cracking the PM Interview", "Gayle Laakmann McDowell", "Product Management", "978-0984782819", 2, "Available", 5, "Product leadership and roadmap development.", null, null, null, null},
                    {"Building Microservices", "Sam Newman", "Technology & Cloud", "978-1492034025", 2, "Issued", 5, "Service boundaries and cloud deployment patterns.", "EMP-1108 - Alex Rivera", "DevOps", "2024-04-20", "2024-05-11"}
            };

            for (Object[] b : corporateBooks) {
                ps.setString(1, (String) b[0]);
                ps.setString(2, (String) b[1]);
                ps.setString(3, (String) b[2]);
                ps.setString(4, (String) b[3]);
                ps.setInt(5, (Integer) b[4]);
                ps.setString(6, (String) b[5]);
                ps.setInt(7, (Integer) b[6]);
                ps.setString(8, (String) b[7]);
                ps.setString(9, (String) b[8]);
                ps.setString(10, (String) b[9]);
                ps.setString(11, (String) b[10]);
                ps.setString(12, (String) b[11]);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            System.err.println("Seed notice: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. ADD BOOK (CREATE)
    // =========================================================================
    public static int addBook(String title, String author, String genre, String isbn, int quantity, String status, int rating, String notes) {
        String sql = "INSERT INTO books (title, author, genre, isbn, quantity, status, rating, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, genre);
            ps.setString(4, isbn != null && !isbn.isEmpty() ? isbn : "ISBN-" + System.currentTimeMillis() % 1000000);
            ps.setInt(5, quantity > 0 ? quantity : 1);
            ps.setString(6, status != null ? status : "Available");
            ps.setInt(7, rating);
            ps.setString(8, notes);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
        }
        return -1;
    }

    // =========================================================================
    // 2. UPDATE BOOK INFORMATION (UPDATE)
    // =========================================================================
    public static boolean updateBook(int id, String title, String author, String genre, String isbn, int quantity, String status, int rating, String notes) {
        String sql = "UPDATE books SET title = ?, author = ?, genre = ?, isbn = ?, quantity = ?, status = ?, rating = ?, notes = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, genre);
            ps.setString(4, isbn);
            ps.setInt(5, quantity);
            ps.setString(6, status);
            ps.setInt(7, rating);
            ps.setString(8, notes);
            ps.setInt(9, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
        }
        return false;
    }

    // =========================================================================
    // 3. DELETE BOOKS (DELETE)
    // =========================================================================
    public static boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
        }
        return false;
    }

    // =========================================================================
    // 4. SEARCH & LIST CORPORATE BOOKS (READ)
    // =========================================================================
    public static List<Map<String, Object>> getAllBooks() {
        List<Map<String, Object>> books = new ArrayList<>();
        String sql = "SELECT id, title, author, genre, isbn, quantity, status, rating, notes, lent_to, department, lent_date, due_date FROM books ORDER BY id DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> b = new HashMap<>();
                b.put("id", rs.getInt("id"));
                b.put("title", rs.getString("title"));
                b.put("author", rs.getString("author"));
                b.put("genre", rs.getString("genre"));
                b.put("isbn", rs.getString("isbn"));
                b.put("quantity", rs.getInt("quantity"));
                b.put("status", rs.getString("status"));
                b.put("rating", rs.getInt("rating"));
                b.put("notes", rs.getString("notes"));
                b.put("lentTo", rs.getString("lent_to"));
                b.put("department", rs.getString("department"));
                b.put("lentDate", rs.getString("lent_date"));
                b.put("dueDate", rs.getString("due_date"));
                books.add(b);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching books: " + e.getMessage());
        }
        return books;
    }

    // =========================================================================
    // 5. ISSUE BOOKS TO EMPLOYEES / STUDENTS
    // =========================================================================
    public static boolean lendBook(int id, String employeeName, String department, String issueDate, String dueDate) {
        String sql = "UPDATE books SET lent_to = ?, department = ?, lent_date = ?, due_date = ?, status = 'Issued' WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, employeeName);
            ps.setString(2, department != null && !department.isEmpty() ? department : "Corporate Staff");
            ps.setString(3, issueDate != null ? issueDate : java.time.LocalDate.now().toString());
            ps.setString(4, dueDate != null ? dueDate : java.time.LocalDate.now().plusDays(21).toString());
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error issuing book: " + e.getMessage());
        }
        return false;
    }

    // =========================================================================
    // 6. RECORD RETURNED BOOKS
    // =========================================================================
    public static boolean returnBook(int id) {
        String sql = "UPDATE books SET lent_to = NULL, department = NULL, lent_date = NULL, due_date = NULL, status = 'Available' WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
        }
        return false;
    }

    // =========================================================================
    // CORPORATE USER AUTHENTICATION
    // =========================================================================
    public static boolean registerUser(String name, String email, String phone, String department, String password) throws Exception {
        String sql = "INSERT INTO users (name, email, phone, department, password) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, phone);
            ps.setString(4, department != null && !department.isEmpty() ? department : "General");
            ps.setString(5, password);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getMessage().toLowerCase().contains("unique") || e.getMessage().toLowerCase().contains("duplicate")) {
                throw new Exception("An account with this corporate email already exists.");
            }
            throw e;
        }
    }

    public static String loginUser(String email, String password) throws Exception {
        String sql = "SELECT id, name, department, password FROM users WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    if (storedPassword.equals(password)) {
                        return "token_corp_" + rs.getInt("id") + "_" + System.currentTimeMillis();
                    }
                    throw new Exception("Incorrect password.");
                }
                throw new Exception("No employee account found with this corporate email.");
            }
        }
    }
}
