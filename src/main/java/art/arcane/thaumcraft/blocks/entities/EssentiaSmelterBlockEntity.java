package art.arcane.thaumcraft.blocks.entities;

import art.arcane.thaumcraft.registries.ConfigBlockEntities;
import art.arcane.thaumcraft.util.simple.SimpleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class EssentiaSmelterBlockEntity extends SimpleBlockEntity {

	public EssentiaSmelterBlockEntity(BlockPos pPos, BlockState pBlockState) {
		super(ConfigBlockEntities.ESSENTIA_SMELTER.entityType(), pPos, pBlockState);
	}
}
