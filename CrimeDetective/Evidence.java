import java.util.ArrayList;
import java.util.List;

/**
 * Represents an evidence item in the Crime Detective murder mystery investigation game.
 * Each evidence object belongs to a specific room in Mason Mansion, possesses an importance rating,
 * and yields specific forensic findings when analyzed in the Evidence Lab.
 */
public class Evidence {

    private int id;
    private String name;
    private String description;
    private String location;
    private int importance; // 1 to 10 scale
    private boolean collected;
    private boolean analyzed;
    private String analysisResult;
    private String notebookClue;

    public Evidence(int id, String name, String description, String location, int importance,
                    String analysisResult, String notebookClue) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.location = location;
        this.importance = importance;
        this.analysisResult = analysisResult;
        this.notebookClue = notebookClue;
        this.collected = false;
        this.analyzed = false;
    }

    // ---------- Getters and Setters ----------

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public int getImportance() {
        return importance;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    public boolean isAnalyzed() {
        return analyzed;
    }

    public void setAnalyzed(boolean analyzed) {
        this.analyzed = analyzed;
    }

    public String getAnalysisResult() {
        return analysisResult;
    }

    public String getNotebookClue() {
        return notebookClue;
    }

    // ---------- Action Methods ----------

    /**
     * Collects the evidence if not already collected.
     * @return true if successfully collected, false if already in inventory.
     */
    public boolean collect() {
        if (!collected) {
            collected = true;
            System.out.println("\n+----------------------------------------------------+");
            System.out.println("| [!] EVIDENCE SECURED & ADDED TO INVENTORY           |");
            System.out.println("+----------------------------------------------------+");
            System.out.println("  Item Name   : " + name);
            System.out.println("  Location    : " + location);
            System.out.println("  Importance  : " + getImportanceStars() + " (" + importance + "/10)");
            System.out.println("  Description : " + description);
            System.out.println("+----------------------------------------------------+");
            return true;
        } else {
            System.out.println("\n[!] You have already collected this item (" + name + ").");
            return false;
        }
    }

    /**
     * Performs forensic lab analysis on the collected item.
     * @return The notebook clue string unlocked by analysis.
     */
    public String analyze() {
        if (!collected) {
            System.out.println("\n[X] Error: Cannot analyze item. It has not been collected yet!");
            return null;
        }

        analyzed = true;
        System.out.println("\n==================================================================");
        System.out.println("                   FORENSIC LAB ANALYSIS REPORT                   ");
        System.out.println("==================================================================");
        System.out.println("  Evidence ID   : #" + id);
        System.out.println("  Item Name     : " + name);
        System.out.println("  Found In      : " + location);
        System.out.println("  Importance    : " + getImportanceStars() + " (" + importance + "/10)");
        System.out.println("------------------------------------------------------------------");
        System.out.println("  DETAILED FINDINGS:");
        printWrappedText("  " + analysisResult, 66);
        System.out.println("------------------------------------------------------------------");
        System.out.println("  UNLOCKED CLUE ADDED TO NOTEBOOK:");
        printWrappedText("  -> " + notebookClue, 66);
        System.out.println("==================================================================\n");

        return notebookClue;
    }

    /**
     * Displays a clean ASCII inspection card for the evidence item.
     */
    public void display() {
        System.out.println("\n+----------------------------------------------------+");
        System.out.println("| EVIDENCE CARD #" + String.format("%-35s", id + " - " + name) + " |");
        System.out.println("+----------------------------------------------------+");
        System.out.println("  Location    : " + location);
        System.out.println("  Importance  : " + getImportanceStars() + " (" + importance + "/10)");
        System.out.println("  Status      : " + (collected ? "[Collected]" : "[Uncollected]") + " " + (analyzed ? "[Analyzed]" : "[Pending Lab]"));
        System.out.println("  Description : ");
        printWrappedText("    " + description, 50);
        if (analyzed) {
            System.out.println("  Lab Result  : ");
            printWrappedText("    " + analysisResult, 50);
        }
        System.out.println("+----------------------------------------------------+");
    }

    private String getImportanceStars() {
        StringBuilder stars = new StringBuilder();
        int starCount = (int) Math.round(importance / 2.0);
        for (int i = 0; i < 5; i++) {
            if (i < starCount) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }

    private void printWrappedText(String text, int maxLineLength) {
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();
        for (String word : words) {
            if (currentLine.length() + word.length() + 1 > maxLineLength) {
                System.out.println(currentLine.toString());
                currentLine = new StringBuilder("    ").append(word);
            } else {
                if (currentLine.length() > 0) {
                    currentLine.append(" ");
                }
                currentLine.append(word);
            }
        }
        if (currentLine.length() > 0) {
            System.out.println(currentLine.toString());
        }
    }

    @Override
    public String toString() {
        return String.format("[#%02d] %-16s | Room: %-13s | Analyzed: %-5s", id, name, location, (analyzed ? "YES" : "NO"));
    }

    // ---------- Default Factory Dataset Generator ----------

    public static List<Evidence> createDefaultEvidenceList() {
        List<Evidence> list = new ArrayList<>();

        list.add(new Evidence(1, "Knife",
                "A sharp hunting knife found stained with dark blood near the victim's desk.",
                "Office", 10,
                "Victim's blood confirmed on the blade edge. Partial fingerprint matches John Carter on the hilt.",
                "The knife bears John Carter's partial fingerprint and Richard's blood."));

        list.add(new Evidence(2, "Blood Sample",
                "A dark pool of dried blood on the hardwood floor near the victim's chair.",
                "Office", 9,
                "DNA analysis confirms blood belongs exclusively to Richard Mason. Blood loss was lethal.",
                "Blood near the desk confirms Richard Mason died of severe hemorrhaging in his Office."));

        list.add(new Evidence(3, "Broken Glass",
                "Smashed glass shards from a crystal whiskey decanter scattered on the floor.",
                "Living Room", 6,
                "Traces of a high-potency sedative (Zolpidem) found mixed with 20-year Scotch whiskey.",
                "The whiskey decanter in the Living Room was spiked with a heavy sedative."));

        list.add(new Evidence(4, "Footprints",
                "Deep muddy boot impressions pressed into the damp flowerbed outside the garden patio.",
                "Garden", 7,
                "Prints made by Size 10 heavy military-style work boots. Tread matches garden access path.",
                "Muddy size 10 boot prints in the Garden lead from the patio directly toward the Garage."));

        list.add(new Evidence(5, "Fingerprints",
                "Smudged greasy prints recovered from the numeric keypad of the victim's wall safe.",
                "Office", 8,
                "Dactyloscopy confirms dual prints: Richard Mason and John Carter. Safe accessed at 10:40 PM.",
                "John Carter's fingerprints are on the victim's safe keypad, accessed 5 minutes before death."));

        list.add(new Evidence(6, "Letter",
                "A crumpled handwritten letter discovered hidden underneath the mattress.",
                "Bedroom", 8,
                "Handwriting matches John Carter. Letter reads: 'Transfer the $2 Million by midnight or the fraud audit goes public.'",
                "Blackmail letter from John Carter demanding $2M transfer under threat of public ruin."));

        list.add(new Evidence(7, "Wallet",
                "A genuine leather wallet lying near the entrance hall coat rack.",
                "Entrance", 5,
                "Contains Richard Mason's driver license, $500 cash, but his corporate black credit card is missing.",
                "Richard's wallet at Entrance contains cash, but his corporate credit card was taken."));

        list.add(new Evidence(8, "Phone",
                "Victim's smartphone with a severely cracked screen found lodged under a chair.",
                "Office", 9,
                "Forensics recovered deleted message sent at 10:35 PM from 'J.C.': 'I'm coming up now. You won't ruin me.'",
                "Deleted text from John Carter at 10:35 PM proves he entered the office right before the murder."));

        list.add(new Evidence(9, "Security Card",
                "An electronic access keycard dropped behind a heavy metal workbench.",
                "Garage", 8,
                "Card ID #4092 assigned to John Carter. System log shows swipe at Security Room door at 10:41 PM.",
                "John Carter's keycard #4092 was used to enter the Security Room at 10:41 PM."));

        list.add(new Evidence(10, "CCTV Footage",
                "A digital recording drive extracted from the main surveillance server rack.",
                "Security Room", 9,
                "Video feed cuts out abruptly at 10:42 PM due to manual keycard override. Resumes at 10:50 PM.",
                "CCTV feed was manually shut down between 10:42 PM and 10:50 PM covering the time of murder."));

        list.add(new Evidence(11, "Poison Bottle",
                "An unlabeled amber glass vial containing chemical residue hidden behind wine bottles.",
                "Basement", 7,
                "Lab tests identify liquid Cyanide and Concentrated Zolpidem. Matches sedative in decanter.",
                "Poison vial in Basement contains the same Zolpidem found in Richard's whiskey."));

        list.add(new Evidence(12, "Key",
                "A small brass master key submerged in the kitchen trash bin under leftover food.",
                "Kitchen", 6,
                "Key opens Richard's private desk drawer where altered financial audit reports were kept.",
                "Brass key in Kitchen unlocks desk drawer holding secret offshore audit files."));

        list.add(new Evidence(13, "Shoe Print",
                "A faint dusty footprint on the dark velvet rug near the fireplace.",
                "Living Room", 6,
                "Size 10 formal leather shoe with distinctive right heel wear matching John Carter's footwear.",
                "Dusty shoe print in Living Room matches John Carter's size 10 formal leather shoes."));

        list.add(new Evidence(14, "Watch",
                "An expensive gold Patek Philippe wristwatch on the victim's wrist with shattered glass.",
                "Office", 9,
                "Watch mechanism jammed by direct force shock. Hands frozen precisely at 10:45 PM.",
                "The victim's smashed watch proves the violent assault occurred exactly at 10:45 PM."));

        list.add(new Evidence(15, "Coffee Cup",
                "A half-empty ceramic mug sitting on the kitchen counter next to the stove.",
                "Kitchen", 5,
                "Contains Earl Grey tea residue mixed with dissolved sleeping powder. Prepared by Assistant David.",
                "Tea in Kitchen contains sleeping powder. David admitted preparing tea to put Richard to sleep."));

        return list;
    }
}