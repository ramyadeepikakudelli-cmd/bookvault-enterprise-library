package com.example.bookvault;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java HTTP Server for Corporate / Enterprise Library Management System.
 * Zero Spring Boot dependencies! Starts in < 0.5s.
 */
public class App {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws Exception {
        // Initialize Database
        Database.getConnection();

        int port = findAvailablePort(DEFAULT_PORT);
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // API Endpoints
        server.createContext("/auth/signup", new SignupHandler());
        server.createContext("/auth/login", new LoginHandler());
        server.createContext("/books", new BooksHandler());

        // Static Corporate Web Frontend Handler
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("==================================================================");
        System.out.println("  🏢 BookVault - Corporate Library Management System             ");
        System.out.println("  Portal successfully running at: http://localhost:" + port + "    ");
        System.out.println("  Zero Spring Boot. Fast, Simple, and 100% Portable!              ");
        System.out.println("==================================================================");

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI("http://localhost:" + port));
            }
        } catch (Exception ignored) {
        }
    }

    private static int findAvailablePort(int startPort) {
        for (int p = startPort; p < startPort + 20; p++) {
            try (ServerSocket ss = new ServerSocket(p)) {
                return p;
            } catch (Exception ignored) {
            }
        }
        return startPort;
    }

    // =========================================================================
    // HANDLER: /auth/signup (Corporate Employee Registration)
    // =========================================================================
    static class SignupHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCORSHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                String name = extractJsonValue(body, "name");
                String email = extractJsonValue(body, "email");
                String phone = extractJsonValue(body, "phoneNumber");
                String department = extractJsonValue(body, "department");
                if (department == null || department.isEmpty()) department = extractJsonValue(body, "gender");
                String password = extractJsonValue(body, "password");

                try {
                    Database.registerUser(name, email, phone, department, password);
                    sendTextResponse(exchange, 200, "Corporate account registered successfully! Please login.");
                } catch (Exception e) {
                    sendTextResponse(exchange, 400, e.getMessage());
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    // =========================================================================
    // HANDLER: /auth/login (Corporate Employee Login)
    // =========================================================================
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCORSHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                String email = extractJsonValue(body, "email");
                String password = extractJsonValue(body, "password");

                try {
                    String token = Database.loginUser(email, password);
                    sendTextResponse(exchange, 200, token);
                } catch (Exception e) {
                    sendTextResponse(exchange, 401, e.getMessage());
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    // =========================================================================
    // HANDLER: /books (Corporate Inventory & Lending)
    // =========================================================================
    static class BooksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCORSHeaders(exchange);
            String method = exchange.getRequestMethod();

            if ("OPTIONS".equalsIgnoreCase(method)) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();

            // 1. GET /books
            if ("GET".equalsIgnoreCase(method) && path.equals("/books")) {
                List<Map<String, Object>> books = Database.getAllBooks();
                sendJsonResponse(exchange, 200, toJsonArray(books));
                return;
            }

            // 2. POST /books -> Add new book
            if ("POST".equalsIgnoreCase(method) && path.equals("/books")) {
                String body = readBody(exchange);
                String title = extractJsonValue(body, "title");
                String author = extractJsonValue(body, "author");
                String genre = extractJsonValue(body, "genre");
                String isbn = extractJsonValue(body, "isbn");
                int quantity = extractJsonInt(body, "quantity", 1);
                String status = extractJsonValue(body, "status");
                String notes = extractJsonValue(body, "notes");
                int rating = extractJsonInt(body, "rating", 5);

                int id = Database.addBook(title, author, genre, isbn, quantity, status, rating, notes);
                sendJsonResponse(exchange, 200, "{\"bookId\":" + id + ",\"title\":\"" + escapeJson(title) + "\"}");
                return;
            }

            // 3. POST /books/{id}/issue -> Issue book to employee
            Pattern issuePattern = Pattern.compile("^/books/(\\d+)/issue");
            Matcher issueMatcher = issuePattern.matcher(path);
            if ("POST".equalsIgnoreCase(method) && issueMatcher.find()) {
                int bookId = Integer.parseInt(issueMatcher.group(1));
                String employeeName = "Employee";
                String department = "Engineering";
                String dueDate = java.time.LocalDate.now().plusDays(21).toString();

                if (query != null) {
                    for (String param : query.split("&")) {
                        String[] pair = param.split("=");
                        if (pair.length == 2) {
                            String key = pair[0];
                            String val = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
                            if (key.equals("studentName") || key.equals("employeeName")) employeeName = val;
                            if (key.equals("department")) department = val;
                            if (key.equals("dueDate")) dueDate = val;
                        }
                    }
                }
                Database.lendBook(bookId, employeeName, department, java.time.LocalDate.now().toString(), dueDate);
                sendJsonResponse(exchange, 200, "{\"success\":true}");
                return;
            }

            // 4. POST /books/{id}/return -> Return book
            Pattern returnPattern = Pattern.compile("^/books/(\\d+)/return");
            Matcher returnMatcher = returnPattern.matcher(path);
            if ("POST".equalsIgnoreCase(method) && returnMatcher.find()) {
                int bookId = Integer.parseInt(returnMatcher.group(1));
                Database.returnBook(bookId);
                sendJsonResponse(exchange, 200, "{\"success\":true}");
                return;
            }

            // 5. PUT /books/{id} -> Update book
            Pattern idPattern = Pattern.compile("^/books/(\\d+)$");
            Matcher idMatcher = idPattern.matcher(path);
            if ("PUT".equalsIgnoreCase(method) && idMatcher.find()) {
                int bookId = Integer.parseInt(idMatcher.group(1));
                String body = readBody(exchange);
                String title = extractJsonValue(body, "title");
                String author = extractJsonValue(body, "author");
                String genre = extractJsonValue(body, "genre");
                String isbn = extractJsonValue(body, "isbn");
                int quantity = extractJsonInt(body, "quantity", 1);
                String status = extractJsonValue(body, "status");
                String notes = extractJsonValue(body, "notes");
                int rating = extractJsonInt(body, "rating", 5);

                Database.updateBook(bookId, title, author, genre, isbn, quantity, status, rating, notes);
                sendJsonResponse(exchange, 200, "{\"success\":true}");
                return;
            }

            // 6. DELETE /books/{id} -> Delete book
            if ("DELETE".equalsIgnoreCase(method) && idMatcher.find()) {
                int bookId = Integer.parseInt(idMatcher.group(1));
                Database.deleteBook(bookId);
                sendJsonResponse(exchange, 200, "{\"success\":true}");
                return;
            }

            exchange.sendResponseHeaders(404, -1);
        }
    }

    // =========================================================================
    // HANDLER: Static Files
    // =========================================================================
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path == null || path.equals("/") || path.isEmpty()) {
                path = "/home.html";
            }

            Path filePath = resolveFilePath(path);

            if (filePath != null && Files.exists(filePath) && !Files.isDirectory(filePath)) {
                String contentType = getContentType(filePath.toString());
                exchange.getResponseHeaders().set("Content-Type", contentType);
                byte[] bytes = Files.readAllBytes(filePath);
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } else {
                String notFound = "<h1>404 Not Found: " + path + "</h1>";
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes(StandardCharsets.UTF_8));
                }
            }
        }

        private Path resolveFilePath(String relativePath) {
            String sanitized = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;

            String[] searchRoots = {
                    "src/main/resources/static",
                    "bookvault/src/main/resources/static",
                    "Authfrontend",
                    "../Authfrontend",
                    "."
            };

            for (String root : searchRoots) {
                Path candidate = Paths.get(root, sanitized);
                if (Files.exists(candidate)) {
                    return candidate;
                }
            }
            return null;
        }

        private String getContentType(String file) {
            String lower = file.toLowerCase();
            if (lower.endsWith(".html")) return "text/html; charset=UTF-8";
            if (lower.endsWith(".css")) return "text/css; charset=UTF-8";
            if (lower.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (lower.endsWith(".json")) return "application/json; charset=UTF-8";
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
            if (lower.endsWith(".png")) return "image/png";
            if (lower.endsWith(".svg")) return "image/svg+xml";
            return "application/octet-stream";
        }
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    private static void addCORSHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int read;
            while ((read = is.read(buf)) != -1) {
                baos.write(buf, 0, read);
            }
            return baos.toString(StandardCharsets.UTF_8);
        }
    }

    private static void sendTextResponse(HttpExchange exchange, int status, String text) throws IOException {
        addCORSHeaders(exchange);
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendJsonResponse(HttpExchange exchange, int status, String json) throws IOException {
        addCORSHeaders(exchange);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String extractJsonValue(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);

        Pattern pNull = Pattern.compile("\"" + key + "\"\\s*:\\s*null");
        if (pNull.matcher(json).find()) return null;

        return "";
    }

    private static int extractJsonInt(String json, String key, int def) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (Exception ignored) {}
        }
        return def;
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private static String toJsonArray(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> m = list.get(i);
            sb.append("{");
            sb.append("\"bookId\":").append(m.get("id")).append(",");
            sb.append("\"title\":\"").append(escapeJson((String) m.get("title"))).append("\",");
            sb.append("\"author\":\"").append(escapeJson((String) m.get("author"))).append("\",");
            sb.append("\"genre\":\"").append(escapeJson((String) m.get("genre"))).append("\",");
            sb.append("\"isbn\":\"").append(escapeJson((String) m.get("isbn"))).append("\",");
            sb.append("\"quantity\":").append(m.get("quantity") != null ? m.get("quantity") : 1).append(",");
            sb.append("\"status\":\"").append(escapeJson((String) m.get("status"))).append("\",");
            sb.append("\"rating\":").append(m.get("rating")).append(",");
            sb.append("\"notes\":\"").append(escapeJson((String) m.get("notes"))).append("\",");

            Object lentTo = m.get("lentTo");
            if (lentTo != null) {
                sb.append("\"borrowed\":true,");
                sb.append("\"borrowedTo\":\"").append(escapeJson((String) lentTo)).append("\",");
                sb.append("\"department\":\"").append(escapeJson((String) m.get("department"))).append("\",");
                sb.append("\"issueDate\":\"").append(escapeJson((String) m.get("lentDate"))).append("\",");
                sb.append("\"dueDate\":\"").append(escapeJson((String) m.get("dueDate"))).append("\"");
            } else {
                sb.append("\"borrowed\":false,");
                sb.append("\"borrowedTo\":null,");
                sb.append("\"department\":null,");
                sb.append("\"issueDate\":null,");
                sb.append("\"dueDate\":null");
            }
            sb.append("}");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}
