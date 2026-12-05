package cl.rei.fishtrap;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public final class FishTrapBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final TrapTier tier;
    private final NonNullList<ItemStack> items;
    // Retain a rolled catch when it does not fit; neither reroll nor spend bait while blocked.
    private final List<ItemStack> pending = new ArrayList<>();
    private int progress;
    private int status;
    public final ContainerData data = new ContainerData() {
        @Override public int get(int index) { return index == 0 ? progress : status; }
        @Override public void set(int index, int value) { if (index == 0) progress = value; else status = value; }
        @Override public int getCount() { return 2; }
    };

    public FishTrapBlockEntity(BlockPos pos, BlockState state) {
        super(FishTrapMod.TRAP_ENTITY.get(), pos, state);
        tier = state.is(FishTrapMod.DIAMOND_TRAP.get()) ? TrapTier.DIAMOND : TrapTier.BASIC;
        items = NonNullList.withSize(tier.containerSlots(), ItemStack.EMPTY);
    }

    public static boolean isUnderwater(Level level, BlockPos pos, BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED)
                && level.getFluidState(pos.above()).is(FluidTags.WATER);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FishTrapBlockEntity trap) {
        if (!(level instanceof ServerLevel server) || level.getGameTime() % 20 != 0) return;
        if (!isUnderwater(level, pos, state)) { trap.status = 1; return; }
        if (!trap.items.getFirst().is(Items.WHEAT_SEEDS)) { trap.status = 2; return; }
        trap.status = 0;
        if (trap.progress < trap.tier.interval) {
            trap.progress = Math.min(trap.tier.interval, trap.progress + 20);
            trap.setChanged();
        }
        if (trap.progress < trap.tier.interval) return;
        if (trap.pending.isEmpty()) {
            int roll = level.random.nextInt(100);
            ResourceKey<LootTable> key = roll < 85 ? BuiltInLootTables.FISHING_FISH
                    : roll < 95 ? BuiltInLootTables.FISHING_JUNK : BuiltInLootTables.FISHING_TREASURE;
            LootParams params = new LootParams.Builder(server)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD))
                    .create(LootContextParamSets.FISHING);
            for (ItemStack stack : server.getServer().reloadableRegistries().getLootTable(key).getRandomItems(params))
                if (!stack.isEmpty()) trap.pending.add(stack.copy());
            trap.setChanged();
            if (trap.pending.isEmpty()) { trap.progress = 0; return; }
        }
        if (!trap.storePending()) { trap.status = 3; return; }
        trap.items.getFirst().shrink(1);
        trap.pending.clear();
        trap.progress = 0;
        trap.setChanged();
    }

    private boolean storePending() {
        NonNullList<ItemStack> staged = NonNullList.withSize(items.size(), ItemStack.EMPTY);
        for (int i = 1; i < items.size(); i++) staged.set(i, items.get(i).copy());
        for (ItemStack catchStack : pending) {
            ItemStack remaining = catchStack.copy();
            // Merge matching components first, then use empty slots.
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 1; i < items.size() && !remaining.isEmpty(); i++) {
                    ItemStack slot = staged.get(i);
                    if (pass == 0 && !slot.isEmpty() && ItemStack.isSameItemSameComponents(slot, remaining)) {
                        int amount = Math.min(remaining.getCount(), Math.max(0, Math.min(64, slot.getMaxStackSize()) - slot.getCount()));
                        slot.grow(amount);
                        remaining.shrink(amount);
                    } else if (pass == 1 && slot.isEmpty()) {
                        int amount = Math.min(remaining.getCount(), Math.min(64, remaining.getMaxStackSize()));
                        staged.set(i, remaining.copyWithCount(amount));
                        remaining.shrink(amount);
                    }
                }
            }
            if (!remaining.isEmpty()) return false;
        }
        for (int i = 1; i < items.size(); i++) items.set(i, staged.get(i));
        return true;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Progress", progress);
        ListTag rolled = new ListTag();
        for (ItemStack stack : pending) rolled.add(stack.save(registries));
        tag.put("PendingCatch", rolled);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        progress = Math.clamp(tag.getInt("Progress"), 0, tier.interval);
        pending.clear();
        ListTag rolled = tag.getList("PendingCatch", Tag.TAG_COMPOUND);
        for (int i = 0; i < rolled.size(); i++) {
            ItemStack stack = ItemStack.parseOptional(registries, rolled.getCompound(i));
            if (!stack.isEmpty()) pending.add(stack);
        }
    }

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int index) { return items.get(index); }
    @Override public ItemStack removeItem(int index, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, index, amount);
        if (!removed.isEmpty()) setChanged();
        return removed;
    }
    @Override public ItemStack removeItemNoUpdate(int index) { return ContainerHelper.takeItem(items, index); }
    @Override public void setItem(int index, ItemStack stack) {
        items.set(index, stack);
        stack.limitSize(Math.min(64, stack.getMaxStackSize()));
        setChanged();
    }
    @Override public boolean canPlaceItem(int index, ItemStack stack) { return index == 0 && stack.is(Items.WHEAT_SEEDS); }
    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5) <= 64;
    }
    @Override public void clearContent() { items.clear(); pending.clear(); progress = 0; setChanged(); }
    @Override public Component getDisplayName() {
        return Component.translatable(tier == TrapTier.DIAMOND
                ? "block.fishtrap.diamond_fish_trap" : "block.fishtrap.fish_trap");
    }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new FishTrapMenu(id, inventory, this, data, tier);
    }
}
