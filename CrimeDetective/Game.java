import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main game engine for Crime Detective: An Interactive Murder Mystery Investigation Game.
 * Controls game initialization, crime scene exploration across 9 rooms, suspect interrogations,
 * forensic lab analysis of 15 evidence items, detective notebook, inventory, save/load system,
 * dynamic progress calculation, and final case resolution.
 *
 * Now integrates with MySQL database via DatabaseManager (JDBC).
 * Falls back to file-based persistence if database is unavailable.
 */
public class Game {

    private Scanner sc;
    private Player player;
    private List<Evidence> evidenceList;
    private List<Suspect> suspectList;
    private boolean gameRunning;
    private DatabaseManager dbManager;

    public Game() {
        this.sc = new Scanner(System.in);
        this.evidenceList = Evidence.createDefaultEvidenceList();
        this.suspectList = Suspect.createDefaultSuspectList();
        this.gameRunning = true;
        this.dbManager = new DatabaseManager();
    }

    /**
     * Starts the main game application lifecycle.
     */
    public void start() {
        showAsciiBanner();
        loadingScreen();

        // Attempt database connection
        initializeDatabase();

        // Prompt for Detective Name
        System.out.print("\n[?] Enter your Detective Name (Default: Detective Holmes): ");
        String dName = readLine();
        if (dName.trim().isEmpty()) {
            dName = "Detective Holmes";
        }
        player = new Player(dName);

        System.out.println("\nWelcome aboard, " + player.getName() + "!");
        System.out.println("You have been assigned to Case #001: The Mason Mansion Murder.");
        pause();

        // Primary Menu Loop
        while (gameRunning) {
            displayMainMenu();
            int choice = getUserInput(1, 12);

            switch (choice) {
                case 1:
                    startInvestigation();
                    break;
                case 2:
                    exploreCrimeScene();
                    break;
                case 3:
                    interrogateSuspects();
                    break;
                case 4:
                    evidenceLab();
                    break;
                case 5:
                    openNotebook();
                    break;
                case 6:
                    openInventory();
                    break;
                case 7:
                    viewProgress();
                    break;
                case 8:
                    saveGame();
                    break;
                case 9:
                    loadGame();
                    break;
                case 10:
                    solveCase();
                    break;
                case 11:
                    showDatabaseStatus();
                    break;
                case 12:
                    exitGame();
                    break;
                default:
                    System.out.println("[!] Invalid selection. Please choose an option from 1 to 12.");
                    pause();
            }
        }

        // Cleanup database connection on exit
        if (dbManager != null) {
            dbManager.disconnect();
        }
    }

    // ---------- Database Initialization ----------

    private void initializeDatabase() {
        System.out.println("\n--- DATABASE CONNECTIVITY ---");
        boolean connected = dbManager.connect();
        if (connected) {
            loadingAnimation("Initializing database tables");
            dbManager.initializeTables();
            loadingAnimation("Seeding default game data");
            dbManager.seedData(evidenceList, suspectList);
            System.out.println("[DB] Database ready. SQL persistence enabled.");
        } else {
            System.out.println("[DB] Running in FILE-ONLY mode. Game data saved to data/save.txt");
        }
        System.out.println("-----------------------------\n");
    }

    // ---------- Main Menu Display ----------

    private void displayMainMenu() {
        clearScreen();
        int progress = (player != null) ? player.calculateProgressPercentage() : 0;
        String dbStatus = (dbManager != null && dbManager.isConnected()) ? "[SQLite Connected]" : "[File Mode]";

        System.out.println("==================================================================");
        System.out.println("                   CRIME DETECTIVE - MAIN MENU                    ");
        System.out.println("==================================================================");
        System.out.println(" Case File   : #001 - The Mason Mansion Murder");
        System.out.println(" Victim      : Richard Mason (Age 52, CEO)");
        System.out.println(" Time of Death: 10:45 PM | Location: Mason Mansion Office");
        if (player != null) {
            System.out.println(" Detective   : " + player.getName() + " | Rank: " + player.getRank());
            System.out.println(" Score       : " + player.getScore() + "/100 | Progress: " + progress + "%");
        }
        System.out.println(" Storage     : " + dbStatus);
        System.out.println("==================================================================");
        System.out.println(" 1.  Start Investigation (Overview & Briefing)");
        System.out.println(" 2.  Crime Scene (Explore Mansion Rooms)");
        System.out.println(" 3.  Suspects (Interrogate & Profiles)");
        System.out.println(" 4.  Evidence Lab (Forensic Analysis)");
        System.out.println(" 5.  Detective Notebook (Review Clues & Notes)");
        System.out.println(" 6.  Inventory (Inspect Collected Items)");
        System.out.println(" 7.  Investigation Progress (Stats & Dashboard)");
        System.out.println(" 8.  Save Game");
        System.out.println(" 9.  Load Game");
        System.out.println(" 10. Solve Case (Accuse Murderer)");
        System.out.println(" 11. Database Status");
        System.out.println(" 12. Exit Game");
        System.out.println("==================================================================");
        System.out.print("Enter option (1-12): ");
    }

    // ---------- Menu Action Implementations ----------

    private void startInvestigation() {
        clearScreen();
        System.out.println("==================================================================");
        System.out.println("                 CASE BRIEFING: THE MASON MURDER                  ");
        System.out.println("==================================================================");
        System.out.println(" At 10:45 PM tonight, wealthy CEO Richard Mason was found murdered");
        System.out.println(" inside his locked private Office at Mason Mansion.");
        System.out.println();
        System.out.println(" INITIAL POLICE FINDINGS:");
        System.out.println(" - Cause of Death: Stabbing & blunt force trauma.");
        System.out.println(" - Estimated Time of Death: Exactly 10:45 PM (Wristwatch smashed).");
        System.out.println(" - Four individuals were present inside the mansion during the crime.");
        System.out.println(" - One of them is the cold-blooded murderer.");
        System.out.println();
        System.out.println(" SUSPECT LIST:");
        System.out.println("  1. Emily Mason (Wife - Inherits $20M Estate)");
        System.out.println("  2. John Carter (CFO & Business Partner - Audit Dispute)");
        System.out.println("  3. David Brown (Executive Assistant - Disgruntled)");
        System.out.println("  4. Alex Smith (Head of Security - Heavy Debts)");
        System.out.println();
        System.out.println(" YOUR MISSION:");
        System.out.println("  Explore all 9 rooms in Mason Mansion, collect hidden evidence,");
        System.out.println("  conduct lab tests, interrogate suspects, build a solid case,");
        System.out.println("  and accuse the true killer before they escape!");
        System.out.println("==================================================================");
        pause();
    }

    // ---------- Room Exploration Engine (9 Rooms) ----------

    private void exploreCrimeScene() {
        boolean inMansion = true;

        while (inMansion && gameRunning) {
            clearScreen();
            System.out.println("==================================================================");
            System.out.println("                 MASON MANSION - MAP NAVIGATION                   ");
            System.out.println("==================================================================");
            System.out.println(" Select a room to investigate:");
            System.out.println(" 1. Entrance Hall      " + getRoomStatus("Entrance"));
            System.out.println(" 2. Living Room        " + getRoomStatus("Living Room"));
            System.out.println(" 3. Kitchen            " + getRoomStatus("Kitchen"));
            System.out.println(" 4. Office (Crime Scene)" + getRoomStatus("Office"));
            System.out.println(" 5. Bedroom            " + getRoomStatus("Bedroom"));
            System.out.println(" 6. Garden             " + getRoomStatus("Garden"));
            System.out.println(" 7. Garage             " + getRoomStatus("Garage"));
            System.out.println(" 8. Basement           " + getRoomStatus("Basement"));
            System.out.println(" 9. Security Room      " + getRoomStatus("Security Room"));
            System.out.println(" 10. Return to Main Menu");
            System.out.println("==================================================================");
            System.out.print("Choose room (1-10): ");

            int choice = getUserInput(1, 10);
            if (choice == 10 || !gameRunning) {
                inMansion = false;
                break;
            }

            String roomName = getRoomNameById(choice);
            if (roomName != null) {
                investigateRoom(roomName);
            }
        }
    }

    private String getRoomNameById(int id) {
        switch (id) {
            case 1: return "Entrance";
            case 2: return "Living Room";
            case 3: return "Kitchen";
            case 4: return "Office";
            case 5: return "Bedroom";
            case 6: return "Garden";
            case 7: return "Garage";
            case 8: return "Basement";
            case 9: return "Security Room";
            default: return null;
        }
    }

    private String getRoomStatus(String roomName) {
        if (player.visited(roomName)) {
            return "[Visited]";
        }
        return "[Unexplored]";
    }

    private void investigateRoom(String roomName) {
        player.visitRoom(roomName);
        boolean inRoom = true;

        while (inRoom && gameRunning) {
            clearScreen();
            System.out.println("==================================================================");
            System.out.println("               ROOM INVESTIGATION: " + roomName.toUpperCase());
            System.out.println("==================================================================");
            displayRoomDescription(roomName);
            System.out.println("------------------------------------------------------------------");
            System.out.println(" ACTIONS:");
            System.out.println(" 1. Observe Room Details");
            System.out.println(" 2. Search Room for Hidden Evidence");
            System.out.println(" 3. Collect Unsecured Evidence");
            System.out.println(" 4. Leave Room");
            System.out.println("==================================================================");
            System.out.print("Select action (1-4): ");

            int action = getUserInput(1, 4);
            switch (action) {
                case 1:
                    showRoomObservations(roomName);
                    pause();
                    break;
                case 2:
                    searchRoomForEvidence(roomName);
                    pause();
                    break;
                case 3:
                    collectRoomEvidenceMenu(roomName);
                    pause();
                    break;
                case 4:
                    inRoom = false;
                    break;
            }
        }
    }

    private void displayRoomDescription(String roomName) {
        switch (roomName) {
            case "Entrance":
                System.out.println(" Description: A grand foyer with marble floors, high ceilings, and a massive");
                System.out.println(" crystal chandelier. Heavy oak doors frame the front archway.");
                break;
            case "Living Room":
                System.out.println(" Description: An elegant sitting room featuring plush velvet furniture, a glowing");
                System.out.println(" fireplace, and a mahogany bar cabinet stocked with expensive spirits.");
                break;
            case "Kitchen":
                System.out.println(" Description: A state-of-the-art commercial kitchen with stainless steel counters,");
                System.out.println(" polished knives in a block, and tea kettles on the stove.");
                break;
            case "Office":
                System.out.println(" Description: THE CRIME SCENE. A lavish private study with a heavy oak desk.");
                System.out.println(" Richard Mason's body was found slumped in his leather chair here at 10:45 PM.");
                break;
            case "Bedroom":
                System.out.println(" Description: Master suite with a king-sized canopy bed, walk-in closet, and an");
                System.out.println(" ornate vanity desk filled with personal letters and jewelry.");
                break;
            case "Garden":
                System.out.println(" Description: Manicured rear lawns, stone fountains, and flowerbeds drenched by");
                System.out.println(" recent rainstorms. Damp earth lines the stone footpaths.");
                break;
            case "Garage":
                System.out.println(" Description: A 4-car garage containing luxury sports cars, heavy power tools, and");
                System.out.println(" workbench drawers stocked with maintenance gear.");
                break;
            case "Basement":
                System.out.println(" Description: A dimly lit wine cellar and storage room smelling of damp oak and dust.");
                System.out.println(" Rows of vintage wine racks stretch into shadows.");
                break;
            case "Security Room":
                System.out.println(" Description: Bank of surveillance monitors, digital hard drives, keycard reader panels,");
                System.out.println(" and emergency alarm overrides for the entire estate.");
                break;
        }
    }

    private void showRoomObservations(String roomName) {
        System.out.println("\n--- DETECTIVE OBSERVATIONS: " + roomName + " ---");
        switch (roomName) {
            case "Entrance":
                System.out.println("-> The front door deadbolt was locked from the inside.");
                System.out.println("-> A discarded leather wallet lies near the coat rack.");
                player.addNote("Entrance Observation: Front door was locked from inside; dropped wallet near coat rack.");
                break;
            case "Living Room":
                System.out.println("-> Glass shards from a smashed whiskey decanter cover the carpet.");
                System.out.println("-> Dusty footprints of size 10 shoes lead toward the fireplace.");
                player.addNote("Living Room Observation: Broken whiskey decanter and size 10 footprints found near fireplace.");
                break;
            case "Kitchen":
                System.out.println("-> A ceramic coffee mug sits half-filled with Earl Grey tea.");
                System.out.println("-> The kitchen trash bin has leftover food concealing a shiny key.");
                player.addNote("Kitchen Observation: Tea mug on counter; brass key hidden in trash bin.");
                break;
            case "Office":
                System.out.println("-> Bloodstains near desk; smashed gold watch frozen at 10:45 PM.");
                System.out.println("-> Bloody hunting knife lying on the floor.");
                System.out.println("-> Victim's smartphone lodged under a chair.");
                System.out.println("-> Safe keypad smudged with oily fingerprints.");
                player.addNote("Office CRIME SCENE: Smashed watch (10:45 PM), bloody knife, phone, and safe prints.");
                break;
            case "Bedroom":
                System.out.println("-> Mattress was shifted slightly, revealing a handwritten letter underneath.");
                player.addNote("Bedroom Observation: Concealed blackmail letter under mattress.");
                break;
            case "Garden":
                System.out.println("-> Muddy boot prints lead from the patio through flowerbeds toward Garage.");
                player.addNote("Garden Observation: Muddy boot prints leading toward Garage.");
                break;
            case "Garage":
                System.out.println("-> An electronic security keycard dropped behind the heavy tool chest.");
                player.addNote("Garage Observation: Security keycard dropped behind workbench.");
                break;
            case "Basement":
                System.out.println("-> Behind vintage wine bottles sits a small unlabeled poison vial.");
                player.addNote("Basement Observation: Hidden amber poison bottle found in wine rack.");
                break;
            case "Security Room":
                System.out.println("-> Surveillance hard drive recording cut out between 10:42 PM and 10:50 PM.");
                player.addNote("Security Room Observation: CCTV feed manually overridden from 10:42 PM to 10:50 PM.");
                break;
        }
        player.addScore(2);
    }

    private void searchRoomForEvidence(String roomName) {
        System.out.println("\n[Searching " + roomName + "...]");
        loadingAnimation("Scanning room for clues");

        List<Evidence> roomItems = getEvidenceInRoom(roomName);
        if (roomItems.isEmpty()) {
            System.out.println("  No evidence items remaining to discover in " + roomName + ".");
            return;
        }

        System.out.println("\n[!] SEARCH COMPLETE! Items discovered in " + roomName + ":");
        for (Evidence e : roomItems) {
            System.out.printf("  - [#%02d] %s (%s)\n", e.getId(), e.getName(), (e.isCollected() ? "Already Collected" : "Available to Collect"));
        }
        player.addScore(3);
    }

    private List<Evidence> getEvidenceInRoom(String roomName) {
        List<Evidence> list = new ArrayList<>();
        for (Evidence e : evidenceList) {
            if (e.getLocation().equalsIgnoreCase(roomName)) {
                list.add(e);
            }
        }
        return list;
    }

    private void collectRoomEvidenceMenu(String roomName) {
        List<Evidence> roomItems = getEvidenceInRoom(roomName);
        List<Evidence> uncollected = new ArrayList<>();
        for (Evidence e : roomItems) {
            if (!e.isCollected()) {
                uncollected.add(e);
            }
        }

        if (uncollected.isEmpty()) {
            System.out.println("\n  All evidence items in " + roomName + " have already been collected!");
            return;
        }

        System.out.println("\n--- Select Evidence to Securing into Inventory ---");
        for (int i = 0; i < uncollected.size(); i++) {
            Evidence e = uncollected.get(i);
            System.out.printf("  %d. Collect %s (Importance: %d/10)\n", (i + 1), e.getName(), e.getImportance());
        }
        System.out.println("  0. Back");
        System.out.print("Choose item (0-" + uncollected.size() + "): ");

        int choice = getUserInput(0, uncollected.size());
        if (choice > 0) {
            Evidence target = uncollected.get(choice - 1);
            if (target.collect()) {
                player.addEvidence(target);
                player.addScore(5);
                player.addNote("Secured Evidence: " + target.getName() + " from " + roomName + ".");
            }
        }
    }

    // ---------- Suspect Interrogation ----------

    private void interrogateSuspects() {
        boolean inSuspectMenu = true;

        while (inSuspectMenu && gameRunning) {
            clearScreen();
            System.out.println("==================================================================");
            System.out.println("                   SUSPECT INTERROGATION ROOM                     ");
            System.out.println("==================================================================");
            for (int i = 0; i < suspectList.size(); i++) {
                Suspect s = suspectList.get(i);
                System.out.printf(" %d. %-15s (%-22s) %s\n",
                        (i + 1), s.getName(), s.getOccupation(), (s.isQuestioned() ? "[Questioned]" : "[Pending]"));
            }
            System.out.println(" 5. Return to Main Menu");
            System.out.println("==================================================================");
            System.out.print("Select suspect to interrogate (1-5): ");

            int choice = getUserInput(1, 5);
            if (choice == 5 || !gameRunning) {
                inSuspectMenu = false;
                break;
            }

            Suspect suspect = suspectList.get(choice - 1);
            suspect.interrogate(sc, player);
            player.recordQuestionedSuspect(suspect.getId());
        }
    }

    // ---------- Forensic Evidence Lab ----------

    private void evidenceLab() {
        boolean inLab = true;

        while (inLab && gameRunning) {
            clearScreen();
            List<Evidence> collected = player.getInventory();

            System.out.println("==================================================================");
            System.out.println("                   FORENSIC EVIDENCE LAB                          ");
            System.out.println("==================================================================");
            if (collected.isEmpty()) {
                System.out.println("  [!] No evidence items in inventory to analyze.");
                System.out.println("      Explore rooms in Mason Mansion to collect evidence first.");
                System.out.println("==================================================================");
                pause();
                return;
            }

            System.out.println(" Items in Inventory ready for Forensic Analysis:");
            for (int i = 0; i < collected.size(); i++) {
                Evidence e = collected.get(i);
                System.out.printf(" %2d. %-18s | Room: %-13s | Analyzed: %s\n",
                        (i + 1), e.getName(), e.getLocation(), (e.isAnalyzed() ? "[Analyzed]" : "[Pending]"));
            }
            System.out.println(" " + (collected.size() + 1) + ". Return to Main Menu");
            System.out.println("==================================================================");
            System.out.print("Select item to analyze (1-" + (collected.size() + 1) + "): ");

            int choice = getUserInput(1, collected.size() + 1);
            if (choice == collected.size() + 1 || !gameRunning) {
                inLab = false;
                break;
            }

            Evidence selected = collected.get(choice - 1);
            if (selected.isAnalyzed()) {
                selected.display();
            } else {
                loadingAnimation("Running Forensic Lab Tests on " + selected.getName());
                String clue = selected.analyze();
                if (clue != null) {
                    player.addNote(clue);
                    player.addScore(8);
                }
            }
            pause();
        }
    }

    // ---------- Notebook & Inventory ----------

    private void openNotebook() {
        clearScreen();
        player.showNotebook(sc);
        pause();
    }

    private void openInventory() {
        clearScreen();
        player.showInventory(sc);
        pause();
    }

    private void viewProgress() {
        clearScreen();
        player.showStatus();
        pause();
    }

    // ---------- Save / Load Engine (SQL + File) ----------

    private void saveGame() {
        clearScreen();
        System.out.println("==================================================================");
        System.out.println("                        SAVE GAME STATE                           ");
        System.out.println("==================================================================");
        SaveData.saveGame(player, evidenceList, suspectList, dbManager);
        pause();
    }

    private void loadGame() {
        clearScreen();
        System.out.println("==================================================================");
        System.out.println("                        LOAD GAME STATE                           ");
        System.out.println("==================================================================");
        Player loadedPlayer = SaveData.loadGame(evidenceList, suspectList, dbManager);
        if (loadedPlayer != null) {
            this.player = loadedPlayer;
        }
        pause();
    }

    // ---------- Database Status Menu ----------

    private void showDatabaseStatus() {
        clearScreen();
        System.out.println("==================================================================");
        System.out.println("                      DATABASE STATUS                             ");
        System.out.println("==================================================================");

        if (dbManager != null && dbManager.isConnected()) {
            System.out.println(" Connection : ACTIVE (SQLite)");
            System.out.println(" Database   : data/crime_detective.db");
            System.out.println(" Mode       : SQLite + File (Dual Backend)");
            dbManager.showTableStatus();
        } else {
            System.out.println(" Connection : INACTIVE");
            System.out.println(" Mode       : File-Only (data/save.txt)");
            System.out.println();
            System.out.println(" TO ENABLE SQLite:");
            System.out.println(" 1. Download sqlite-jdbc JAR from github.com/xerial/sqlite-jdbc/releases");
            System.out.println(" 2. Place sqlite-jdbc-*.jar in the project folder");
            System.out.println(" 3. Compile: javac -cp \".;sqlite-jdbc-*.jar\" *.java");
            System.out.println(" 4. Run:     java -cp \".;sqlite-jdbc-*.jar\" Main");
        }
        System.out.println("==================================================================");
        pause();
    }

    // ---------- Solve Case (Final Accusation) ----------

    private void solveCase() {
        clearScreen();
        System.out.println("==================================================================");
        System.out.println("                  SOLVE CASE: FINAL ACCUSATION                    ");
        System.out.println("==================================================================");
        System.out.println(" WARNING: Accusing a suspect will finalize your investigation!");
        System.out.println(" Make sure you have gathered sufficient evidence and lab findings.");
        System.out.println(" Current Progress: " + player.calculateProgressPercentage() + "%");
        System.out.println("------------------------------------------------------------------");
        System.out.println(" Choose the suspect you believe is the MURDERER of Richard Mason:");
        System.out.println(" 1. Emily Mason (Victim's Wife)");
        System.out.println(" 2. John Carter (CFO & Business Partner)");
        System.out.println(" 3. David Brown (Executive Assistant)");
        System.out.println(" 4. Alex Smith (Head of Security)");
        System.out.println(" 5. Cancel Accusation and Continue Investigating");
        System.out.println("==================================================================");
        System.out.print("Enter choice (1-5): ");

        int choice = getUserInput(1, 5);
        if (choice == 5 || !gameRunning) {
            System.out.println("\n[!] Accusation cancelled. Returning to investigation.");
            pause();
            return;
        }

        Suspect accused = suspectList.get(choice - 1);

        clearScreen();
        loadingAnimation("Analyzing Case Evidence against " + accused.getName());

        System.out.println("\n==================================================================");
        System.out.println("                     FINAL VERDICT & REPORT                       ");
        System.out.println("==================================================================");
        System.out.println(" Detective  : " + player.getName());
        System.out.println(" Accused    : " + accused.getName() + " (" + accused.getOccupation() + ")");
        System.out.println("------------------------------------------------------------------");

        if (accused.isGuilty()) { // John Carter
            player.setCaseSolved(true);
            player.addScore(30); // Bonus for correct killer

            System.out.println(" [V] CONGRATULATIONS DETECTIVE! CASE SOLVED!");
            System.out.println("------------------------------------------------------------------");
            System.out.println(" CASE RESOLUTION EXPLANATION:");
            System.out.println(" - John Carter stabbed Richard Mason at 10:45 PM after Richard discovered");
            System.out.println("   John's $5 Million corporate embezzlement scheme.");
            System.out.println(" - John bribed Security Guard Alex Smith and swiped keycard #4092 at 10:41 PM");
            System.out.println("   to shut down CCTV cameras during the murder.");
            System.out.println(" - Forensic evidence proved John's partial fingerprints on the knife hilt,");
            System.out.println("   his size 10 boot prints in the garden, and deleted blackmail texts!");
            System.out.println("------------------------------------------------------------------");
            System.out.println(" FINAL DETECTIVE EVALUATION:");
            System.out.println("  Final Score     : " + player.getScore() + " / 100 Points");
            System.out.println("  Detective Rank  : " + player.getRank());
            System.out.println("  Star Rating     : " + player.getStars());
            System.out.println("  Completion      : " + player.calculateProgressPercentage() + "%");
            System.out.println("==================================================================");

            // Record Leaderboard (Dual: SQL + File)
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String fileRecord = String.format("Detective: %-15s | Score: %3d | Rank: %-18s | Stars: %s | Date: %s",
                    player.getName(), player.getScore(), player.getRank(), player.getStars(), dateStr);
            SaveData.addLeaderboardRecord(fileRecord, dbManager,
                    player.getName(), player.getScore(), player.getRank(), player.getStars());

            // Show Leaderboard
            SaveData.showLeaderboard(dbManager);

            gameRunning = false;

        } else {
            System.out.println(" [X] WRONG ACCUSATION! CASE FAILED!");
            System.out.println("------------------------------------------------------------------");
            System.out.println(" CONSEQUENCE:");
            System.out.println(" You accused " + accused.getName() + ", but they had an ironclad alibi.");
            System.out.println(" Meanwhile, the true murderer (John Carter) destroyed the remaining evidence,");
            System.out.println(" boarded a private jet, and fled the country!");
            System.out.println("------------------------------------------------------------------");
            System.out.println(" FINAL SCORE: " + player.getScore() + " / 100 Points (" + player.getRank() + ")");
            System.out.println(" GAME OVER!");
            System.out.println("==================================================================");

            gameRunning = false;
        }

        pause();
    }

    private void exitGame() {
        clearScreen();
        System.out.println("==================================================================");
        System.out.println(" Thank you for playing CRIME DETECTIVE!");
        System.out.println(" Good luck on your next investigation, Detective " + player.getName() + ".");
        System.out.println("==================================================================");
        gameRunning = false;
    }

    // ---------- UI & Input Utilities ----------

    private String readLine() {
        if (sc.hasNextLine()) {
            return sc.nextLine();
        }
        gameRunning = false;
        return "";
    }

    private int getUserInput(int min, int max) {
        while (gameRunning) {
            try {
                if (!sc.hasNextLine()) {
                    gameRunning = false;
                    return min;
                }
                String input = sc.nextLine().trim();
                if (input.isEmpty()) continue;
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.print("[!] Out of range (" + min + "-" + max + "). Enter choice: ");
            } catch (Exception e) {
                System.out.print("[!] Invalid input. Please enter a valid number: ");
            }
        }
        return min;
    }

    private void pause() {
        if (!gameRunning) return;
        System.out.print("\nPress Enter to continue...");
        if (sc.hasNextLine()) {
            sc.nextLine();
        } else {
            gameRunning = false;
        }
    }

    private void showAsciiBanner() {
        clearScreen();
        System.out.println("==================================================================");
        System.out.println("   ______ _____  _____ __  ___ ______   _____  ______ _____ _____ ");
        System.out.println("  / ____// ___ \\/  _//  |/  // ____/  / _  / / ____//_  _// ___/ ");
        System.out.println(" / /    / /_/ //  / / /|_/ // __/    / / / // __/    / / / /__   ");
        System.out.println("/ /___ / _, _// _/ / /  / // /___   / /_/ // /___   / / / /___   ");
        System.out.println("\\____//_/ |_|/___//_/  /_//_____/  /____//_____/   /_/  \\____/   ");
        System.out.println("==================================================================");
        System.out.println("            AN INTERACTIVE MURDER MYSTERY INVESTIGATION GAME       ");
        System.out.println("==================================================================");
    }

    private void loadingScreen() {
        System.out.print("\nInitializing Detective Engine ");
        for (int i = 0; i < 6; i++) {
            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                // Ignore
            }
            System.out.print("■ ");
        }
        System.out.println("\n[V] Engine Ready.\n");
    }

    private void loadingAnimation(String message) {
        System.out.print("\n" + message + " ");
        for (int i = 0; i < 4; i++) {
            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                // Ignore
            }
            System.out.print(".");
        }
        System.out.println(" Done!");
    }

    private void clearScreen() {
        for (int i = 0; i < 30; i++) {
            System.out.println();
        }
    }
}