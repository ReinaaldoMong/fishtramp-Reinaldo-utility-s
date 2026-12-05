package cl.rei.fishtrap.client;

import cl.rei.fishtrap.FishTrapMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public final class FishTrapScreen extends AbstractContainerScreen<FishTrapMenu> {
    public FishTrapScreen(FishTrapMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = menu.tier.inventoryY + 82;
        inventoryLabelY = menu.tier.inventoryY - 12;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF233D43);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFD4DDDA);
        for (Slot slot : menu.slots) {
            int sx = x + slot.x, sy = y + slot.y;
            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF536661);
            graphics.fill(sx, sy, sx + 17, sy + 17, 0xFFF5F7F4);
            graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF8A9C95);
        }
        int barWidth = menu.tier.outputX - 66;
        int barY = y + menu.tier.seedY + 3;
        graphics.fill(x + 55, barY, x + 55 + barWidth, barY + 5, 0xFF71837D);
        int width = Math.clamp(menu.progress() * barWidth / menu.tier.interval, 0, barWidth);
        graphics.fill(x + 55, barY, x + 55 + width, barY + 5, 0xFF298F9E);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(font, Component.translatable("screen.fishtrap.bait"), 17, menu.tier.seedY - 12, 0x344E48, false);
        graphics.drawString(font, Component.translatable("screen.fishtrap.loot"), menu.tier.outputX, 15, 0x344E48, false);
        graphics.drawString(font, Component.translatable("screen.fishtrap.status." + menu.status()), 8, menu.tier.inventoryY - 25, 0x344E48, false);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
