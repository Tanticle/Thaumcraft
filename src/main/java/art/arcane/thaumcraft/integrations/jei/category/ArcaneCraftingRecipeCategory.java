package art.arcane.thaumcraft.integrations.jei.category;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;
import art.arcane.thaumcraft.Thaumcraft;
import art.arcane.thaumcraft.api.aspects.Aspect;
import art.arcane.thaumcraft.data.recipes.ArcaneCraftingRecipe;
import art.arcane.thaumcraft.integrations.jei.ThaumcraftJEIPlugin;
import art.arcane.thaumcraft.registries.ConfigDataRegistries;
import art.arcane.thaumcraft.registries.ConfigItems;

public class ArcaneCraftingRecipeCategory implements IRecipeCategory<ArcaneCraftingRecipe> {
    private static final Identifier BACKGROUND_TEXTURE = Thaumcraft.id("textures/ui/arcane_workbench_jei.png");

    @Override
    public IRecipeType<ArcaneCraftingRecipe> getRecipeType() {
        return ThaumcraftJEIPlugin.ARCANE_RECIPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.thaumcraft.arcane_workbench");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return null;
    }

    @Override
    public int getWidth() {
        return 196;
    }

    @Override
    public int getHeight() {
        return 144;
    }

    @Override
    public void draw(ArcaneCraftingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEXTURE, 0, 0, 0, 0, getWidth(), getHeight(), getWidth(), getHeight());

        var pose = guiGraphics.pose();
        pose.pushMatrix();
        pose.translate(168, 94);
        pose.scale(.75F, .75F);
        guiGraphics.centeredText(Minecraft.getInstance().font, String.format("%d vis", recipe.visAmount()), 0, 0, 0x6E6EEE);
        pose.popMatrix();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ArcaneCraftingRecipe recipe, IFocusGroup focuses) {
        for (var crystalKind : Aspect.Primal.values()) {
            var slot = builder.addInputSlot();
            switch (crystalKind) {
                case CHAOS -> slot.setPosition(64, 116);
                case ORDER -> slot.setPosition(112, 93);
                case WATER -> slot.setPosition(112, 35);
                case AIR -> slot.setPosition(64, 13);
                case FIRE -> slot.setPosition(16, 35);
                case EARTH -> slot.setPosition(16, 93);
            }

            var amount = recipe.crystals().getOrDefault(crystalKind, 0);
            if (amount != 0) {
                var aspect = ConfigDataRegistries.ASPECTS.getHolderOrDefault(Minecraft.getInstance().getConnection().registryAccess(), crystalKind.getId());
                var crystalItem = ConfigItems.VIS_CRYSTAL.value().create(aspect);
                crystalItem.setCount(amount);
                slot.add(crystalItem);
            }
        }

        var grid = recipe.grid();
        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                Ingredient i = grid.keys().get(grid.pattern().get(y).charAt(x));
                var slot = builder.addInputSlot(40 + x * 24, 40 + y * 24);
                if (i != null)
                    slot.add(i);
            }
        }

        builder.addOutputSlot().add(recipe.result().create()).setPosition(160, 64);

        builder.moveRecipeTransferButton(150, 112);
    }
}
