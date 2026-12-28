package art.arcane.thaumcraft.api;

import art.arcane.thaumcraft.registries.ConfigItemComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import tld.unknown.baubles.api.BaubleType;
import tld.unknown.baubles.api.Baubles;

import java.util.Set;
import java.util.stream.Collectors;

public final class ThaumcraftUtils {

    public static boolean shouldShowAspects() {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen != null && mc.level != null && mc.options.keyShift.isDown();
    }

	public static boolean playerHasGoggleSight(Player player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).has(ConfigItemComponents.GOGGLE_SIGHT.value()) ||
				Baubles.API.getBaublesInventory(player).getBaubleInSlot(BaubleType.HEAD).has(ConfigItemComponents.GOGGLE_SIGHT.value()) ||
				player.getMainHandItem().has(ConfigItemComponents.GOGGLE_SIGHT.value()) ||
				player.getOffhandItem().has(ConfigItemComponents.GOGGLE_SIGHT.value());
	}

	public static float getPlayerVisModifier(Player player) {
		float modifier = 0;
		for(ItemStack bauble : Baubles.API.getBaublesInventory(player).getAllSlots()) {
			if(bauble.has(ConfigItemComponents.VIS_COST_MODIFIER.value())){
				modifier += bauble.get(ConfigItemComponents.VIS_COST_MODIFIER.value());
			}
		}
		modifier += (float)Set.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET).stream()
				.filter(s -> player.getItemBySlot(s).has(ConfigItemComponents.VIS_COST_MODIFIER.value()))
				.collect(Collectors.summarizingDouble(s -> player.getItemBySlot(s).get(ConfigItemComponents.VIS_COST_MODIFIER.value()))).getSum();

		return modifier;
	}
}
