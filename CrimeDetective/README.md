# Crime Detective
**Tagline**: An Interactive Murder Mystery Investigation Game

---

## Overview

**Crime Detective** is a full-featured, professional Core Java text-adventure investigation game with **SQLite database integration**. The game puts the player in the shoes of a lead detective assigned to solve the high-profile murder of wealthy businessman **Richard Mason** inside Mason Mansion at **10:45 PM**.

Through room exploration across 9 detailed mansion locations, interrogations of 4 distinct suspects with secrets and motives, forensic analysis of 15 evidence items in an Evidence Lab, and note-taking in a Detective Notebook, players piece together the timeline and physical evidence to accuse the true murderer.

---

## Features

- **9 Mansion Rooms**: Entrance, Living Room, Kitchen, Office, Bedroom, Garden, Garage, Basement, Security Room
- **15 Forensics-Ready Evidence Items**: Knife, Blood Sample, Broken Glass, Footprints, Fingerprints, Letter, Wallet, Phone, Security Card, CCTV Footage, Poison Bottle, Key, Shoe Print, Watch, Coffee Cup
- **4 Interrogable Suspects**: Emily Mason, John Carter (Murderer), David Brown, Alex Smith
- **Forensic Evidence Lab**: Analyze collected items to reveal hidden DNA matches, fingerprints, deleted messages
- **Detective Notebook & Ranks**: Dynamic score (0-100 pts), 5 ranks (Rookie to Legendary), star ratings
- **SQLite Database Integration**: Lightweight file-based JDBC persistence with 7 normalized SQL tables
- **Dual Save System**: SQLite primary + file-based fallback (works without SQLite JAR)
- **Leaderboard Hall of Fame**: Track completed investigations in database and file
- **No Server Required**: SQLite stores everything in a single file (`data/crime_detective.db`)

---

## Project Structure

```
CrimeDetective/
|
|-- Main.java              # Application Entry Point
|-- Game.java              # Main Game Engine & UI Controller
|-- Player.java            # Player State, Inventory, Notebook & Progress
|-- Suspect.java           # Suspect Profiles & Interrogation Engine
|-- Evidence.java          # Evidence Items & Forensic Lab Findings
|-- SaveData.java          # Dual-Backend Save/Load (SQLite + File)
|-- DatabaseManager.java   # JDBC Database Manager (SQLite)
|-- schema.sql             # Complete SQLite Schema & Seed Data
|
|-- data/
|   |-- crime_detective.db # SQLite Database File (auto-created)
|   |-- save.txt           # File-based Game Save (fallback)
|   |-- leaderboard.txt    # File-based Hall of Fame (fallback)
|
|-- README.md              # Project Documentation
```

---

## Database Schema (7 Tables)

| Table                  | Description                                    |
|:-----------------------|:-----------------------------------------------|
| `players`              | Detective player saved state                   |
| `evidence`             | 15 evidence items with forensic analysis data  |
| `suspects`             | 4 suspects with motives, alibis, secrets       |
| `visited_rooms`        | Tracks explored mansion rooms per player       |
| `notebook_notes`       | Detective notebook entries per player          |
| `questioned_suspects`  | Tracks interrogated suspects per player        |
| `leaderboard`          | Hall of Fame completed investigation records   |

---

## How to Compile & Run

### Option 1: File-Only Mode (No SQLite JAR Required)

```bash
javac *.java
java Main
```

The game works fully without the SQLite JAR. Save/load uses `data/save.txt`.

### Option 2: With SQLite Database

1. **Download SQLite JDBC Driver**:
   - Go to: https://github.com/xerial/sqlite-jdbc/releases
   - Download the latest `sqlite-jdbc-*.jar` (e.g., `sqlite-jdbc-3.46.1.0.jar`)
   - Place the JAR file in the `CrimeDetective/` project folder

2. **Compile with JDBC driver on classpath**:
   ```bash
   javac -cp ".;sqlite-jdbc-3.46.1.0.jar" *.java
   ```

3. **Run with JDBC driver on classpath**:
   ```bash
   java -cp ".;sqlite-jdbc-3.46.1.0.jar" Main
   ```

> **Note (Linux/Mac)**: Replace `;` with `:` in the classpath separator.

The database file `data/crime_detective.db` is **created automatically** on first run — no server setup needed!

---

## SQL Concepts Demonstrated

- `CREATE TABLE IF NOT EXISTS` with constraints
- `PRIMARY KEY`, `FOREIGN KEY` with `ON DELETE CASCADE`
- `INTEGER PRIMARY KEY AUTOINCREMENT` (SQLite auto-ID)
- `INSERT INTO` with batch operations
- `SELECT`, `UPDATE`, `DELETE` (full CRUD)
- `PreparedStatement` for parameterized queries (SQL injection prevention)
- `ResultSet` iteration and column extraction
- `DriverManager.getConnection()` for JDBC connection management
- `Transaction Management` with `commit()` and `rollback()`
- `ORDER BY`, `LIMIT`, `COUNT(*)` aggregate functions
- `CREATE INDEX IF NOT EXISTS` for query performance
- `PRAGMA foreign_keys = ON` (SQLite-specific)
- `last_insert_rowid()` for retrieving auto-generated IDs
- `datetime('now','localtime')` and `date('now','localtime')` (SQLite date functions)

---

## Java Concepts Demonstrated

- Classes, Objects, Constructors, Encapsulation
- ArrayList, List, Generics
- Scanner, Switch, If-Else, Loops
- File I/O (BufferedReader, PrintWriter, FileWriter)
- Exception Handling (try-catch-finally)
- java.sql.* (Connection, PreparedStatement, Statement, ResultSet, DriverManager)
- LocalDate, DateTimeFormatter
- String formatting, StringBuilder
- Static methods and factory patterns

---

## Sample Gameplay

1. **Start**: Enter Detective Name, read case briefing
2. **Explore**: Visit Office, observe crime scene, collect Knife and Watch
3. **Analyze**: Run lab tests on Knife (reveals John Carter's fingerprint)
4. **Interrogate**: Question John Carter, catch alibi contradiction
5. **Save**: Game saved to SQLite database AND data/save.txt
6. **Solve**: Accuse John Carter -> Case Solved! Legendary Detective!
7. **Leaderboard**: Score recorded in database leaderboard table

---

## License

Developed with Core Java + SQLite JDBC. Open for educational use.
