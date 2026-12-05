package cl.rei.fishtrap;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class FishTrapMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    public final TrapTier tier;

    public FishTrapMenu(int id, Inventory inventory) {
        this(id, inventory, TrapTier.BASIC);
    }

    public FishTrapMenu(int id, Inventory inventory, TrapTier tier) {
        this(id, inventory, new SimpleContainer(tier.containerSlots()), new SimpleContainerData(2), tier);
    }

    public FishTrapMenu(int id, Inventory inventory, Container container, ContainerData data, TrapTier tier) {
        super(tier == TrapTier.DIAMOND ? FishTrapMod.DIAMOND_TRAP_MENU.get() : FishTrapMod.TRAP_MENU.get(), id);
        checkContainerSize(container, tier.containerSlots());
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        this.tier = tier;
        container.startOpen(inventory.player);
        addSlot(new Slot(container, 0, 27, tier.seedY) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.WHEAT_SEEDS); }
        });
        for (int row = 0; row < tier.rows; row++) {
            for (int col = 0; col < tier.columns; col++) {
                addSlot(new Slot(container, 1 + row * tier.columns + col, tier.outputX + col * 18, 26 + row * 18) {
                    @Override public boolean mayPlace(ItemStack stack) { return false; }
                });
            }
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, tier.inventoryY + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, tier.inventoryY + 58));
        addDataSlots(data);
    }

    public int progress() { return data.get(0); }
    public int status() { return data.get(1); }
    @Override public boolean stillValid(Player player) { return container.stillValid(player); }
    @Override public void removed(Player player) { super.removed(player); container.stopOpen(player); }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < tier.containerSlots()) {
            if (!moveItemStackTo(stack, tier.containerSlots(), tier.menuSlots(), true)) return ItemStack.EMPTY;
        } else if (stack.is(Items.WHEAT_SEEDS)) {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (index < tier.hotbarStart()) {
            if (!moveItemStackTo(stack, tier.hotbarStart(), tier.menuSlots(), false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, tier.containerSlots(), tier.hotbarStart(), false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
