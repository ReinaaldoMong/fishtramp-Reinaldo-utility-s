package cl.rei.fishtrap.client;

import cl.rei.fishtrap.FishTrapMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = FishTrapMod.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FishTrapClient {
    @SubscribeEvent public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(FishTrapMod.TRAP_MENU.get(), FishTrapScreen::new);
        event.register(FishTrapMod.DIAMOND_TRAP_MENU.get(), FishTrapScreen::new);
    }
}
