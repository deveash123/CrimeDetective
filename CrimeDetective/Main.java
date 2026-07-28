/**
 * Application entry point for Crime Detective.
 * Launches the game engine and provides global exception safety.
 */
public class Main {

    public static void main(String[] args) {
        try {
            Game game = new Game();
            game.start();
        } catch (Exception e) {
            System.err.println("\n[!] Unexpected Error in Crime Detective: " + e.getMessage());
            e.printStackTrace();
        }
    }
}