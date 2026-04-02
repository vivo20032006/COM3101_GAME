import java.awt.Color;

/**
 * MODEL – represents one player.
 *
 * Note: java.awt.Color is used here as a plain data value (RGB triplet),
 * not as a UI component. This is a standard Swing MVC compromise.
 */
public class Player {

    private final int    id;
    private final String name;
    private final Color  color;

    private int     balance;
    private int     position;
    private boolean bankrupt;

    public Player(int id, String name, int initialBalance, Color color) {
        this.id       = id;
        this.name     = name;
        this.color    = color;
        this.balance  = initialBalance;
        this.position = 0;       // All players start at slot 0 (GO)
        this.bankrupt = false;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int     getId()       { return id;       }
    public String  getName()     { return name;     }
    public Color   getColor()    { return color;    }
    public int     getBalance()  { return balance;  }
    public int     getPosition() { return position; }
    public boolean isBankrupt()  { return bankrupt; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setBalance(int balance)       { this.balance  = balance;  }
    public void setPosition(int position)     { this.position = position; }
    public void setBankrupt(boolean bankrupt) { this.bankrupt = bankrupt; }

    @Override
    public String toString() {
        return name + " [$" + balance + " @ Slot " + position
             + (bankrupt ? " BANKRUPT" : "") + "]";
    }
}