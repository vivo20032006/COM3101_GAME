import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * MODEL – core game engine.
 *
 * Contains ONLY data and business rules.
 * Has no knowledge of any Swing or UI class.
 * All constants used by the Controller and View are declared here.
 */
public class Game {

    // ── Game-wide constants (used by Controller and View) ─────────────────────
    public static final int    STARTING_BALANCE = 2000;
    public static final int    GO_BONUS         = 2000;
    public static final double RENT_RATE        = 0.10;

    // ── Fields ────────────────────────────────────────────────────────────────
    private final Board        board;
    private final List<Player> players;
    private final Random       random;
    private int currentPlayerIndex;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Game(Board board) {
        this.board                = board;
        this.random               = new Random();
        this.players              = new ArrayList<>();
        this.currentPlayerIndex   = 0;
        initPlayers();
    }

    /** Creates four players with fixed display colours. */
    private void initPlayers() {
        players.add(new Player(1, "Player 1", STARTING_BALANCE, new Color(210,  50,  50))); // Red
        players.add(new Player(2, "Player 2", STARTING_BALANCE, new Color( 50, 100, 210))); // Blue
        players.add(new Player(3, "Player 3", STARTING_BALANCE, new Color( 50, 170,  50))); // Green
        players.add(new Player(4, "Player 4", STARTING_BALANCE, new Color(220, 140,   0))); // Orange
    }

    // ── Dice ──────────────────────────────────────────────────────────────────

    /** Returns a random integer from 1 to 10 inclusive. */
    public int rollDice() {
        return random.nextInt(10) + 1;
    }

    // ── Movement ──────────────────────────────────────────────────────────────

    /**
     * Moves the player forward by the given number of steps.
     * Wraps around the board and credits the GO bonus automatically.
     *
     * @return true if the player passed or landed on GO.
     */
    public boolean movePlayer(Player player, int steps) {
        int     newPos    = player.getPosition() + steps;
        boolean passedGo  = false;

        if (newPos >= board.getTotalSlots()) {
            newPos  -= board.getTotalSlots();
            passedGo = true;
            player.setBalance(player.getBalance() + GO_BONUS);
        }

        player.setPosition(newPos);
        return passedGo;
    }

    // ── Land Purchase ─────────────────────────────────────────────────────────

    /**
     * Purchases the given slot for the player.
     * Succeeds only if the slot is purchasable, unowned, and the player
     * has sufficient balance.
     *
     * @return true if the purchase succeeded.
     */
    public boolean buyLand(Player player, Slot slot) {
        if (slot.isPurchasable()
                && slot.getOwner() == null
                && player.getBalance() >= slot.getLandPrice()) {
            player.setBalance(player.getBalance() - slot.getLandPrice());
            slot.setOwner(player);
            return true;
        }
        return false;
    }

    // ── Rent ──────────────────────────────────────────────────────────────────

    /**
     * Collects rent from the payer for landing on an owned slot.
     * Rent = floor(landPrice × RENT_RATE).
     * If the payer cannot afford rent, they are declared bankrupt.
     *
     * @return the rent amount collected, or -1 if the payer went bankrupt.
     */
    public int payRent(Player payer, Slot slot) {
        int rent = (int) (slot.getLandPrice() * RENT_RATE);
        if (payer.getBalance() < rent) {
            declareBankrupt(payer);
            return -1;
        }
        payer.setBalance(payer.getBalance() - rent);
        slot.getOwner().setBalance(slot.getOwner().getBalance() + rent);
        return rent;
    }

    // ── Bankruptcy ────────────────────────────────────────────────────────────

    /**
     * Marks the player bankrupt and releases all their owned slots
     * back to the unowned state.
     */
    public void declareBankrupt(Player player) {
        player.setBankrupt(true);
        for (Slot s : board.getAllSlots()) {
            if (player.equals(s.getOwner())) {
                s.setOwner(null);
            }
        }
    }

    // ── Turn Management ───────────────────────────────────────────────────────

    /**
     * Advances to the next non-bankrupt player in cyclic order.
     * A safety guard prevents an infinite loop if all players are bankrupt.
     */
    public void nextTurn() {
        int guard = 0;
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            guard++;
        } while (players.get(currentPlayerIndex).isBankrupt()
                 && guard <= players.size());
    }

    // ── Win Condition ─────────────────────────────────────────────────────────

    /** Returns true when one or fewer active players remain. */
    public boolean isGameOver() {
        int active = 0;
        for (Player p : players) {
            if (!p.isBankrupt()) active++;
        }
        return active <= 1;
    }

    /** Returns the last active player (winner), or null if none. */
    public Player getWinner() {
        for (Player p : players) {
            if (!p.isBankrupt()) return p;
        }
        return null;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public Player       getCurrentPlayer()      { return players.get(currentPlayerIndex); }
    public int          getCurrentPlayerIndex() { return currentPlayerIndex; }
    public List<Player> getPlayers()            { return players; }
    public Board        getBoard()              { return board;   }
}