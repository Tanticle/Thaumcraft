package art.arcane.registrar;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public final class DatagenUtils {

	public static final class Blocks {

		public static void simpleBlock(BlockModelGenerators generators, Holder<Block> block) {
			Identifier id = Utils.getBlockLocation(block);
			TextureMapping mapping = new TextureMapping().put(TextureSlot.ALL, new Material(id)).put(TextureSlot.PARTICLE, new Material(id));
			TexturedModel.Provider model = TexturedModel.createDefault(b -> mapping, ModelTemplates.CUBE_ALL);
			generators.createTrivialBlock(block.value(), model);
		}
	}

	public static final class Items {

		public static void simpleBlockItem(BlockModelGenerators generators, Holder<Block> block) {}
	}
}
