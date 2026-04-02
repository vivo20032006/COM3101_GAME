/**
 * CONTROLLER – mediates between the Game model and the GameUI view.
 *
 * Responsibilities:
 *  - Registering listeners on the View's buttons
 *  - Calling state-changing methods on the Model (rollDice, movePlayer,
 *    buyLand, payRent, nextTurn, etc.)
 *  - Instructing the View to update its display after every change
 *
 * IMPORTANT: This is the ONLY class that both reads the Model AND
 * drives the View. The Model knows nothing about UI. The View knows
 * nothing about game rules.
 */
public class GameController {

    private final Game   model;
    private final GameUI view;

    public GameController(Game model, GameUI view) {
        this.model = model;
        this.view  = view;

        // Wire the View's buttons to this Controller's handlers
        view.setRollListener(e -> handleRoll());
        view.setBuyListener(e  -> handleBuy());
        view.setPassListener(e -> handlePass());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  User Action Handlers
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Handles the Roll Dice action.
     * 1. Rolls the dice.
     * 2. Moves the current player.
     * 3. Resolves the landed slot's effect (GO, Free Rest, buy, rent).
     */
    private void handleRoll() {
        Player current = model.getCurrentPlayer();
        int    dice    = model.rollDice();

        view.setDiceText(current.getName() + " rolled: " + dice);
        view.log("\n[" + current.getName() + "] rolled " + dice);
        view.setRollEnabled(false);   // disabled until this turn is fully resolved

        // ── Step 1: Move player ──────────────────────────────────────────────
        boolean passedGo = model.movePlayer(current, dice);
        if (passedGo) {
            view.log("  Passed GO!  Received $" + Game.GO_BONUS + ".");
        }

        Slot slot = model.getBoard().getSlot(current.getPosition());
        view.log("  Landed on Slot " + current.getPosition()
                + ":  " + slot.getSlotName());
        view.refresh();

        // ── Step 2: Resolve slot effect ──────────────────────────────────────
        if (!slot.isPurchasable()) {
            // ── Non-purchasable: GO or Free Rest ────────────────────────────
            if (current.getPosition() == 0) {
                view.log("  Standing on GO.  No additional effect.");
            } else {
                view.log("  Free Rest.  No effect.");
            }
            endTurn();

        } else if (slot.getOwner() == null) {
            // ── Unowned purchasable land: offer to buy ───────────────────────
            if (current.getBalance() >= slot.getLandPrice()) {
                view.log("  Unowned slot.  Price: $" + slot.getLandPrice()
                        + "  |  Your balance: $" + current.getBalance());
                view.log("  Would you like to buy this property?");
                view.showBuyOptions(true);
                // Turn is NOT ended here; it ends when the player clicks Buy or Pass.

            } else {
                view.log("  Cannot afford (Price: $" + slot.getLandPrice()
                        + ", Balance: $" + current.getBalance() + ").  Skipping.");
                endTurn();
            }

        } else if (slot.getOwner().equals(current)) {
            // ── Player's own property: no action ────────────────────────────
            view.log("  You own this property.  No action required.");
            endTurn();

        } else {
            // ── Another player's property: pay rent ──────────────────────────
            int    rent      = (int) (slot.getLandPrice() * Game.RENT_RATE);
            String ownerName = slot.getOwner().getName();  // capture before payRent
            view.log("  Owned by " + ownerName + ".  Rent due: $" + rent + ".");

            int result = model.payRent(current, slot);
            if (result == -1) {
                view.log("  *** " + current.getName()
                        + " cannot pay rent and is BANKRUPT! ***");
                view.log("  All of " + current.getName()
                        + "'s properties have been released.");
            } else {
                view.log("  $" + result + " transferred to " + ownerName + ".");
            }
            view.refresh();
            endTurn();
        }
    }

    /**
     * Handles the Buy action (player decided to purchase the landed slot).
     */
    private void handleBuy() {
        Player current = model.getCurrentPlayer();
        Slot   slot    = model.getBoard().getSlot(current.getPosition());

        model.buyLand(current, slot);
        view.log("  " + current.getName() + " PURCHASED "
                + slot.getSlotName() + " for $" + slot.getLandPrice() + "!");
        view.showBuyOptions(false);
        view.refresh();
        endTurn();
    }

    /**
     * Handles the Pass action (player declined to purchase the landed slot).
     */
    private void handlePass() {
        view.log("  " + model.getCurrentPlayer().getName()
                + " chose not to buy.");
        view.showBuyOptions(false);
        endTurn();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Turn Management
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Concludes the current turn.
     * Checks the win condition first: if only one player remains, ends the
     * game; otherwise advances to the next active player and re-enables Roll.
     */
    private void endTurn() {
        if (model.isGameOver()) {
            Player winner = model.getWinner();
            view.showGameOver(winner);
            if (winner != null) {
                view.log("\n*** GAME OVER!  " + winner.getName() + " wins! ***");
                view.log("Final balance: $" + winner.getBalance());
            } else {
                view.log("\n*** GAME OVER!  No winner. ***");
            }
            view.refresh();
            return;
        }

        model.nextTurn();
        Player next = model.getCurrentPlayer();
        view.log("\n>>> " + next.getName() + "'s turn.  Press  Roll Dice.");
        view.setRollEnabled(true);
        view.refresh();
    }
}