import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles game persistence for Crime Detective.
 * Supports dual save/load backends:
 *   1. PRIMARY   - MySQL database via DatabaseManager (JDBC)
 *   2. FALLBACK  - Plain-text file handling (data/save.txt, data/leaderboard.txt)
 *
 * If a DatabaseManager connection is available, SQL operations are used.
 * Otherwise, the system automatically falls back to text file persistence.
 */
public class SaveData {

    private static final String DATA_DIR = "data";
    private static final String SAVE_FILE_PATH = "data/save.txt";
    private static final String LEADERBOARD_FILE_PATH = "data/leaderboard.txt";

    // ======================================================================
    //                    SAVE GAME (Dual Backend)
    // ======================================================================

    /**
     * Saves the current game state. Attempts SQL first, falls back to file.
     * @param player       The player state to save.
     * @param evidenceList The master evidence list.
     * @param suspectList  The master suspect list.
     * @param dbManager    The database manager (can be null for file-only mode).
     */
    public static boolean saveGame(Player player, List<Evidence> evidenceList,
                                   List<Suspect> suspectList, DatabaseManager dbManager) {
        if (player == null) {
            System.out.println("[X] Save Error: Player context is null.");
            return false;
        }

        boolean dbSaved = false;

        // Attempt SQL save first
        if (dbManager != null && dbManager.isConnected()) {
            dbSaved = dbManager.savePlayerState(player, evidenceList, suspectList);
        }

        // Always save to file as backup
        boolean fileSaved = saveToFile(player, evidenceList, suspectList);

        if (dbSaved && fileSaved) {
            System.out.println("  [V] Game saved to BOTH Database and File.");
        } else if (dbSaved) {
            System.out.println("  [V] Game saved to Database only.");
        } else if (fileSaved) {
            System.out.println("  [V] Game saved to File only (Database unavailable).");
        } else {
            System.out.println("  [X] Save failed on both backends!");
        }

        return dbSaved || fileSaved;
    }

    // ======================================================================
    //                    LOAD GAME (Dual Backend)
    // ======================================================================

    /**
     * Loads a saved game state. Attempts SQL first, falls back to file.
     * @param evidenceList The master evidence list to restore states into.
     * @param suspectList  The master suspect list to restore states into.
     * @param dbManager    The database manager (can be null for file-only mode).
     * @return Loaded Player object, or null if no save exists.
     */
    public static Player loadGame(List<Evidence> evidenceList, List<Suspect> suspectList,
                                  DatabaseManager dbManager) {
        // Attempt SQL load first
        if (dbManager != null && dbManager.isConnected()) {
            Player dbPlayer = dbManager.loadPlayerState(evidenceList, suspectList);
            if (dbPlayer != null) {
                System.out.println("  [V] Game loaded from Database.");
                return dbPlayer;
            }
        }

        // Fallback to file load
        Player filePlayer = loadFromFile(evidenceList, suspectList);
        if (filePlayer != null) {
            System.out.println("  [V] Game loaded from File (Database unavailable).");
        }
        return filePlayer;
    }

    // ======================================================================
    //                    LEADERBOARD (Dual Backend)
    // ======================================================================

    /**
     * Records a leaderboard entry to both database and file.
     */
    public static void addLeaderboardRecord(String record, DatabaseManager dbManager,
                                            String playerName, int score, String rank, String stars) {
        // Database save
        if (dbManager != null && dbManager.isConnected()) {
            dbManager.addLeaderboardRecord(playerName, score, rank, stars);
        }

        // File save (always)
        addLeaderboardToFile(record);
    }

    /**
     * Shows leaderboard from database if available, otherwise from file.
     */
    public static void showLeaderboard(DatabaseManager dbManager) {
        if (dbManager != null && dbManager.isConnected()) {
            dbManager.showLeaderboard();
        } else {
            showLeaderboardFromFile();
        }
    }

    // ======================================================================
    //              FILE-BASED PERSISTENCE (Fallback)
    // ======================================================================

    /**
     * Saves current game state to data/save.txt (plain text).
     */
    private static boolean saveToFile(Player player, List<Evidence> evidenceList,
                                      List<Suspect> suspectList) {
        try {
            File folder = new File(DATA_DIR);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            PrintWriter writer = new PrintWriter(new FileWriter(SAVE_FILE_PATH));

            // Section 1: PLAYER
            writer.println("[PLAYER]");
            writer.println("name=" + player.getName());
            writer.println("score=" + player.getScore());
            writer.println("startTime=" + player.getStartTime());
            writer.println("caseSolved=" + player.isCaseSolved());

            // Section 2: VISITED_ROOMS
            writer.println("[VISITED_ROOMS]");
            writer.println(player.getVisitedRooms().size());
            for (String room : player.getVisitedRooms()) {
                writer.println(room);
            }

            // Section 3: QUESTIONED_SUSPECTS
            writer.println("[QUESTIONED_SUSPECTS]");
            writer.println(player.getQuestionedSuspectIds().size());
            for (Integer id : player.getQuestionedSuspectIds()) {
                writer.println(id);
            }

            // Section 4: NOTEBOOK
            writer.println("[NOTEBOOK]");
            writer.println(player.getNotes().size());
            for (String note : player.getNotes()) {
                writer.println(note);
            }

            // Section 5: EVIDENCE_STATES (id|collected|analyzed)
            writer.println("[EVIDENCE_STATES]");
            if (evidenceList != null) {
                writer.println(evidenceList.size());
                for (Evidence e : evidenceList) {
                    writer.println(e.getId() + "|" + e.isCollected() + "|" + e.isAnalyzed());
                }
            } else {
                writer.println(0);
            }

            // Section 6: SUSPECT_STATES (id|questioned)
            writer.println("[SUSPECT_STATES]");
            if (suspectList != null) {
                writer.println(suspectList.size());
                for (Suspect s : suspectList) {
                    writer.println(s.getId() + "|" + s.isQuestioned());
                }
            } else {
                writer.println(0);
            }

            writer.close();

            System.out.println("\n+----------------------------------------------------+");
            System.out.println("| [V] GAME SAVED TO FILE SUCCESSFULLY                |");
            System.out.println("+----------------------------------------------------+");
            System.out.println("  Save Location: " + SAVE_FILE_PATH);
            System.out.println("  Detective    : " + player.getName());
            System.out.println("  Score        : " + player.getScore() + " pts (" + player.getRank() + ")");
            System.out.println("+----------------------------------------------------+");
            return true;

        } catch (IOException e) {
            System.out.println("[X] Error saving to file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads saved game state from data/save.txt.
     * @return Initialized Player object, or null if loading fails.
     */
    private static Player loadFromFile(List<Evidence> evidenceList, List<Suspect> suspectList) {
        File file = new File(SAVE_FILE_PATH);
        if (!file.exists()) {
            System.out.println("\n[!] No save file found at " + SAVE_FILE_PATH);
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            Player player = null;
            String currentSection = "";

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line;
                    continue;
                }

                switch (currentSection) {
                    case "[PLAYER]":
                        if (line.startsWith("name=")) {
                            String name = line.substring(5);
                            player = new Player(name);
                        } else if (player != null && line.startsWith("score=")) {
                            player.setScore(Integer.parseInt(line.substring(6)));
                        } else if (player != null && line.startsWith("startTime=")) {
                            player.setStartTime(Long.parseLong(line.substring(10)));
                        } else if (player != null && line.startsWith("caseSolved=")) {
                            player.setCaseSolved(Boolean.parseBoolean(line.substring(11)));
                        }
                        break;

                    case "[VISITED_ROOMS]":
                        int roomCount = Integer.parseInt(line);
                        for (int i = 0; i < roomCount; i++) {
                            String room = reader.readLine();
                            if (room != null && player != null) {
                                player.visitRoom(room.trim());
                            }
                        }
                        break;

                    case "[QUESTIONED_SUSPECTS]":
                        int suspectCount = Integer.parseInt(line);
                        for (int i = 0; i < suspectCount; i++) {
                            String sidStr = reader.readLine();
                            if (sidStr != null && player != null) {
                                int sid = Integer.parseInt(sidStr.trim());
                                player.recordQuestionedSuspect(sid);
                            }
                        }
                        break;

                    case "[NOTEBOOK]":
                        int noteCount = Integer.parseInt(line);
                        for (int i = 0; i < noteCount; i++) {
                            String note = reader.readLine();
                            if (note != null && player != null) {
                                player.addNote(note.trim());
                            }
                        }
                        break;

                    case "[EVIDENCE_STATES]":
                        int evCount = Integer.parseInt(line);
                        for (int i = 0; i < evCount; i++) {
                            String evLine = reader.readLine();
                            if (evLine != null) {
                                String[] parts = evLine.split("\\|");
                                if (parts.length >= 3 && evidenceList != null) {
                                    int id = Integer.parseInt(parts[0]);
                                    boolean collected = Boolean.parseBoolean(parts[1]);
                                    boolean analyzed = Boolean.parseBoolean(parts[2]);

                                    for (Evidence e : evidenceList) {
                                        if (e.getId() == id) {
                                            e.setCollected(collected);
                                            e.setAnalyzed(analyzed);
                                            if (collected && player != null) {
                                                player.addEvidence(e);
                                            }
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        break;

                    case "[SUSPECT_STATES]":
                        int sCount = Integer.parseInt(line);
                        for (int i = 0; i < sCount; i++) {
                            String sLine = reader.readLine();
                            if (sLine != null) {
                                String[] parts = sLine.split("\\|");
                                if (parts.length >= 2 && suspectList != null) {
                                    int id = Integer.parseInt(parts[0]);
                                    boolean questioned = Boolean.parseBoolean(parts[1]);

                                    for (Suspect s : suspectList) {
                                        if (s.getId() == id) {
                                            s.setQuestioned(questioned);
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        break;
                }
            }

            if (player != null) {
                System.out.println("\n+----------------------------------------------------+");
                System.out.println("| [V] SAVE FILE LOADED SUCCESSFULLY                  |");
                System.out.println("+----------------------------------------------------+");
                System.out.println("  Detective : " + player.getName());
                System.out.println("  Score     : " + player.getScore() + " pts (" + player.getRank() + ")");
                System.out.println("  Progress  : " + player.calculateProgressPercentage() + "%");
                System.out.println("+----------------------------------------------------+");
            }
            return player;

        } catch (Exception e) {
            System.out.println("[X] Failed to load save file: " + e.getMessage());
            return null;
        }
    }

    /**
     * Appends a leaderboard record to data/leaderboard.txt
     */
    private static void addLeaderboardToFile(String record) {
        try {
            File folder = new File(DATA_DIR);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            PrintWriter writer = new PrintWriter(new FileWriter(LEADERBOARD_FILE_PATH, true));
            writer.println(record);
            writer.close();
        } catch (IOException e) {
            System.out.println("[!] Failed to record leaderboard to file: " + e.getMessage());
        }
    }

    /**
     * Displays all leaderboard records from data/leaderboard.txt
     */
    private static void showLeaderboardFromFile() {
        System.out.println("\n==================================================================");
        System.out.println("                 CRIME DETECTIVE - HALL OF FAME                   ");
        System.out.println("==================================================================");

        File file = new File(LEADERBOARD_FILE_PATH);
        if (!file.exists()) {
            System.out.println("  No leaderboard records found yet. Solve a case to enter the Hall of Fame!");
            System.out.println("==================================================================");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int rank = 1;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    System.out.printf("  %2d. %s\n", rank++, line.trim());
                }
            }
        } catch (IOException e) {
            System.out.println("  Error reading leaderboard: " + e.getMessage());
        }
        System.out.println("==================================================================\n");
    }
}