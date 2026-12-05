package cl.rei.fishtrap;

/** Shared server/client layout and timing, independent of Minecraft classes. */
public enum TrapTier {
    BASIC(3, 2, 1800, 98, 35, 98),
    DIAMOND(4, 4, 900, 130, 53, 80);

    public final int columns;
    public final int rows;
    public final int interval;
    public final int inventoryY;
    public final int seedY;
    public final int outputX;

    TrapTier(int columns, int rows, int interval, int inventoryY, int seedY, int outputX) {
        this.columns = columns;
        this.rows = rows;
        this.interval = interval;
        this.inventoryY = inventoryY;
        this.seedY = seedY;
        this.outputX = outputX;
    }

    public int outputSlots() { return columns * rows; }
    public int containerSlots() { return 1 + outputSlots(); }
    public int hotbarStart() { return containerSlots() + 27; }
    public int menuSlots() { return containerSlots() + 36; }
}
