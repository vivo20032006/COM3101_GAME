import javax.swing.*;
import java.io.IOException;
import java.util.List;

/**
 * Application entry point.
 *
 * Explicitly wires the three MVC layers together in sequence:
 *   1. Model     : DataLoader → Board → Game
 *   2. View      : GameUI(game)
 *   3. Controller: GameController(game, view)   ← bridges M and V
 *
 * The Controller is the last thing created and is not stored in a variable
 * because it registers itself on the View's buttons during construction.
 *
 * NetBeans setup:
 *   - Project type : Java Application
 *   - Main class   : Main
 *   - Place slots.txt in the project ROOT folder (next to src/ and nbproject/)
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // ── 1. Build the Model ─────────────────────────────────────────
                List<Slot> slots = DataLoader.loadSlots("slots.txt");
                Board      board = new Board(slots);
                Game       game  = new Game(board);

                // ── 2. Build the View ──────────────────────────────────────────
                GameUI view = new GameUI(game);

                // ── 3. Build the Controller (wires buttons to game logic) ───────
                new GameController(game, view);

                view.setVisible(true);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Failed to load 'slots.txt':\n\n" + e.getMessage()
                      + "\n\nPlace 'slots.txt' in the project root folder\n"
                      + "(the folder that contains src/ and nbproject/).",
                        "File Load Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
