import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager handles all JDBC database operations for Crime Detective.
 * Uses SQLite via JDBC (java.sql.*) for lightweight file-based SQL persistence.
 * The database file is stored at data/crime_detective.db (no server required).
 *
 * SETUP INSTRUCTIONS:
 * 1. Download sqlite-jdbc JAR from https://github.com/xerial/sqlite-jdbc/releases
 * 2. Place sqlite-jdbc-*.jar in the project folder
 * 3. Compile:  javac -cp ".;sqlite-jdbc-*.jar" *.java
 * 4. Run:      java -cp ".;sqlite-jdbc-*.jar" Main
 */
public class DatabaseManager {

    // ---------- Connection Configuration ----------
    private static final String DB_FILE = "data/crime_detective.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;

    private Connection connection;
    private boolean connected;

    public DatabaseManager() {
        this.connection = null;
        this.connected = false;
    }

    /**
     * Attempts to establish a JDBC connection to the SQLite database.
     * Creates the database file automatically if it does not exist.
     * @return true if connection succeeded, false otherwise.
     */
    public boolean connect() {
        try {
            // Ensure data directory exists
            java.io.File dataDir = new java.io.File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }

            // Load SQLite JDBC Driver
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connected = true;

            // Enable foreign keys (SQLite has them disabled by default)
            Statement pragma = connection.createStatement();
            pragma.execute("PRAGMA foreign_keys = ON");
            pragma.close();

            System.out.println("\n+----------------------------------------------------+");
            System.out.println("| [DB] SQLite DATABASE CONNECTION ESTABLISHED         |");
            System.out.println("+----------------------------------------------------+");
            System.out.println("  File   : " + DB_FILE);
            System.out.println("  Driver : SQLite JDBC");
            System.out.println("  Status : Connected Successfully");
            System.out.println("+----------------------------------------------------+");

            return true;
        } catch (ClassNotFoundException e) {
            System.out.println("\n[DB] SQLite JDBC Driver not found on classpath.");
            System.out.println("     Download sqlite-jdbc-*.jar and place it in the project folder.");
            System.out.println("     Falling back to file-based save system.");
            connected = false;
            return false;
        } catch (SQLException e) {
            System.out.println("\n[DB] Could not connect to SQLite: " + e.getMessage());
            System.out.println("     Falling back to file-based save system.");
            connected = false;
            return false;
        }
    }

    /**
     * Closes the active database connection.
     */
    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
                connected = false;
                System.out.println("[DB] Database connection closed.");
            } catch (SQLException e) {
                System.out.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }

    public boolean isConnected() {
        return connected && connection != null;
    }

    public Connection getConnection() {
        return connection;
    }

    // ---------- Schema Initialization (DDL) ----------

    /**
     * Creates all required database tables if they do not exist.
     */
    public void initializeTables() {
        if (!isConnected()) return;

        try (Statement stmt = connection.createStatement()) {

            // 1. Players Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS players (" +
                "  player_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  name TEXT NOT NULL," +
                "  score INTEGER DEFAULT 0," +
                "  rank_title TEXT DEFAULT 'Rookie Detective'," +
                "  stars TEXT DEFAULT ''," +
                "  start_time INTEGER DEFAULT 0," +
                "  case_solved INTEGER DEFAULT 0," +
                "  created_at TEXT DEFAULT (datetime('now','localtime'))" +
                ")"
            );

            // 2. Evidence Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS evidence (" +
                "  evidence_id INTEGER PRIMARY KEY," +
                "  name TEXT NOT NULL," +
                "  description TEXT," +
                "  location TEXT," +
                "  importance INTEGER DEFAULT 5," +
                "  collected INTEGER DEFAULT 0," +
                "  analyzed INTEGER DEFAULT 0," +
                "  analysis_result TEXT," +
                "  notebook_clue TEXT" +
                ")"
            );

            // 3. Suspects Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS suspects (" +
                "  suspect_id INTEGER PRIMARY KEY," +
                "  name TEXT NOT NULL," +
                "  age INTEGER," +
                "  occupation TEXT," +
                "  relationship TEXT," +
                "  motive TEXT," +
                "  alibi TEXT," +
                "  secret TEXT," +
                "  guilty INTEGER DEFAULT 0," +
                "  questioned INTEGER DEFAULT 0" +
                ")"
            );

            // 4. Visited Rooms Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS visited_rooms (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  player_id INTEGER NOT NULL," +
                "  room_name TEXT NOT NULL," +
                "  FOREIGN KEY (player_id) REFERENCES players(player_id) ON DELETE CASCADE" +
                ")"
            );

            // 5. Notebook Notes Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS notebook_notes (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  player_id INTEGER NOT NULL," +
                "  note_text TEXT NOT NULL," +
                "  FOREIGN KEY (player_id) REFERENCES players(player_id) ON DELETE CASCADE" +
                ")"
            );

            // 6. Leaderboard Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS leaderboard (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  player_name TEXT NOT NULL," +
                "  score INTEGER DEFAULT 0," +
                "  rank_title TEXT," +
                "  stars TEXT," +
                "  record_date TEXT," +
                "  created_at TEXT DEFAULT (datetime('now','localtime'))" +
                ")"
            );

            // 7. Questioned Suspects Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS questioned_suspects (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  player_id INTEGER NOT NULL," +
                "  suspect_id INTEGER NOT NULL," +
                "  FOREIGN KEY (player_id) REFERENCES players(player_id) ON DELETE CASCADE" +
                ")"
            );

            System.out.println("[DB] All database tables initialized successfully.");

        } catch (SQLException e) {
            System.out.println("[DB] Error creating tables: " + e.getMessage());
        }
    }

    // ---------- Seed Data (Initial Evidence & Suspects) ----------

    /**
     * Inserts default evidence and suspect data into the database
     * only if the tables are currently empty.
     */
    public void seedData(List<Evidence> evidenceList, List<Suspect> suspectList) {
        if (!isConnected()) return;

        try {
            Statement stmt = connection.createStatement();

            // Check if evidence table already has data
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM evidence");
            rs.next();
            int evidenceCount = rs.getInt(1);
            rs.close();

            if (evidenceCount == 0 && evidenceList != null) {
                String sql = "INSERT INTO evidence (evidence_id, name, description, location, importance, " +
                             "collected, analyzed, analysis_result, notebook_clue) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = connection.prepareStatement(sql);
                for (Evidence e : evidenceList) {
                    pstmt.setInt(1, e.getId());
                    pstmt.setString(2, e.getName());
                    pstmt.setString(3, e.getDescription());
                    pstmt.setString(4, e.getLocation());
                    pstmt.setInt(5, e.getImportance());
                    pstmt.setInt(6, e.isCollected() ? 1 : 0);
                    pstmt.setInt(7, e.isAnalyzed() ? 1 : 0);
                    pstmt.setString(8, e.getAnalysisResult());
                    pstmt.setString(9, e.getNotebookClue());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                pstmt.close();
                System.out.println("[DB] Seeded " + evidenceList.size() + " evidence records.");
            }

            // Check if suspects table already has data
            rs = stmt.executeQuery("SELECT COUNT(*) FROM suspects");
            rs.next();
            int suspectCount = rs.getInt(1);
            rs.close();

            if (suspectCount == 0 && suspectList != null) {
                String sql = "INSERT INTO suspects (suspect_id, name, age, occupation, relationship, " +
                             "motive, alibi, secret, guilty, questioned) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = connection.prepareStatement(sql);
                for (Suspect s : suspectList) {
                    pstmt.setInt(1, s.getId());
                    pstmt.setString(2, s.getName());
                    pstmt.setInt(3, s.getAge());
                    pstmt.setString(4, s.getOccupation());
                    pstmt.setString(5, s.getRelationship());
                    pstmt.setString(6, s.getMotive());
                    pstmt.setString(7, s.getAlibi());
                    pstmt.setString(8, s.getSecret());
                    pstmt.setInt(9, s.isGuilty() ? 1 : 0);
                    pstmt.setInt(10, s.isQuestioned() ? 1 : 0);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                pstmt.close();
                System.out.println("[DB] Seeded " + suspectList.size() + " suspect records.");
            }

            stmt.close();
        } catch (SQLException e) {
            System.out.println("[DB] Error seeding data: " + e.getMessage());
        }
    }

    // ---------- SAVE: Player State to Database ----------

    /**
     * Saves the complete player game state to SQLite.
     * Deletes any previous save and inserts fresh data within a transaction.
     */
    public boolean savePlayerState(Player player, List<Evidence> evidenceList, List<Suspect> suspectList) {
        if (!isConnected() || player == null) return false;

        try {
            connection.setAutoCommit(false); // Transaction Start

            // Step 1: Clear previous save data
            Statement clearStmt = connection.createStatement();
            clearStmt.executeUpdate("DELETE FROM notebook_notes");
            clearStmt.executeUpdate("DELETE FROM visited_rooms");
            clearStmt.executeUpdate("DELETE FROM questioned_suspects");
            clearStmt.executeUpdate("DELETE FROM players");
            clearStmt.close();

            // Step 2: Insert Player Record
            String playerSql = "INSERT INTO players (name, score, rank_title, stars, start_time, case_solved) " +
                               "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement playerStmt = connection.prepareStatement(playerSql);
            playerStmt.setString(1, player.getName());
            playerStmt.setInt(2, player.getScore());
            playerStmt.setString(3, player.getRank());
            playerStmt.setString(4, player.getStars());
            playerStmt.setLong(5, player.getStartTime());
            playerStmt.setInt(6, player.isCaseSolved() ? 1 : 0);
            playerStmt.executeUpdate();
            playerStmt.close();

            // Get auto-generated player_id using last_insert_rowid()
            Statement idStmt = connection.createStatement();
            ResultSet idRs = idStmt.executeQuery("SELECT last_insert_rowid()");
            int playerId = 1;
            if (idRs.next()) {
                playerId = idRs.getInt(1);
            }
            idRs.close();
            idStmt.close();

            // Step 3: Insert Visited Rooms
            if (!player.getVisitedRooms().isEmpty()) {
                String roomSql = "INSERT INTO visited_rooms (player_id, room_name) VALUES (?, ?)";
                PreparedStatement roomStmt = connection.prepareStatement(roomSql);
                for (String room : player.getVisitedRooms()) {
                    roomStmt.setInt(1, playerId);
                    roomStmt.setString(2, room);
                    roomStmt.addBatch();
                }
                roomStmt.executeBatch();
                roomStmt.close();
            }

            // Step 4: Insert Notebook Notes
            if (!player.getNotes().isEmpty()) {
                String noteSql = "INSERT INTO notebook_notes (player_id, note_text) VALUES (?, ?)";
                PreparedStatement noteStmt = connection.prepareStatement(noteSql);
                for (String note : player.getNotes()) {
                    noteStmt.setInt(1, playerId);
                    noteStmt.setString(2, note);
                    noteStmt.addBatch();
                }
                noteStmt.executeBatch();
                noteStmt.close();
            }

            // Step 5: Insert Questioned Suspect IDs
            if (!player.getQuestionedSuspectIds().isEmpty()) {
                String qSql = "INSERT INTO questioned_suspects (player_id, suspect_id) VALUES (?, ?)";
                PreparedStatement qStmt = connection.prepareStatement(qSql);
                for (Integer sid : player.getQuestionedSuspectIds()) {
                    qStmt.setInt(1, playerId);
                    qStmt.setInt(2, sid);
                    qStmt.addBatch();
                }
                qStmt.executeBatch();
                qStmt.close();
            }

            // Step 6: Update Evidence States
            if (evidenceList != null) {
                String evSql = "UPDATE evidence SET collected = ?, analyzed = ? WHERE evidence_id = ?";
                PreparedStatement evStmt = connection.prepareStatement(evSql);
                for (Evidence e : evidenceList) {
                    evStmt.setInt(1, e.isCollected() ? 1 : 0);
                    evStmt.setInt(2, e.isAnalyzed() ? 1 : 0);
                    evStmt.setInt(3, e.getId());
                    evStmt.addBatch();
                }
                evStmt.executeBatch();
                evStmt.close();
            }

            // Step 7: Update Suspect States
            if (suspectList != null) {
                String sSql = "UPDATE suspects SET questioned = ? WHERE suspect_id = ?";
                PreparedStatement sStmt = connection.prepareStatement(sSql);
                for (Suspect s : suspectList) {
                    sStmt.setInt(1, s.isQuestioned() ? 1 : 0);
                    sStmt.setInt(2, s.getId());
                    sStmt.addBatch();
                }
                sStmt.executeBatch();
                sStmt.close();
            }

            connection.commit(); // Transaction Commit
            connection.setAutoCommit(true);

            System.out.println("\n+----------------------------------------------------+");
            System.out.println("| [DB] GAME SAVED TO SQLite DATABASE SUCCESSFULLY    |");
            System.out.println("+----------------------------------------------------+");
            System.out.println("  Database : " + DB_FILE);
            System.out.println("  Player ID: " + playerId);
            System.out.println("  Detective: " + player.getName());
            System.out.println("  Score    : " + player.getScore() + " pts (" + player.getRank() + ")");
            System.out.println("  Rooms    : " + player.getVisitedRooms().size() + " visited");
            System.out.println("  Evidence : " + player.getInventory().size() + " collected");
            System.out.println("  Notes    : " + player.getNotes().size() + " entries");
            System.out.println("+----------------------------------------------------+");

            return true;

        } catch (SQLException e) {
            System.out.println("[DB] Error saving to database: " + e.getMessage());
            try {
                connection.rollback();
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                // Ignore rollback errors
            }
            return false;
        }
    }

    // ---------- LOAD: Player State from Database ----------

    /**
     * Loads the most recent player save from the SQLite database.
     * @return Loaded Player object, or null if no save exists.
     */
    public Player loadPlayerState(List<Evidence> evidenceList, List<Suspect> suspectList) {
        if (!isConnected()) return null;

        try {
            // Step 1: Load Player Record (most recent)
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM players ORDER BY player_id DESC LIMIT 1");

            if (!rs.next()) {
                System.out.println("[DB] No saved game found in database.");
                rs.close();
                stmt.close();
                return null;
            }

            int playerId = rs.getInt("player_id");
            String name = rs.getString("name");
            int score = rs.getInt("score");
            long startTime = rs.getLong("start_time");
            boolean caseSolved = rs.getInt("case_solved") == 1;
            rs.close();

            Player player = new Player(name);
            player.setScore(score);
            player.setStartTime(startTime);
            player.setCaseSolved(caseSolved);

            // Step 2: Load Visited Rooms
            PreparedStatement roomStmt = connection.prepareStatement(
                "SELECT room_name FROM visited_rooms WHERE player_id = ?");
            roomStmt.setInt(1, playerId);
            ResultSet roomRs = roomStmt.executeQuery();
            while (roomRs.next()) {
                player.visitRoom(roomRs.getString("room_name"));
            }
            roomRs.close();
            roomStmt.close();

            // Step 3: Load Notebook Notes
            PreparedStatement noteStmt = connection.prepareStatement(
                "SELECT note_text FROM notebook_notes WHERE player_id = ? ORDER BY id");
            noteStmt.setInt(1, playerId);
            ResultSet noteRs = noteStmt.executeQuery();
            while (noteRs.next()) {
                player.addNote(noteRs.getString("note_text"));
            }
            noteRs.close();
            noteStmt.close();

            // Step 4: Load Questioned Suspects
            PreparedStatement qStmt = connection.prepareStatement(
                "SELECT suspect_id FROM questioned_suspects WHERE player_id = ?");
            qStmt.setInt(1, playerId);
            ResultSet qRs = qStmt.executeQuery();
            while (qRs.next()) {
                player.recordQuestionedSuspect(qRs.getInt("suspect_id"));
            }
            qRs.close();
            qStmt.close();

            // Step 5: Restore Evidence States
            if (evidenceList != null) {
                PreparedStatement evStmt = connection.prepareStatement(
                    "SELECT evidence_id, collected, analyzed FROM evidence");
                ResultSet evRs = evStmt.executeQuery();
                while (evRs.next()) {
                    int evId = evRs.getInt("evidence_id");
                    boolean collected = evRs.getInt("collected") == 1;
                    boolean analyzed = evRs.getInt("analyzed") == 1;

                    for (Evidence e : evidenceList) {
                        if (e.getId() == evId) {
                            e.setCollected(collected);
                            e.setAnalyzed(analyzed);
                            if (collected) {
                                player.addEvidence(e);
                            }
                            break;
                        }
                    }
                }
                evRs.close();
                evStmt.close();
            }

            // Step 6: Restore Suspect States
            if (suspectList != null) {
                PreparedStatement sStmt = connection.prepareStatement(
                    "SELECT suspect_id, questioned FROM suspects");
                ResultSet sRs = sStmt.executeQuery();
                while (sRs.next()) {
                    int sId = sRs.getInt("suspect_id");
                    boolean questioned = sRs.getInt("questioned") == 1;

                    for (Suspect s : suspectList) {
                        if (s.getId() == sId) {
                            s.setQuestioned(questioned);
                            break;
                        }
                    }
                }
                sRs.close();
                sStmt.close();
            }

            stmt.close();

            System.out.println("\n+----------------------------------------------------+");
            System.out.println("| [DB] SAVE LOADED FROM SQLite SUCCESSFULLY          |");
            System.out.println("+----------------------------------------------------+");
            System.out.println("  Detective : " + player.getName());
            System.out.println("  Score     : " + player.getScore() + " pts (" + player.getRank() + ")");
            System.out.println("  Progress  : " + player.calculateProgressPercentage() + "%");
            System.out.println("+----------------------------------------------------+");

            return player;

        } catch (SQLException e) {
            System.out.println("[DB] Error loading from database: " + e.getMessage());
            return null;
        }
    }

    // ---------- LEADERBOARD Operations ----------

    /**
     * Adds a completed case record to the leaderboard table.
     */
    public void addLeaderboardRecord(String playerName, int score, String rank, String stars) {
        if (!isConnected()) return;

        try {
            String sql = "INSERT INTO leaderboard (player_name, score, rank_title, stars, record_date) " +
                         "VALUES (?, ?, ?, ?, date('now','localtime'))";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, playerName);
            pstmt.setInt(2, score);
            pstmt.setString(3, rank);
            pstmt.setString(4, stars);
            pstmt.executeUpdate();
            pstmt.close();

            System.out.println("[DB] Leaderboard record saved to database.");
        } catch (SQLException e) {
            System.out.println("[DB] Error saving leaderboard: " + e.getMessage());
        }
    }

    /**
     * Displays all leaderboard records from the database, ordered by score descending.
     */
    public void showLeaderboard() {
        if (!isConnected()) return;

        System.out.println("\n==================================================================");
        System.out.println("          CRIME DETECTIVE - HALL OF FAME (SQLite)                 ");
        System.out.println("==================================================================");
        System.out.printf("  %-4s %-18s %-6s %-20s %-8s %-12s\n",
                "Rank", "Detective", "Score", "Title", "Stars", "Date");
        System.out.println("------------------------------------------------------------------");

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT player_name, score, rank_title, stars, record_date " +
                "FROM leaderboard ORDER BY score DESC"
            );

            int rank = 1;
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                System.out.printf("  %-4d %-18s %-6d %-20s %-8s %-12s\n",
                        rank++,
                        rs.getString("player_name"),
                        rs.getInt("score"),
                        rs.getString("rank_title"),
                        rs.getString("stars"),
                        rs.getString("record_date"));
            }

            if (!hasRecords) {
                System.out.println("  No leaderboard records found. Solve a case to enter the Hall of Fame!");
            }

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("  [DB] Error reading leaderboard: " + e.getMessage());
        }
        System.out.println("==================================================================\n");
    }

    // ---------- Utility: View All Tables (Debug) ----------

    /**
     * Displays row counts for all game tables.
     */
    public void showTableStatus() {
        if (!isConnected()) return;

        System.out.println("\n--- DATABASE TABLE STATUS ---");
        String[] tables = {"players", "evidence", "suspects", "visited_rooms", "notebook_notes",
                           "questioned_suspects", "leaderboard"};

        try {
            Statement stmt = connection.createStatement();
            for (String table : tables) {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table);
                rs.next();
                System.out.printf("  %-25s : %d rows\n", table, rs.getInt(1));
                rs.close();
            }
            stmt.close();
        } catch (SQLException e) {
            System.out.println("  Error: " + e.getMessage());
        }
        System.out.println("-----------------------------\n");
    }
}
