package Model;

import Mapper.Mapper;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class Package extends Namespace<org.omg.sysml.lang.sysml.Package> {

	@Getter private final List<Definition<?,?>> definitions = new ArrayList<>();
	@Getter private final String fileName;

	public Package(org.omg.sysml.lang.sysml.Package sysmlElement, Mapper mapper) {
		super(sysmlElement, mapper);
		this.fileName = sysmlElement.eResource() == null ? null : sysmlElement.eResource().getURI().lastSegment();
	}
}
