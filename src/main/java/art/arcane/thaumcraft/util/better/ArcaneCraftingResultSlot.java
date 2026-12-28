package art.arcane.thaumcraft.util.better;

import art.arcane.thaumcraft.data.aura.AuraHelper;
import art.arcane.thaumcraft.menus.ArcaneWorkbenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import art.arcane.thaumcraft.data.recipes.ArcaneCraftingRecipe;

public class ArcaneCraftingResultSlot extends Slot {

    private final SimpleContainer craftSlots;
    private final Player player;
    private int removeCount;
    private final BlockPos tablePos;

    public ArcaneCraftingResultSlot(Player pPlayer, SimpleContainer pCraftSlots, ResultContainer pContainer, int pSlot, int pXPosition, int pYPosition, BlockPos tablePos) {
        super(pContainer, pSlot, pXPosition, pYPosition);
        this.player = pPlayer;
        this.craftSlots = pCraftSlots;
        this.tablePos = tablePos;
    }

    public boolean mayPlace(ItemStack pStack) {
        return false;
    }

    public ItemStack remove(int pAmount) {
        if(this.hasItem()) {
            this.removeCount += Math.min(pAmount, this.getItem().getCount());
        }

        return super.remove(pAmount);
    }

    protected void onQuickCraft(ItemStack pStack, int pAmount) {
        this.removeCount += pAmount;
        this.checkTakeAchievements(pStack);
    }

    protected void onSwapCraft(int pNumItemsCrafted) {
        this.removeCount += pNumItemsCrafted;
    }

    //TODO Better crafting event
    protected void checkTakeAchievements(ItemStack pStack) {
        if(this.removeCount > 0) {
            pStack.onCraftedBy(this.player, this.removeCount);
            //CRaftingEv.firePlayerCraftingEvent(this.player, pStack, this.craftSlots);
        }

        this.removeCount = 0;
    }

    @Override
    public boolean mayPickup(Player player) {
        if(player.level().isClientSide())
                return false;
        ArcaneCraftingRecipe recipe = (ArcaneCraftingRecipe)((ResultContainer)container).getRecipeUsed().value();
        return AuraHelper.getVis(player.level(), tablePos) >= recipe.modifiedVisCost(player);
    }

    public void onTake(Player pPlayer, ItemStack pStack) {
        if(pPlayer.level().isClientSide())
            return;
        this.checkTakeAchievements(pStack);
        ArcaneCraftingRecipe recipe = (ArcaneCraftingRecipe)((ResultContainer)container).getRecipeUsed().value();

        recipe.crystals().forEach((primal, amount) -> craftSlots.removeItem(primal.ordinal(), amount));

        AuraHelper.drainVis(pPlayer.level(), tablePos, recipe.modifiedVisCost(pPlayer), false);

        for(int i = 0; i < 9; i++) {
            int slot = ArcaneWorkbenchMenu.SLOT_GRID_START + i;
            ItemStack itemStack = this.craftSlots.getItem(slot);
            ItemStack replacement = ItemStack.EMPTY;
            if(!itemStack.isEmpty() && itemStack.getCraftingRemainder() != null)
                replacement = itemStack.getCraftingRemainder().create();
            if (!itemStack.isEmpty()) {
                this.craftSlots.removeItem(slot, 1);
                itemStack = this.craftSlots.getItem(slot);
            }

            if (!replacement.isEmpty()) {
                if (itemStack.isEmpty()) {
                    this.craftSlots.setItem(slot, replacement);
                } else if (ItemStack.isSameItemSameComponents(itemStack, replacement)) {
                    replacement.grow(itemStack.getCount());
                    this.craftSlots.setItem(slot, replacement);
                } else if (!this.player.getInventory().add(replacement)) {
                    this.player.drop(replacement, false);
                }
            }
        }
    }
}
