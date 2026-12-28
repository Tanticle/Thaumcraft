package art.arcane.thaumcraft.client.screens;

import art.arcane.thaumcraft.api.ThaumcraftData;
import art.arcane.thaumcraft.data.aspects.AspectRegistry;
import art.arcane.thaumcraft.registries.ConfigDataRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.phys.Vec2;
import art.arcane.thaumcraft.Thaumcraft;
import art.arcane.thaumcraft.api.aspects.Aspect;
import art.arcane.thaumcraft.menus.ArcaneWorkbenchMenu;
import art.arcane.thaumcraft.util.BitPacker;

import java.util.List;
import java.util.Map;

public class ArcaneWorkbenchScreen extends AbstractContainerScreen<ArcaneWorkbenchMenu> {

    private static final Identifier TEXTURE = Thaumcraft.id("textures/ui/arcane_workbench.png");

    private static final TextColor COLOR_GOOD = TextColor.fromRgb(0x6E6EEE);
    private static final TextColor COLOR_BAD = TextColor.fromRgb(0xEE6E6E);
    private static final TextColor COLOR_NEUTRAL = TextColor.fromRgb(0xC0FFFF);

    private static final String TEXT_VIS_AVAILABLE = "gui.thaumcraft.arcane_crafting_vis";
    private static final String TEXT_VIS_COST = "gui.thaumcraft.arcane_crafting_cost";
    private static final String TEXT_VIS_COST_DISCOUNTED = "gui.thaumcraft.arcane_crafting_cost_discounted";

    public ArcaneWorkbenchScreen(ArcaneWorkbenchMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int requiredVis = menu.getData().get(ArcaneWorkbenchMenu.DATA_REQUIRED_VIS);
        int availableVis = menu.getData().get(ArcaneWorkbenchMenu.DATA_AVAILABLE_VIS);

        var pPoseStack = graphics.pose();
        BitPacker.readFlags(menu.getData().get(ArcaneWorkbenchMenu.DATA_ACTIVE_CRYSTALS), Aspect.Primal.class, BitPacker.Length.BYTE).forEach(p -> {
            int color = ConfigDataRegistries.ASPECTS.get(minecraft.level.registryAccess(), p.getId()).colour().argb32(.5F);
            pPoseStack.pushMatrix();
            Slot slot = menu.getSlot(p.ordinal());
            pPoseStack.translate(width / 2F + slot.x - 96.5F, height / 2F + slot.y - 90.5F);
            pPoseStack.scale(.5F, .5F);
            pPoseStack.rotateAbout((float)Math.toRadians(minecraft.level.getGameTime() % 360 + (p.hashCode() % 360)), 32, 32);
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 256 - 64, 0, 64, 64, 256, 256, color);
            pPoseStack.popMatrix();
        });

        pPoseStack.pushMatrix();
        int xBase = (this.width - 190) / 2 + 168;
        int yBase = (this.height - 234) / 2 + 46;
        pPoseStack.translate(xBase, yBase);
        pPoseStack.scale(.5F, .5F);

        if(requiredVis > 0) {
            graphics.centeredText(font, Component.translatable(TEXT_VIS_AVAILABLE, menu.getData().get(ArcaneWorkbenchMenu.DATA_AVAILABLE_VIS)), 0, 0, ARGB.opaque(requiredVis <= availableVis ? COLOR_GOOD.getValue() : COLOR_BAD.getValue()));
            int discount = menu.getData().get(ArcaneWorkbenchMenu.DATA_DISCOUNT);
            if(discount < 0)
                graphics.centeredText(font, Component.translatable(TEXT_VIS_COST_DISCOUNTED, requiredVis, Math.abs(discount) + "%"), 0, -15, ARGB.opaque(COLOR_NEUTRAL.getValue()));
            else
                graphics.centeredText(font, Component.translatable(TEXT_VIS_COST, requiredVis), 0, -15, ARGB.opaque(COLOR_NEUTRAL.getValue()));
        } else {
            graphics.centeredText(font, Component.translatable(TEXT_VIS_AVAILABLE, menu.getData().get(ArcaneWorkbenchMenu.DATA_AVAILABLE_VIS)), 0, 0, ARGB.opaque(COLOR_GOOD.getValue()));
        }
        pPoseStack.popMatrix();

        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) { }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, width / 2 - 95, height / 2 - 117, 0, 0, 192, 256, 256, 256);
    }
}
