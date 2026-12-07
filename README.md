# BookVault — Enterprise Library Management System

BookVault is a lightweight Java 17 Library Management System built with pure Java (`com.sun.net.httpserver.HttpServer`), a Swing desktop GUI, and JDBC persistence supporting embedded **SQLite** (default) with optional **MySQL** fallback.

---

## Features

- **Web Portal & REST API (`App.java`)**
  - Embedded pure-Java HTTP server (starts on port `8080`, or the next available port up to `8099`, and launches the default browser).
  - Serves static frontend pages (`home.html`, `homepage.html`, `login.html`, `signup.html`).
  - Employee signup and login, book inventory CRUD, and book lending/return tracking.
- **Desktop GUI (`LibraryDesktopApp.java`)**
  - Java Swing desktop application sharing the same `Database` layer for managing book inventory, issuing books to employees/departments, and recording returns.
- **Database Layer (`Database.java`)**
  - Uses embedded **SQLite** (`library.db`) out of the box with zero external database setup.
  - Automatically creates `users` and `books` tables on startup and seeds sample books when the inventory is empty.
  - Optional **MySQL** mode (`USE_MYSQL = true`) reading the password from the `MYSQL_PASS` environment variable, with automatic fallback to SQLite if MySQL is unavailable.

---

## Project Structure

```text
bookvault/
├── pom.xml
├── mvnw / mvnw.cmd
└── src/main/
    ├── java/com/example/bookvault/
    │   ├── App.java                 # Embedded HTTP server & REST handlers
    │   ├── Database.java            # JDBC manager (SQLite / MySQL)
    │   └── LibraryDesktopApp.java   # Swing desktop GUI
    └── resources/
        ├── application.properties
        ├── schema.sql               # Reference MySQL schema
        └── static/                  # Web frontend (HTML, JS, images)
            ├── home.html
            ├── homepage.html
            ├── login.html
            ├── signup.html
            ├── index.html
            ├── js/
            └── images/
```

---

## Requirements

- **Java 17** or newer
- **Maven** (or the included Maven Wrapper `./mvnw` / `mvnw.cmd`)
- *(Optional)* **MySQL** if switching `Database.USE_MYSQL = true`

---

## Build & Run

### 1. Build the project
On Windows (PowerShell / CMD):
```powershell
.\mvnw.cmd clean package
```
On macOS / Linux:
```bash
./mvnw clean package
```

### 2. Run the Web Portal (`App`)
Using Maven:
```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=com.example.bookvault.App"
```
Or run the compiled classes with SQLite JDBC on the classpath (or open `App.java` in VS Code / IntelliJ / Eclipse and run `main`).

Once started, open `http://localhost:8080` in your browser.

### 3. Run the Swing Desktop GUI (`LibraryDesktopApp`)
Run `com.example.bookvault.LibraryDesktopApp` from your IDE or with Maven:
```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=com.example.bookvault.LibraryDesktopApp"
```

---

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/auth/signup` | Register a new user account |
| `POST` | `/auth/login` | Authenticate user credentials |
| `GET` | `/books` | List all books |
| `POST` | `/books` | Add a new book |
| `PUT` | `/books/{id}` | Update book details |
| `DELETE` | `/books/{id}` | Delete a book |
| `POST` | `/books/{id}/issue` | Issue a book (`employeeName`, `department`, `dueDate` query params) |
| `POST` | `/books/{id}/return` | Mark a book as returned |

---

## Database Configuration

- **SQLite (Default):** `Database.USE_MYSQL` is `false`. Data is stored locally in `library.db` in the working directory.
- **MySQL (Optional):** Set `Database.USE_MYSQL = true` in `Database.java`, configure your MySQL password in the `MYSQL_PASS` environment variable, and ensure database `project1` is reachable on `localhost:3306` (see `src/main/resources/schema.sql` for reference).
