import java.util.List;

/**
 * MODEL – holds all board slots and provides indexed access.
 */
public class Board {

    private final List<Slot> slots;

    public Board(List<Slot> slots) {
        this.slots = slots;
    }

    /** Returns the slot at the given position index. */
    public Slot getSlot(int index) {
        return slots.get(index);
    }

    /** Returns the total number of positions on the board. */
    public int getTotalSlots() {
        return slots.size();
    }

    /** Returns the full slot list (used during board painting and bankruptcy). */
    public List<Slot> getAllSlots() {
        return slots;
    }
}