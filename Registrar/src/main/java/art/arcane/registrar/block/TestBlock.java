package art.arcane.registrar.block;

import net.minecraft.world.level.block.Block;

@Registrar(namespace = "registrar", identifier = "test_block")
public class TestBlock extends Block implements BlockDatagen {

	public TestBlock(Properties properties) {
		super(properties);
	}

	// Block Implementation x
	// Identifier for registration x
	// Model Provider x
	// Item Model X
	// Tags for Block and Item x
}
