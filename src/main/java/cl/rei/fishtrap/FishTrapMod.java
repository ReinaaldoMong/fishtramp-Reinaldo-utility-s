package cl.rei.fishtrap;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(FishTrapMod.ID)
public final class FishTrapMod {
    public static final String ID = "fishtrap";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final DeferredBlock<FishTrapBlock> TRAP = BLOCKS.register("fish_trap",
            () -> new FishTrapBlock(BlockBehaviour.Properties.of()
                    .strength(2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> TRAP_ITEM = ITEMS.register("fish_trap",
            () -> new BlockItem(TRAP.get(), new Item.Properties()));
    public static final DeferredBlock<FishTrapBlock> DIAMOND_TRAP = BLOCKS.register("diamond_fish_trap",
            () -> new FishTrapBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> DIAMOND_TRAP_ITEM = ITEMS.register("diamond_fish_trap",
            () -> new BlockItem(DIAMOND_TRAP.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishTrapBlockEntity>> TRAP_ENTITY =
            ENTITIES.register("fish_trap", () -> BlockEntityType.Builder.of(
                    FishTrapBlockEntity::new, TRAP.get(), DIAMOND_TRAP.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<FishTrapMenu>> TRAP_MENU =
            MENUS.register("fish_trap", () -> new MenuType<>(FishTrapMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FishTrapMenu>> DIAMOND_TRAP_MENU =
            MENUS.register("diamond_fish_trap", () -> new MenuType<>(
                    (id, inventory) -> new FishTrapMenu(id, inventory, TrapTier.DIAMOND), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> REINALDO_TAB =
            CREATIVE_TABS.register("reinaldo_utilitys", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fishtrap.reinaldo_utilitys"))
                    .icon(() -> new ItemStack(DIAMOND_TRAP_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(TRAP_ITEM.get());
                        output.accept(DIAMOND_TRAP_ITEM.get());
                    })
                    .build());

    public FishTrapMod(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        CREATIVE_TABS.register(bus);
    }
}
