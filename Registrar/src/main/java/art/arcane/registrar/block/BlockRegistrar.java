package art.arcane.registrar.block;

import net.minecraft.core.Holder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public interface BlockRegistrar {

	// If the set returns empty, fall back to simple item registration
	default Set<Function<Item.Properties, Item>> registerItemSpecial(Holder<Block> block) {
		return Set.of();
	}
}
