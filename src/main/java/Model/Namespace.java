package Model;

import Mapper.Mapper;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.xtext.nodemodel.INode;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class Namespace<T extends org.omg.sysml.lang.sysml.Namespace> {

	protected Mapper instance;

	@Getter
	protected T sysmlElement;

	@Getter
	private final String name;

	@Getter
	@Setter
	private UUID id;

	@Getter protected final List<String> imports = new ArrayList<>();

	public Namespace(T sysmlElement, Mapper mapper){
		this.sysmlElement = sysmlElement;
		this.name = sysmlElement.getName();
		this.instance = mapper;
	}

	public void fillSlots() {
		sysmlElement.getOwnedImport().stream().map(Namespace::importText).forEach(imports::add);
	}

	private static String importText(org.omg.sysml.lang.sysml.Import anImport) {
		INode node = NodeModelUtils.getNode(anImport);
		return node == null ? null : node.getText().strip() + ";";
	}

}
