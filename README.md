# RecordingStudioConsoleApp

A Java console application for managing a recording studio's catalog of **artists, albums, songs, users, and playlists**. Built with **JDBC and MariaDB/MySQL** using a clean **3-tier architecture**, and developed as a final project for the **Programming (Java) NC III** course.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Use Cases](#use-cases)
- [Getting Started](#getting-started)
- [Running the App](#running-the-app)
- [Sample Usage](#sample-usage)
- [Design Decisions](#design-decisions)
- [Troubleshooting](#troubleshooting)
- [Author](#author)
- [Acknowledgements](#acknowledgements)

---

## Features

- **Artist Management**
  - Create, view, update, search, archive, restore, and permanently delete artists.
- **Album Management**
  - Create, view, update, search, archive, restore, and permanently delete albums.
  - Associate albums with artists.
- **Song Management**
  - Create, view, update, search, archive, restore, and permanently delete songs.
  - Associate songs with albums.
- **User Management**
  - User registration and login.
  - Update user information.
  - Search, archive, restore, and permanently delete user accounts.
- **Playlist Management**
  - Create, view, update, search, archive, restore, and permanently delete playlists.
  - Associate playlists with users.
- **Playlist Song Management**
  - Add songs to playlists.
  - Remove songs from playlists.
  - Support multiple songs in a playlist and songs appearing in multiple playlists.
- **Soft Delete (Archive / Restore)**
  - Archive and restore artists, albums, songs, playlists, and users without immediately removing their records from the database.
- **Search Functionality**
  - Search artists, albums, songs, playlists, and users using keywords.
- **Authentication and Role-Based Access**
  - `USER`: Browse the catalog, search songs, view and create personal playlists, and manage songs in their own playlists.
  - `ADMIN`: Access administrative management features for artists, albums, songs, playlists, and users.
- **Password Security**
  - Passwords for newly registered accounts are hashed using BCrypt.
- **SQL Injection Protection**
  - Repository database operations use JDBC `PreparedStatement` for parameterized queries.
- **Console-Based Interface**
  - Menu-driven navigation, input validation, and messages for successful or unsuccessful operations.

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Database | MariaDB 10.11.19 / MySQL-compatible |
| Data access | JDBC (`PreparedStatement`, try-with-resources) |
| Build tool | Maven |
| Password hashing | jBCrypt (`org.mindrot:jbcrypt`) |
| IDE | IntelliJ IDEA |
| Database management | phpMyAdmin |

---

## Architecture

The application follows a **3-tier architecture** with a one-way flow between the presentation, service, and data access layers.

```text
┌────────────────────────────┐
│     Presentation Tier      │
│                            │
│  CLI Views                 │
│  Scanner input             │
│  Console output            │
└─────────────┬──────────────┘
              │ calls
              ▼
┌────────────────────────────┐
│       Service Tier         │
│                            │
│  Business logic            │
│  Input validation          │
│  Application rules         │
└─────────────┬──────────────┘
              │ calls
              ▼
┌────────────────────────────┐
│     Data Access Tier       │
│                            │
│  Repositories              │
│  JDBC and SQL operations   │
│  Database result mapping   │
└─────────────┬──────────────┘
              │
              ▼
       ┌────────────┐
       │  MariaDB / │
       │   MySQL    │
       └────────────┘
```

| Tier | Responsibility | Must Not |
|---|---|---|
| **Presentation** | Display menus, read user input, and show results and messages. | Contain SQL queries or business rules. |
| **Service** | Validate data, enforce application rules, and coordinate repository operations. | Handle console input or presentation messages. |
| **Repository** | Execute SQL through JDBC and map database records to Java objects. | Handle presentation logic or user interaction. |

The **model** package contains the application's Java objects, while the **config** package manages the database connection.

**Key principles applied:**

- Separation of Concerns
- Don't Repeat Yourself (DRY)
- Composition over inheritance through constructor injection
- Programming to interfaces
- Encapsulation

---

## Project Structure

```text
RecordingStudioConsoleApp/
├── pom.xml
├── README.md
├── database/
│   └── studio_db.sql
└── src/
    └── main/
        └── java/
            └── com/
                └── joysistvi/
                    └── recordingapp/
                        ├── App.java
                        ├── config/
                        │   └── DbConnection.java
                        ├── model/
                        │   ├── Artist.java
                        │   ├── Album.java
                        │   ├── Song.java
                        │   ├── Playlist.java
                        │   └── User.java
                        ├── cliview/
                        │   ├── ArtistView.java
                        │   ├── AlbumView.java
                        │   ├── SongView.java
                        │   ├── PlaylistView.java
                        │   └── UserView.java
                        ├── service/
                        │   ├── ArtistService.java
                        │   ├── ArtistServiceImpl.java
                        │   ├── AlbumService.java
                        │   ├── AlbumServiceImpl.java
                        │   ├── SongService.java
                        │   ├── SongServiceImpl.java
                        │   ├── PlaylistService.java
                        │   ├── PlaylistServiceImpl.java
                        │   ├── UserService.java
                        │   └── UserServiceImpl.java
                        └── repository/
                            ├── ArtistRepository.java
                            ├── ArtistRepositoryImpl.java
                            ├── AlbumRepository.java
                            ├── AlbumRepositoryImpl.java
                            ├── SongRepository.java
                            ├── SongRepositoryImpl.java
                            ├── PlaylistRepository.java
                            ├── PlaylistRepositoryImpl.java
                            ├── UserRepository.java
                            └── UserRepositoryImpl.java
```

---
### Database Schema

The complete SQL schema, including table definitions,
relationships, and constraints, is available here:

[View Database Schema](database/studio_db.sql)

## Database Design

**Database name:** `studio_db`

### Entity Relationships

- An **Artist** can have many **Albums**.
- An **Album** can contain many **Songs**.
- A **User** can have multiple **Playlists**.
- A **Playlist** can contain many **Songs**.
- A **Song** can appear in multiple **Playlists** through the `playlist_songs` junction table.

```mermaid
erDiagram
    ARTISTS ||--o{ ALBUMS : creates
    ALBUMS ||--o{ SONGS : contains
    USERS ||--o{ PLAYLISTS : owns
    PLAYLISTS ||--o{ PLAYLIST_SONGS : contains
    SONGS ||--o{ PLAYLIST_SONGS : appears_in

    ARTISTS {
        int id PK
        varchar name
        boolean is_archived
    }

    ALBUMS {
        int id PK
        varchar name
        int year
        int artist_id FK
        boolean is_archived
    }

    SONGS {
        int id PK
        varchar title
        varchar genre
        varchar length
        int album_id FK
        boolean is_archived
    }

    USERS {
        int id PK
        varchar username UK
        varchar password
        varchar email UK
        varchar role
        timestamp created_at
        boolean is_archived
    }

    PLAYLISTS {
        int id PK
        varchar name
        timestamp date_created
        int user_id FK
        boolean is_archived
    }

    PLAYLIST_SONGS {
        int id PK
        int playlist_id FK
        int song_id FK
    }
```

### Tables

| Table | Columns |
|---|---|
| `artists` | `id`, `name`, `is_archived` |
| `albums` | `id`, `name`, `year`, `artist_id` (FK), `is_archived` |
| `songs` | `id`, `title`, `genre`, `length` (text, e.g. `3:45`), `album_id` (FK), `is_archived` |
| `users` | `id`, `username` (unique), `password` (BCrypt hash for application-created accounts), `email` (unique), `role`, `created_at`, `is_archived` |
| `playlists` | `id`, `name`, `date_created`, `user_id` (FK), `is_archived` |
| `playlist_songs` | `id`, `playlist_id` (FK), `song_id` (FK) |

**Important database notes:**

- Primary keys use auto-incrementing integer IDs.
- Foreign keys maintain relationships between related records.
- `username` and `email` have unique constraints in the `users` table.
- The `role` column defaults to `USER`.
- Archive status is stored using `is_archived`.
- The `playlist_songs` table connects playlists and songs.
- The current schema does not enforce a one-playlist-per-user restriction.
- Foreign keys use `ON UPDATE CASCADE`; they do not use `ON DELETE CASCADE`.

---

## Use Cases

### Both Actors

- Login

### User

- Register Account
- Browse Artists
- Browse Albums
- Browse Songs
- Search Songs
- View Own Playlists
- Create Personal Playlist
- Add Songs to Own Playlist
- Remove Songs from Own Playlist

### Admin

- Manage Artists
  - Create, view, update, search, archive, restore, and delete artists.
- Manage Albums
  - Create, view, update, search, archive, restore, and delete albums.
- Manage Songs
  - Create, view, update, search, archive, restore, and delete songs.
- Manage Playlists
  - Create, view, update, search, archive, restore, and delete playlists.
- Manage Users
  - Create, view, update, search, archive, restore, and delete user accounts.

> Self-registration creates an account with the `USER` role by default. Administrative accounts must be assigned the `ADMIN` role separately.

---

## Getting Started

### Prerequisites

- **JDK 17** or newer
- **MariaDB or MySQL** running locally
- **Maven 3.8+** or the Maven version bundled with IntelliJ IDEA
- **Git**
- **phpMyAdmin** (optional, for database management)

### 1. Clone the Repository

```bash
git clone https://github.com/sordan612/b526-csp1-sordan-ramon.git
cd RecordingStudioConsoleApp
```

Replace the GitHub URL and repository directory with your actual repository details.

### 2. Create the Database

The SQL script is located at:

```text
database/studio_db.sql
```

**Using phpMyAdmin:**

1. Start your local database server.
2. Open phpMyAdmin.
3. Select the **Import** tab.
4. Choose `database/studio_db.sql`.
5. Click **Import** or **Go**.
6. Verify that the `studio_db` database and its tables have been created.

**Using the MySQL command line:**

```bash
mysql -u root -p < database/studio_db.sql
```

Enter your database password when prompted.

### 3. Configure the Database Connection

Open:

```text
src/main/java/com/joysistvi/recordingapp/config/DbConnection.java
```

Update the database connection settings to match your local environment.

The current connection configuration uses:

```java
private static final String URL =
        "jdbc:mysql://localhost:3306/studio_db";

private static final String USERNAME = "root";
private static final String PASSWORD = "";
```

Change the username and password according to your database configuration.

> **Security reminder:** Never commit real database passwords or sensitive credentials to GitHub. For a public or production deployment, use environment variables or a secure configuration method.

### 4. Create an Admin Account

1. Run the application.
2. Register a normal account.
3. Open phpMyAdmin and select the `studio_db` database.
4. Open the `users` table.
5. Find the account you want to promote.
6. Change its `role` value to `ADMIN`.

You can also execute:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE username = 'your_username';
```

Replace `your_username` with the account's actual username.

---

## Running the App

### Option A: From IntelliJ IDEA

1. Open the project in IntelliJ IDEA.
2. Allow Maven to import and download the required dependencies.
3. Make sure the database server is running.
4. Verify that the database connection settings in `DbConnection.java` are correct.
5. Open `App.java`.
6. Run the `main()` method.

### Option B: Compile Using Maven

Open a terminal in the project root directory and execute:

```bash
mvn clean compile
```

This cleans the previous build and compiles the Java source files.

After a successful compilation, run the application through IntelliJ IDEA using `App.java`.

---

## Sample Usage

The following is an illustrative example of the application's menu flow. Actual menu wording and displayed records may vary depending on the current database contents.

### Authentication Menu

```text
===== Recording Studio =====

1. Login
2. Register
0. Exit

Choose an option:
```

### Admin Dashboard

```text
===== ADMIN DASHBOARD =====

1. Songs Management
2. Artists Management
3. Albums Management
4. Playlist Management
5. Users Management
0. Logout

Choose an option:
```

### User Dashboard

```text
===== USER DASHBOARD =====

1. Browse Artists, Albums, Songs
2. Search Songs
3. View / Create My Playlists
4. Add / Remove Songs in Playlist
0. Logout

Choose an option:
```

### Example: Album Management

```text
===== ALBUM MANAGEMENT =====

1. View All Active Albums
2. Create Album
3. Update Album
4. Search Albums
5. Archive Album
6. Restore Album
7. Delete Album
0. Back

Choose an option:
```

### Example: Updating an Album

The application allows users to leave optional update fields blank to retain their current values.

```text
----- Update Album -----

Enter Album ID: 1

Enter new album name (Enter to keep current):
Enter new year (Enter to keep current):
Enter new artist ID (Enter to keep current):
```

---

## Design Decisions

- **Three-Tier Architecture:** Separates presentation, business logic, and database operations to make the application easier to maintain and understand.
- **Interfaces for Services and Repositories:** Defines contracts between application layers and separates implementations from their callers.
- **Constructor Injection:** Supplies dependencies through constructors instead of creating dependent objects throughout the application.
- **PreparedStatement:** Uses parameterized SQL queries to reduce the risk of SQL injection.
- **Try-with-resources:** Automatically closes JDBC connections, statements, and result sets.
- **Role-Based Access:** Uses the `role` column to distinguish `USER` and `ADMIN` accounts.
- **BCrypt Password Hashing:** Uses jBCrypt to hash passwords during registration and password updates, and to verify passwords during login.
- **Soft Delete:** Uses the `is_archived` column to archive and restore records instead of immediately removing them.
- **Many-to-Many Playlist Relationship:** Uses the `playlist_songs` junction table to allow songs to appear in multiple playlists.
- **Service-Level Validation:** Places input and business-rule validation in service classes instead of mixing it with presentation or repository logic.
- **Song Length Stored as Text:** Stores song duration in a format such as `3:45`, which is straightforward to display in a console application.
- **Foreign Key Constraints:** Maintains relationships between artists, albums, songs, users, and playlists at the database level.

---

## Troubleshooting

| Problem | Possible Fix |
|---|---|
| `No suitable driver found for jdbc:mysql://...` | Check that MySQL Connector/J is included in the Maven dependencies and that Maven has successfully imported the project. |
| `Access denied for user 'root'` | Check the username and password in `DbConnection.java`. |
| `Unknown database 'studio_db'` | Import `database/studio_db.sql` into your database server. |
| `Communications link failure` | Make sure MariaDB/MySQL is running and listening on the configured port, usually `3306`. |
| `Table doesn't exist` | Verify that the SQL script was imported into the correct database. |
| `Column not found` | Check that your database schema matches the latest SQL script and the column names used in the repository queries. |
| Foreign key constraint error when deleting a record | Check whether another record references the item being deleted. Related records may need to be handled first. |
| Login fails for a seeded account | Verify that the stored password is a valid BCrypt hash compatible with the application's login process. |
| Maven dependencies are not recognized | Reload or reimport the Maven project in IntelliJ IDEA. |
| `mvn` is not recognized on Windows | Install Maven or configure its `bin` directory in the system `PATH`, then reopen the terminal. |
| Screen does not clear in IntelliJ IDEA | Enable **Emulate terminal in output console** in the run configuration if supported by your IntelliJ version. |

---


## Author

**Name:** Ramon Macapayag Sordan 
**Course:** Programming (Java) NC III  
**Training Institution:** Joysis Tech Voc Inc.  
**GitHub:** https://github.com/sordan612 
**Batch/Section:** Batch 5 2026

## Acknowledgements

- Course instructor: Jareth Ronquillo, Joysis Tech Voc Inc.
