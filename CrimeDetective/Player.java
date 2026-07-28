import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Represents the detective player in Crime Detective.
 * Manages player name, score, inventory of collected evidence, detective notebook notes,
 * visited mansion rooms, questioned suspects, and progress metrics.
 */
public class Player {

    private String name;
    private int score;
    private List<Evidence> inventory;
    private List<String> notes;
    private List<String> visitedRooms;
    private List<Integer> questionedSuspectIds;
    private long startTime;
    private boolean caseSolved;

    public Player(String name) {
        this.name = (name == null || name.trim().isEmpty()) ? "Detective Holmes" : name.trim();
        this.score = 0;
        this.inventory = new ArrayList<>();
        this.notes = new ArrayList<>();
        this.visitedRooms = new ArrayList<>();
        this.questionedSuspectIds = new ArrayList<>();
        this.startTime = System.currentTimeMillis();
        this.caseSolved = false;

        // Default initial notebook entry
        addNote("Case #001 Opened: Richard Mason found murdered in Mason Mansion Office at 10:45 PM.");
    }

    // ---------- Getters and Setters ----------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = Math.min(100, Math.max(0, score));
    }

    public List<Evidence> getInventory() {
        return inventory;
    }

    public List<String> getNotes() {
        return notes;
    }

    public List<String> getVisitedRooms() {
        return visitedRooms;
    }

    public List<Integer> getQuestionedSuspectIds() {
        return questionedSuspectIds;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public boolean isCaseSolved() {
        return caseSolved;
    }

    public void setCaseSolved(boolean caseSolved) {
        this.caseSolved = caseSolved;
    }

    // ---------- Score & Rank System ----------

    public void addScore(int points) {
        if (points > 0) {
            this.score = Math.min(100, this.score + points);
            System.out.println("  [+] Detective Score Increased! (+" + points + " pts) -> Total: " + score + "/100");
        }
    }

    public String getRank() {
        if (score <= 30) {
            return "Rookie Detective";
        } else if (score <= 60) {
            return "Junior Detective";
        } else if (score <= 80) {
            return "Senior Detective";
        } else if (score <= 95) {
            return "Master Detective";
        } else {
            return "Legendary Detective";
        }
    }

    public String getStars() {
        if (score <= 30) {
            return "★☆☆☆☆";
        } else if (score <= 60) {
            return "★★☆☆☆";
        } else if (score <= 80) {
            return "★★★☆☆";
        } else if (score <= 95) {
            return "★★★★☆";
        } else {
            return "★★★★★";
        }
    }

    // ---------- Inventory Management ----------

    public void addEvidence(Evidence item) {
        if (item != null && !hasEvidence(item.getName())) {
            inventory.add(item);
            item.setCollected(true);
        }
    }

    public boolean hasEvidence(String itemName) {
        for (Evidence item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return true;
            }
        }
        return false;
    }

    public void showInventory(Scanner sc) {
        System.out.println("\n==================================================================");
        System.out.println("                    DETECTIVE EVIDENCE BAG                        ");
        System.out.println("==================================================================");
        if (inventory.isEmpty()) {
            System.out.println("  [!] Your evidence bag is currently empty.");
            System.out.println("      Explore rooms in Mason Mansion to search for evidence.");
            System.out.println("==================================================================");
            return;
        }

        for (int i = 0; i < inventory.size(); i++) {
            Evidence e = inventory.get(i);
            System.out.printf("  %2d. %-18s | Found in: %-13s | Lab Analyzed: %s\n",
                    (i + 1), e.getName(), e.getLocation(), (e.isAnalyzed() ? "YES" : "NO"));
        }
        System.out.println("------------------------------------------------------------------");
        System.out.println("  Options: Enter item # (1-" + inventory.size() + ") to inspect, or 0 to back.");
        System.out.print("  Select option: ");

        try {
            int input = Integer.parseInt(sc.nextLine().trim());
            if (input >= 1 && input <= inventory.size()) {
                inventory.get(input - 1).display();
            }
        } catch (Exception e) {
            // Return on invalid input
        }
        System.out.println("==================================================================");
    }

    // ---------- Notebook Management ----------

    public void addNote(String note) {
        if (note != null && !note.trim().isEmpty() && !notes.contains(note.trim())) {
            notes.add(note.trim());
            System.out.println("  [N] Notebook Updated: \"" + truncate(note.trim(), 50) + "\"");
        }
    }

    public void showNotebook(Scanner sc) {
        System.out.println("\n==================================================================");
        System.out.println("                       DETECTIVE NOTEBOOK                         ");
        System.out.println("==================================================================");
        System.out.println("  Detective : " + name);
        System.out.println("  Rank      : " + getRank() + " (" + getStars() + ")");
        System.out.println("------------------------------------------------------------------");
        if (notes.isEmpty()) {
            System.out.println("  Notebook is empty.");
        } else {
            for (int i = 0; i < notes.size(); i++) {
                System.out.printf("  [%02d] %s\n", (i + 1), notes.get(i));
            }
        }
        System.out.println("------------------------------------------------------------------");
        System.out.println("  1. Add custom note");
        System.out.println("  2. Back to menu");
        System.out.print("  Enter choice: ");

        try {
            int choice = Integer.parseInt(sc.nextLine().trim());
            if (choice == 1) {
                System.out.print("  Enter your note: ");
                String customNote = sc.nextLine();
                if (customNote != null && !customNote.trim().isEmpty()) {
                    addNote("Detective Observation: " + customNote.trim());
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        System.out.println("==================================================================");
    }

    // ---------- Room Tracking ----------

    public void visitRoom(String roomName) {
        if (roomName != null && !visitedRooms.contains(roomName)) {
            visitedRooms.add(roomName);
            addScore(3); // Reward exploration
        }
    }

    public boolean visited(String roomName) {
        return visitedRooms.contains(roomName);
    }

    public void recordQuestionedSuspect(int suspectId) {
        if (!questionedSuspectIds.contains(suspectId)) {
            questionedSuspectIds.add(suspectId);
        }
    }

    // ---------- Progress Calculation ----------

    public int calculateProgressPercentage() {
        double roomProgress = (visitedRooms.size() / 9.0) * 25.0;
        double evidenceProgress = (inventory.size() / 15.0) * 25.0;

        int analyzedCount = 0;
        for (Evidence e : inventory) {
            if (e.isAnalyzed()) {
                analyzedCount++;
            }
        }
        double analysisProgress = (analyzedCount / 15.0) * 25.0;
        double suspectProgress = (questionedSuspectIds.size() / 4.0) * 25.0;

        int total = (int) Math.round(roomProgress + evidenceProgress + analysisProgress + suspectProgress);
        return Math.min(100, Math.max(0, total));
    }

    public void showStatus() {
        int progress = calculateProgressPercentage();
        long elapsedSec = (System.currentTimeMillis() - startTime) / 1000;
        long minutes = elapsedSec / 60;
        long seconds = elapsedSec % 60;

        int analyzedCount = 0;
        for (Evidence e : inventory) {
            if (e.isAnalyzed()) {
                analyzedCount++;
            }
        }

        System.out.println("\n==================================================================");
        System.out.println("                    INVESTIGATION DASHBOARD                       ");
        System.out.println("==================================================================");
        System.out.println("  Detective Name : " + name);
        System.out.println("  Current Rank   : " + getRank() + " (" + getStars() + ")");
        System.out.println("  Detective Score: " + score + " / 100 Points");
        System.out.println("  Time Elapsed   : " + String.format("%02dm %02ds", minutes, seconds));
        System.out.println("------------------------------------------------------------------");
        System.out.println("  PROGRESS BREAKDOWN:");
        System.out.println("  - Mansion Rooms Explored : " + visitedRooms.size() + " / 9 rooms");
        System.out.println("  - Evidence Items Collected: " + inventory.size() + " / 15 items");
        System.out.println("  - Lab Findings Analyzed  : " + analyzedCount + " / 15 reports");
        System.out.println("  - Suspects Interrogated  : " + questionedSuspectIds.size() + " / 4 suspects");
        System.out.println("------------------------------------------------------------------");
        System.out.println("  TOTAL CASE COMPLETION: " + buildProgressBar(progress) + " " + progress + "%");
        System.out.println("==================================================================\n");
    }

    private String buildProgressBar(int percent) {
        StringBuilder sb = new StringBuilder("[");
        int filled = percent / 10;
        for (int i = 0; i < 10; i++) {
            if (i < filled) {
                sb.append("█");
            } else {
                sb.append("░");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private String truncate(String str, int maxLen) {
        if (str.length() <= maxLen) return str;
        return str.substring(0, maxLen - 3) + "...";
    }
}