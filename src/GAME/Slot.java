/**
 * MODEL – represents one board slot.
 * A slot is purchasable if landPrice > 0.
 */
public class Slot {

    private final int    slotNumber;
    private final String slotName;
    private final int    landPrice;   // 0 = non-purchasable
    private       Player owner;       // null = unowned

    public Slot(int slotNumber, String slotName, int landPrice) {
        this.slotNumber = slotNumber;
        this.slotName   = slotName;
        this.landPrice  = landPrice;
        this.owner      = null;
    }

    /** Returns true if this slot can be purchased. */
    public boolean isPurchasable() {
        return landPrice > 0;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int    getSlotNumber() { return slotNumber; }
    public String getSlotName()   { return slotName;   }
    public int    getLandPrice()  { return landPrice;  }
    public Player getOwner()      { return owner;      }

    // ── Setter ───────────────────────────────────────────────────────────────
    public void setOwner(Player owner) { this.owner = owner; }

    @Override
    public String toString() {
        return "Slot " + slotNumber + " [" + slotName + "]"
             + (landPrice > 0 ? " $" + landPrice : " (no price)");
    }
}