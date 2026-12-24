package art.arcane.registrar.block;

import art.arcane.registrar.DatagenUtils;
import art.arcane.registrar.Utils;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

public interface BlockDatagen {

	default void blockData(BlockModelGenerators output, Holder<Block> holder) {
		DatagenUtils.Blocks.simpleBlock(output, holder);
	}
	default void blockItemModel(ItemModelOutput output, Holder<? extends Block> block, Holder<? extends Item> item) {
		output.accept(item.value(), ItemModelUtils.plainModel(Utils.getBlockLocation(block)));
	}

	default void blockTags(BlockTagsProvider provider) { }
	default void blockItemTags(ItemTagsProvider provider) { }

	default void dataMapEntries(DataMapProvider provider) { }
}
