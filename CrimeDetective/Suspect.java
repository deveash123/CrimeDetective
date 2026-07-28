import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Represents a suspect in the Crime Detective murder mystery investigation game.
 * Contains suspect metadata, motive, alibi, secrets, guilt status, and an interactive questioning system.
 */
public class Suspect {

    private int id;
    private String name;
    private int age;
    private String occupation;
    private String relationship;
    private String motive;
    private String alibi;
    private String secret;
    private boolean guilty;
    private boolean questioned;
    private List<String> contradictions;

    public Suspect(int id, String name, int age, String occupation, String relationship,
                   String motive, String alibi, String secret, boolean guilty) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.occupation = occupation;
        this.relationship = relationship;
        this.motive = motive;
        this.alibi = alibi;
        this.secret = secret;
        this.guilty = guilty;
        this.questioned = false;
        this.contradictions = new ArrayList<>();
    }

    // ---------- Getters and Setters ----------

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getRelationship() {
        return relationship;
    }

    public String getMotive() {
        return motive;
    }

    public String getAlibi() {
        return alibi;
    }

    public String getSecret() {
        return secret;
    }

    public boolean isGuilty() {
        return guilty;
    }

    public boolean isQuestioned() {
        return questioned;
    }

    public void setQuestioned(boolean questioned) {
        this.questioned = questioned;
    }

    public List<String> getContradictions() {
        return contradictions;
    }

    // ---------- Interactive Interrogation System ----------

    /**
     * Conducts an interactive interrogation with the suspect.
     * Allows the player to ask multiple questions, unlocking clues and scoring points.
     */
    public void interrogate(Scanner sc, Player player) {
        this.questioned = true;

        System.out.println("\n==================================================================");
        System.out.println("                   INTERROGATION ROOM - " + name.toUpperCase());
        System.out.println("==================================================================");
        showProfile();

        boolean questioningActive = true;
        while (questioningActive) {
            System.out.println("\n--- Choose Question to Ask " + name + " ---");
            System.out.println("1. Where were you at 10:45 PM during the time of death?");
            System.out.println("2. What was your relationship with Richard Mason?");
            System.out.println("3. What is your response to the motive against you?");
            System.out.println("4. Do you know anything about the evidence found at the crime scene?");
            System.out.println("5. Confront with secret/contradictions");
            System.out.println("6. Conclude interrogation");
            System.out.print("Enter choice (1-6): ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("[!] Invalid choice! Please enter a number between 1 and 6.");
                continue;
            }

            System.out.println("\n------------------------------------------------------------------");
            switch (choice) {
                case 1:
                    askAlibi(player);
                    break;
                case 2:
                    askRelationship(player);
                    break;
                case 3:
                    askMotive(player);
                    break;
                case 4:
                    askEvidenceKnowledge(player);
                    break;
                case 5:
                    confrontSecret(player);
                    break;
                case 6:
                    questioningActive = false;
                    System.out.println("Detective: 'That will be all for now, " + name + ".'");
                    System.out.println(name + ": 'I have told you the truth, Detective.'");
                    break;
                default:
                    System.out.println("[!] Invalid option. Select between 1 and 6.");
            }
            System.out.println("------------------------------------------------------------------");

            if (questioningActive) {
                System.out.print("\nPress Enter to ask another question...");
                sc.nextLine();
            }
        }
    }

    private void askAlibi(Player player) {
        System.out.println("Detective: 'Where were you at 10:45 PM?'");
        switch (id) {
            case 1: // Emily Mason
                System.out.println("Emily: 'I was in my Bedroom reading a novel. I heard a faint thud from the office, but thought Richard dropped a book.'");
                player.addNote("Emily claims she was in her Bedroom at 10:45 PM reading.");
                player.addScore(5);
                break;
            case 2: // John Carter
                System.out.println("John: 'I left the mansion at 10:00 PM sharp and drove straight home to my apartment!'");
                System.out.println("Detective Note: Keycard logs & phone messages contradict John's claim of leaving at 10:00 PM!");
                player.addNote("CONTRADICTION: John claims he left at 10:00 PM, but keycard #4092 was swiped at 10:41 PM!");
                player.addScore(10);
                break;
            case 3: // David Brown
                System.out.println("David: 'I was in the Kitchen washing tea dishes. I heard shouting from Richard's Office around 10:40 PM.'");
                player.addNote("David was in Kitchen at 10:45 PM and heard shouting in Office at 10:40 PM.");
                player.addScore(5);
                break;
            case 4: // Alex Smith
                System.out.println("Alex: 'I was on duty in the Security Room monitoring the CCTV screens.'");
                System.out.println("Detective Note: CCTV logs show feed cut out at 10:42 PM! Alex is lying or negligent.");
                player.addNote("CONTRADICTION: Alex claims he watched monitors, but feed cut out from 10:42 PM to 10:50 PM.");
                player.addScore(8);
                break;
        }
    }

    private void askRelationship(Player player) {
        System.out.println("Detective: 'Describe your relationship with Richard Mason.'");
        switch (id) {
            case 1: // Emily
                System.out.println("Emily: 'We were married 15 years. Things were tense lately due to his obsession with business audits.'");
                player.addNote("Emily mentions marriage was tense over recent business audits.");
                break;
            case 2: // John
                System.out.println("John: 'We were business partners for 10 years! Sure, we argued over investments, but we built this company!'");
                player.addNote("John admits frequent arguments over company investments.");
                break;
            case 3: // David
                System.out.println("David: 'I was his executive assistant for 3 years. He demanded perfection and promised me VP promotion.'");
                player.addNote("David felt overworked and lied to regarding VP promotion.");
                break;
            case 4: // Alex
                System.out.println("Alex: 'He was my employer. Strict guy, checked keycard logs every week.'");
                player.addNote("Alex says Richard monitored security keycard logs strictly.");
                break;
        }
        player.addScore(5);
    }

    private void askMotive(Player player) {
        System.out.println("Detective: 'Police records indicate you might have a motive. Care to explain?'");
        System.out.println("Motive On File: " + motive);
        if (guilty) {
            System.out.println(name + " stammers nervously, shifting weight and sweating: 'That... that's completely ridiculous! I didn't kill him!'");
            player.addNote(name + " showed extreme nervousness and physical panic when motive was questioned.");
            player.addScore(10);
        } else {
            System.out.println(name + " answers firmly: 'I have nothing to hide. You are looking at the wrong person, Detective.'");
            player.addNote(name + " maintained calm composure when asked about motive.");
            player.addScore(5);
        }
    }

    private void askEvidenceKnowledge(Player player) {
        System.out.println("Detective: 'What do you know about the crime scene evidence?'");
        if (id == 2) { // John Carter
            System.out.println("John: 'I don't know anything! Whatever knife or keycard you found has nothing to do with me!'");
            System.out.println("Detective Note: You haven't mentioned a knife or keycard yet! John slipped up!");
            player.addNote("CRITICAL SLIP-UP: John mentioned knife & keycard before Detective brought them up!");
            player.addScore(15);
        } else if (id == 3) { // David
            System.out.println("David: 'I saw John Carter walking nervously toward the Garage around 10:40 PM.'");
            player.addNote("WITNESS TESTIMONY: David saw John Carter sneaking toward Garage at 10:40 PM.");
            player.addScore(10);
        } else if (id == 4) { // Alex
            System.out.println("Alex: 'Someone used a master keycard to enter the Security Room at 10:41 PM.'");
            player.addNote("SECURITY ALERT: Master keycard logged in Security Room right before cameras went dark.");
            player.addScore(8);
        } else {
            System.out.println("Emily: 'Richard kept a hunting knife on his desk. He was paranoid about intruders lately.'");
            player.addNote("Emily confirmed Richard kept a hunting knife in his Office.");
            player.addScore(5);
        }
    }

    private void confrontSecret(Player player) {
        System.out.println("Detective: 'We know your secret: " + secret + "'");
        System.out.println(name + "'s Reaction:");
        if (guilty) {
            System.out.println("-> " + name + " turns pale, trembling in anger: 'Richard was going to ruin my life! He wouldn't listen to reason!'");
            player.addNote("CONFESSION MOMENT: John Carter panicked and admitted Richard was going to ruin him.");
            player.addScore(15);
        } else {
            System.out.println("-> " + name + " sighs heavily: 'Yes, that is true, but I am NOT a murderer. I swear it on my life.'");
            player.addNote(name + " admitted to secret (" + secret + ") but denied committing murder.");
            player.addScore(8);
        }
    }

    /**
     * Displays suspect profile card.
     */
    public void showProfile() {
        System.out.println("+----------------------------------------------------+");
        System.out.println("| SUSPECT PROFILE: " + String.format("%-33s", name) + " |");
        System.out.println("+----------------------------------------------------+");
        System.out.println("  ID          : #" + id);
        System.out.println("  Age         : " + age + " years old");
        System.out.println("  Occupation  : " + occupation);
        System.out.println("  Relationship: " + relationship);
        System.out.println("  Motive      : " + motive);
        System.out.println("  Alibi       : " + alibi);
        System.out.println("  Status      : " + (questioned ? "[Questioned]" : "[Pending Interrogation]"));
        System.out.println("+----------------------------------------------------+");
    }

    public void question() {
        this.questioned = true;
        System.out.println("\n[!] Quick Interrogation completed for " + name + ".");
    }

    @Override
    public String toString() {
        return String.format("[#%d] %-15s | %-18s | Questioned: %s", id, name, occupation, (questioned ? "YES" : "NO"));
    }

    // ---------- Default Suspect Dataset Generator ----------

    public static List<Suspect> createDefaultSuspectList() {
        List<Suspect> list = new ArrayList<>();

        list.add(new Suspect(1, "Emily Mason", 45, "Philanthropist / Heiress",
                "Victim's Wife",
                "Stands to inherit Richard's $20 Million estate and mansion.",
                "Claims she was in the Bedroom reading a book from 10:15 PM.",
                "Was secretly transferring joint accounts to offshore holdings.",
                false));

        list.add(new Suspect(2, "John Carter", 54, "Co-Founder & CFO",
                "Business Partner",
                "Richard discovered John embezzled $5M and threatened audit exposure tonight.",
                "Claims he left Mason Mansion at 10:00 PM and went straight home.",
                "Disabled security cameras at 10:42 PM and stabbed Richard at 10:45 PM.",
                true)); // THE MURDERER

        list.add(new Suspect(3, "David Brown", 29, "Executive Assistant",
                "Personal Assistant",
                "Angry over denied Vice President promotion and unpaid bonuses.",
                "Claims he was in the Kitchen washing tea cups between 10:30 PM and 11:00 PM.",
                "Doped Richard's tea with sleeping pills to steal desk key and copy files.",
                false));

        list.add(new Suspect(4, "Alex Smith", 32, "Head of Security",
                "Security Guard",
                "Heavy gambling debts owed to dangerous loan sharks.",
                "Claims he was guarding gate and monitoring Security Room screens.",
                "Took a $10,000 cash bribe from John Carter to ignore camera outage.",
                false));

        return list;
    }
}