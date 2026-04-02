import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * VIEW – builds and updates the Swing interface.
 *
 * Responsibilities (DISPLAY ONLY):
 *  - Constructing and laying out all Swing components
 *  - Exposing listener registration methods so GameController can
 *    attach its event handlers (setRollListener, setBuyListener, setPassListener)
 *  - Providing public update methods driven exclusively by GameController
 *    (setRollEnabled, showBuyOptions, setDiceText, log, showGameOver, refresh)
 *  - Painting the board via the inner BoardPanel class
 *
 * This class NEVER calls any state-changing method on Game.
 * It reads the Game model only for display (read-only access).
 */
public class GameUI extends JFrame {

    // ── Board grid constants ───────────────────────────────────────────────────
    private static final int GRID_COLS = 8;
    private static final int GRID_ROWS = 6;

    /**
     * Maps each slot index (0–23) to its {row, col} in the 8×6 display grid.
     *
     * Bottom row (row 5, right → left) : slots  0 – 7
     * Left col  (col 0, bottom → top)  : slots  8 – 11
     * Top row   (row 0, left → right)  : slots 12 – 19
     * Right col (col 7, top → bottom)  : slots 20 – 23
     */
    private static final int[][] SLOT_POSITIONS = {
        {5, 7}, {5, 6}, {5, 5}, {5, 4}, {5, 3}, {5, 2}, {5, 1}, {5, 0},  //  0– 7
        {4, 0}, {3, 0}, {2, 0}, {1, 0},                                    //  8–11
        {0, 0}, {0, 1}, {0, 2}, {0, 3}, {0, 4}, {0, 5}, {0, 6}, {0, 7},  // 12–19
        {1, 7}, {2, 7}, {3, 7}, {4, 7}                                     // 20–23
    };

    /** Diameter in pixels of each player token drawn on the board. */
    private static final int TOKEN_D = 13;

    // ── Model reference (read-only for display) ───────────────────────────────
    private final Game game;

    // ── UI components ─────────────────────────────────────────────────────────
    private BoardPanel boardPanel;

    private JPanel[]   playerPanels;
    private JLabel[]   nameLabels;
    private JLabel[]   balanceLabels;
    private JLabel[]   positionLabels;
    private JLabel[]   statusLabels;

    private JLabel    turnLabel;
    private JButton   rollButton;
    private JButton   buyButton;
    private JButton   passButton;
    private JLabel    diceLabel;
    private JTextArea logArea;

    // ── Constructor ───────────────────────────────────────────────────────────
    public GameUI(Game game) {
        this.game = game;
        buildUI();
        refresh();

        // Initial welcome log (Controller is not yet attached, so log directly)
        log("=== Simplified Monopoly  ·  Hong Kong Edition ===");
        log("4 players  ·  Starting balance: $" + Game.STARTING_BALANCE);
        log("Dice: 1–10  |  Rent: 10% of land price");
        log("Passing GO awards $" + Game.GO_BONUS);
        log("──────────────────────────────────────────────");
        log(">>> " + game.getCurrentPlayer().getName()
                + "'s turn.  Press  Roll Dice.");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  UI Construction (private – called once in constructor)
    // ══════════════════════════════════════════════════════════════════════════

    private void buildUI() {
        setTitle("Simplified Monopoly – Hong Kong Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(6, 6));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        add(buildBoardPanel(), BorderLayout.CENTER);
        add(buildRightPanel(), BorderLayout.EAST);
        pack();
        setMinimumSize(new Dimension(980, 590));
        setLocationRelativeTo(null);
    }

    private JPanel buildBoardPanel() {
        boardPanel = new BoardPanel();
        boardPanel.setPreferredSize(new Dimension(672, 504));
        boardPanel.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 2));
        return boardPanel;
    }

    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.setPreferredSize(new Dimension(275, 504));
        right.add(buildTurnPanel(),       BorderLayout.NORTH);
        right.add(buildPlayerInfoPanel(), BorderLayout.CENTER);
        right.add(buildBottomPanel(),     BorderLayout.SOUTH);
        return right;
    }

    private JPanel buildTurnPanel() {
        turnLabel = new JLabel("Turn: Player 1", SwingConstants.CENTER);
        turnLabel.setFont(new Font("Arial", Font.BOLD, 14));
        turnLabel.setOpaque(true);
        turnLabel.setBackground(new Color(255, 255, 180));
        turnLabel.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Current Turn"));
        p.add(turnLabel, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildPlayerInfoPanel() {
        int n = game.getPlayers().size();  // always 4
        playerPanels   = new JPanel[n];
        nameLabels     = new JLabel[n];
        balanceLabels  = new JLabel[n];
        positionLabels = new JLabel[n];
        statusLabels   = new JLabel[n];

        JPanel container = new JPanel(new GridLayout(n, 1, 4, 4));
        container.setBorder(BorderFactory.createTitledBorder("Players"));

        for (int i = 0; i < n; i++) {
            Color pc = game.getPlayers().get(i).getColor();

            playerPanels[i] = new JPanel(new GridLayout(4, 1, 1, 1));
            playerPanels[i].setOpaque(true);
            playerPanels[i].setBackground(Color.WHITE);
            playerPanels[i].setBorder(BorderFactory.createLineBorder(pc, 3));

            nameLabels[i]     = centeredLabel(Font.BOLD,  11);
            balanceLabels[i]  = centeredLabel(Font.PLAIN, 10);
            positionLabels[i] = centeredLabel(Font.PLAIN, 10);
            statusLabels[i]   = centeredLabel(Font.BOLD,  10);

            playerPanels[i].add(nameLabels[i]);
            playerPanels[i].add(balanceLabels[i]);
            playerPanels[i].add(positionLabels[i]);
            playerPanels[i].add(statusLabels[i]);
            container.add(playerPanels[i]);
        }
        return container;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(4, 4));

        // ── Action buttons ───────────────────────────────────────────────────
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        actions.setBorder(BorderFactory.createTitledBorder("Actions"));

        rollButton = new JButton("Roll Dice");
        buyButton  = new JButton("Buy");
        passButton = new JButton("Pass");

        rollButton.setFont(new Font("Arial", Font.BOLD, 13));
        buyButton.setFont(new Font("Arial", Font.BOLD, 12));
        passButton.setFont(new Font("Arial", Font.BOLD, 12));

        // Buy / Pass are hidden until a purchase decision is needed
        buyButton.setVisible(false);
        passButton.setVisible(false);

        // NOTE: NO action listeners added here.
        // GameController registers listeners via setRollListener / setBuyListener / setPassListener.
        actions.add(rollButton);
        actions.add(buyButton);
        actions.add(passButton);

        // ── Dice result label ────────────────────────────────────────────────
        diceLabel = new JLabel(" ", SwingConstants.CENTER);
        diceLabel.setFont(new Font("Arial", Font.BOLD, 15));
        diceLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        // ── Game log ─────────────────────────────────────────────────────────
        logArea = new JTextArea(9, 24);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Game Log"));

        bottom.add(actions,   BorderLayout.NORTH);
        bottom.add(diceLabel, BorderLayout.CENTER);
        bottom.add(scroll,    BorderLayout.SOUTH);
        return bottom;
    }

    /** Helper: creates a centred JLabel with the given font style and size. */
    private JLabel centeredLabel(int style, int size) {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", style, size));
        return lbl;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Public Interface – called exclusively by GameController
    // ══════════════════════════════════════════════════════════════════════════

    /** Registers the Roll Dice button listener. */
    public void setRollListener(ActionListener l)  { rollButton.addActionListener(l);  }

    /** Registers the Buy button listener. */
    public void setBuyListener(ActionListener l)   { buyButton.addActionListener(l);   }

    /** Registers the Pass button listener. */
    public void setPassListener(ActionListener l)  { passButton.addActionListener(l);  }

    /** Enables or disables the Roll Dice button. */
    public void setRollEnabled(boolean enabled)    { rollButton.setEnabled(enabled);   }

    /** Shows or hides the Buy / Pass option buttons. */
    public void showBuyOptions(boolean show) {
        buyButton.setVisible(show);
        passButton.setVisible(show);
    }

    /** Updates the dice-result label text. */
    public void setDiceText(String text) { diceLabel.setText(text); }

    /** Appends a message to the game log and auto-scrolls to the bottom. */
    public void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    /**
     * Displays the game-over state: updates the turn label, disables Roll,
     * and shows a dialog. Called by GameController when the game ends.
     */
    public void showGameOver(Player winner) {
        setRollEnabled(false);
        if (winner != null) {
            turnLabel.setText("★  " + winner.getName() + " WINS!  ★");
            turnLabel.setBackground(winner.getColor().brighter());
            diceLabel.setText(winner.getName() + " wins the game!");
            JOptionPane.showMessageDialog(this,
                    winner.getName() + " wins!\nFinal balance: $" + winner.getBalance(),
                    "Game Over – Hong Kong Monopoly",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            turnLabel.setText("GAME OVER");
            turnLabel.setBackground(Color.LIGHT_GRAY);
        }
    }

    /**
     * Redraws all dynamic UI elements to reflect the current model state.
     * Called by GameController after every state-changing operation.
     */
    public void refresh() {
        List<Player> players    = game.getPlayers();
        int          currentIdx = game.getCurrentPlayerIndex();
        Board        board      = game.getBoard();

        for (int i = 0; i < players.size(); i++) {
            Player  p         = players.get(i);
            Slot    slot      = board.getSlot(p.getPosition());
            boolean isCurrent = (i == currentIdx) && !p.isBankrupt();

            nameLabels[i].setText(p.getName() + (isCurrent ? "  ◄" : ""));
            balanceLabels[i].setText("Balance: $" + p.getBalance());
            positionLabels[i].setText("Slot " + p.getPosition() + ": " + slot.getSlotName());

            if (p.isBankrupt()) {
                statusLabels[i].setText("BANKRUPT");
                statusLabels[i].setForeground(Color.RED);
                playerPanels[i].setBackground(new Color(215, 215, 215));
                nameLabels[i].setForeground(Color.GRAY);
                balanceLabels[i].setForeground(Color.GRAY);
                positionLabels[i].setForeground(Color.GRAY);
            } else {
                statusLabels[i].setText("Active");
                statusLabels[i].setForeground(new Color(0, 140, 0));
                playerPanels[i].setBackground(
                        isCurrent ? new Color(255, 255, 200) : Color.WHITE);
                nameLabels[i].setForeground(Color.BLACK);
                balanceLabels[i].setForeground(Color.BLACK);
                positionLabels[i].setForeground(Color.BLACK);
            }
        }

        // Only update turn label during active play (not after game over)
        if (!game.isGameOver()) {
            Player current = game.getCurrentPlayer();
            turnLabel.setText("Turn: " + current.getName());
            turnLabel.setBackground(current.getColor().brighter());
        }

        boardPanel.repaint();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Inner Class – Custom Board Painting
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Paints the Monopoly board using Java2D Graphics.
     * Reads game state directly (read-only) for display.
     * Scales dynamically whenever the window is resized.
     */
    class BoardPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int cw = getWidth()  / GRID_COLS;
            int ch = getHeight() / GRID_ROWS;

            paintBackground(g2);
            paintCenter(g2, cw, ch);
            paintAllSlots(g2, cw, ch);
        }

        // ── Board background ──────────────────────────────────────────────────
        private void paintBackground(Graphics2D g2) {
            g2.setColor(new Color(193, 224, 193));   // classic Monopoly green
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        // ── Centre area: game title ───────────────────────────────────────────
        private void paintCenter(Graphics2D g2, int cw, int ch) {
            int x = cw;
            int y = ch;
            int w = (GRID_COLS - 2) * cw;
            int h = (GRID_ROWS - 2) * ch;

            g2.setColor(new Color(157, 203, 157));
            g2.fillRect(x, y, w, h);

            // Main title
            g2.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, 28));
            g2.setColor(new Color(25, 80, 25));
            FontMetrics fm = g2.getFontMetrics();
            String title = "MONOPOLY";
            g2.drawString(title,
                    x + (w - fm.stringWidth(title)) / 2,
                    y + h / 2 - 18);

            // "Hong Kong Edition" subtitle in red (evokes the HK flag)
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            fm = g2.getFontMetrics();
            String sub = "Hong Kong Edition";
            g2.setColor(new Color(180, 20, 20));
            g2.drawString(sub,
                    x + (w - fm.stringWidth(sub)) / 2,
                    y + h / 2 + 4);

            // Hint text
            g2.setFont(new Font("Arial", Font.PLAIN, 9));
            fm = g2.getFontMetrics();
            String hint = "Rent = 10% of land price   |   Pass GO = +$" + Game.GO_BONUS;
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(hint,
                    x + (w - fm.stringWidth(hint)) / 2,
                    y + h - 10);
        }

        // ── Draw all slot cells and player tokens ─────────────────────────────
        private void paintAllSlots(Graphics2D g2, int cw, int ch) {
            List<Slot>   slots   = game.getBoard().getAllSlots();
            List<Player> players = game.getPlayers();

            for (int idx = 0; idx < slots.size() && idx < SLOT_POSITIONS.length; idx++) {
                int row = SLOT_POSITIONS[idx][0];
                int col = SLOT_POSITIONS[idx][1];
                int x   = col * cw;
                int y   = row * ch;
                paintCell(g2, x, y, cw, ch, slots.get(idx), idx);
                paintTokens(g2, x, y, cw, ch, players, idx);
            }
        }

        // ── Paint one slot cell ───────────────────────────────────────────────
        private void paintCell(Graphics2D g2, int x, int y, int cw, int ch,
                               Slot slot, int idx) {
            // Determine background colour
            Color bg;
            if (idx == 0) {
                bg = new Color(255, 218, 48);            // GO – golden yellow
            } else if (!slot.isPurchasable()) {
                bg = new Color(200, 200, 200);            // Free Rest – grey
            } else if (slot.getOwner() != null) {
                Color oc = slot.getOwner().getColor();   // Owned – lighter owner shade
                bg = new Color(
                        Math.min(255, oc.getRed()   + 85),
                        Math.min(255, oc.getGreen() + 85),
                        Math.min(255, oc.getBlue()  + 85));
            } else {
                bg = Color.WHITE;                        // Unowned – white
            }

            g2.setColor(bg);
            g2.fillRect(x + 1, y + 1, cw - 2, ch - 2);

            g2.setColor(new Color(90, 90, 90));
            g2.drawRect(x + 1, y + 1, cw - 2, ch - 2);

            // Owner colour stripe at the top of the cell
            if (slot.getOwner() != null) {
                g2.setColor(slot.getOwner().getColor());
                g2.fillRect(x + 2, y + 2, cw - 4, 6);
            }

            // Yellow highlight overlay when the current player is here
            Player cp = game.getCurrentPlayer();
            if (!cp.isBankrupt() && cp.getPosition() == idx) {
                g2.setColor(new Color(255, 255, 0, 85));
                g2.fillRect(x + 2, y + 2, cw - 4, ch - 4);
            }

            // Slot index (top-left corner)
            g2.setFont(new Font("Arial", Font.BOLD, 8));
            g2.setColor(new Color(80, 80, 80));
            g2.drawString(String.valueOf(idx), x + 3, y + 11);

            // Slot name (word-wrapped)
            g2.setFont(new Font("Arial", Font.PLAIN, 8));
            g2.setColor(Color.BLACK);
            drawWrapped(g2, slot.getSlotName(), x + 3, y + 22, cw - 6, ch - 34);

            // Land price (bottom-right corner, green)
            if (slot.isPurchasable()) {
                g2.setFont(new Font("Arial", Font.BOLD, 8));
                g2.setColor(new Color(0, 110, 0));
                String pt = "$" + slot.getLandPrice();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(pt, x + cw - fm.stringWidth(pt) - 3, y + ch - 4);
            }
        }

        // ── Paint player tokens on a slot ─────────────────────────────────────
        private void paintTokens(Graphics2D g2, int x, int y, int cw, int ch,
                                  List<Player> players, int slotIdx) {
            int spacing = TOKEN_D + 2;
            int count   = 0;

            for (Player p : players) {
                if (!p.isBankrupt() && p.getPosition() == slotIdx) {
                    int col = count % 2;
                    int row = count / 2;
                    int tx  = x + cw - spacing * 2 + col * spacing;
                    int ty  = y + ch - spacing * 2 + row * spacing;

                    g2.setColor(p.getColor());
                    g2.fillOval(tx, ty, TOKEN_D, TOKEN_D);

                    g2.setColor(new Color(0, 0, 0, 160));
                    g2.drawOval(tx, ty, TOKEN_D, TOKEN_D);

                    g2.setFont(new Font("Arial", Font.BOLD, 8));
                    g2.setColor(Color.WHITE);
                    FontMetrics fm  = g2.getFontMetrics();
                    String      lbl = String.valueOf(p.getId());
                    g2.drawString(lbl,
                            tx + (TOKEN_D - fm.stringWidth(lbl)) / 2,
                            ty + (TOKEN_D + fm.getAscent() - fm.getDescent()) / 2);
                    count++;
                }
            }
        }

        // ── Word-wrap helper for slot names ───────────────────────────────────
        private void drawWrapped(Graphics2D g2, String text,
                                  int x, int y, int maxW, int maxH) {
            FontMetrics   fm    = g2.getFontMetrics();
            int           lineH = fm.getHeight();
            String[]      words = text.split("\\s+");
            StringBuilder line  = new StringBuilder();
            int curY = y;

            for (String word : words) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(test) <= maxW) {
                    line = new StringBuilder(test);
                } else {
                    if (curY + lineH > y + maxH) return;
                    g2.drawString(line.toString(), x, curY);
                    line = new StringBuilder(word);
                    curY += lineH;
                }
            }
            if (line.length() > 0 && curY <= y + maxH) {
                g2.drawString(line.toString(), x, curY);
            }
        }
    }
}