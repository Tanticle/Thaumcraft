package art.arcane.registrar;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = "registrar")
public class Registrar {

	private static final String EXAMPLE_CLASSPATH = "art.arcane.registrar";

	public static void gatherData(GatherDataEvent.Client e) {

	}
}
