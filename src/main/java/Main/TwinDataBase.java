package Main;

import Model.AbstractType;
import lombok.Getter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class TwinDataBase {

	@Getter private final Map<UUID, AbstractType<?,?>> elements = new LinkedHashMap<>();
	@Getter private final List<Model.Package> rootElements = new ArrayList<>();

	public TwinDataBase(Collection<? extends AbstractType<?,?>> elements, List<Model.Package> rootElements) {
		this(elements);
		this.rootElements.addAll(rootElements);
	}

	public TwinDataBase(Collection<? extends AbstractType<?,?>> elements) {
		for (AbstractType<?,?> m : elements) {
			this.elements.put(m.getId(), m);
		}
	}


}