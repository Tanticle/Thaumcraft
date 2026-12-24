package art.arcane.registrar.block;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Registrar {
	String namespace();
	String identifier();

	enum Type {
		BLOCK,
		ITEM
	}
}
