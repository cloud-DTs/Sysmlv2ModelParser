package Model;


import Mapper.Mapper;
import Model.Core.Core;
import Model.Core.CoreApi;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

public abstract class AbstractType<T extends org.omg.sysml.lang.sysml.Type, C extends Core<? super T>> extends Namespace<T> implements CoreApi<C> {

	private C core;


	@Getter
	@Setter
	protected boolean isInherited;

	@Getter
	private Optional<AbstractType<?,?>> parent = Optional.empty();


	public AbstractType(T sysmlElement, Mapper mapper) {
		super(sysmlElement, mapper);

	}

	@Getter
	@Setter
	protected boolean isLibrary = false;

	public void setParent(AbstractType<?,?> parent) {
		if (parent != null && this.parent.isEmpty()) {
			this.parent = Optional.of(parent);
		}
	}


	public void fillSlots() {
		super.fillSlots();
		getCore().fillSlots(this); }

	@Override
	public C getCore() {
		return core;
	}


}
