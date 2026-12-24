package art.arcane.registrar;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.common.EventBusSubscriber;


public class Utils {




	public static Identifier getBlockLocation(Holder<?> holder, String... subfolder) {
		Identifier id = holder.getKey().identifier();
		if(subfolder.length == 0) {
			return id.withPath(s -> String.format("block/%s", s));
		}
		return id.withPath(s -> String.format("block/%s/%s", String.join("/", subfolder), s));
	}
}
