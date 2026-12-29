package Rules;

import Executor.SemanticException;
import Executor.SemanticRule;
import Main.ResultConverter;
import Mapper.NewUtil;
import org.omg.sysml.lang.sysml.Element;
import org.omg.sysml.lang.sysml.Namespace;
import org.omg.sysml.lang.sysml.Package;
import org.omg.sysml.lang.sysml.Type;
import org.omg.sysml.lang.sysml.Usage;

public class PackageStructureRule extends SemanticRule {

	public PackageStructureRule(NewUtil newUtil) {
		super(newUtil);
	}

	@Override
	public boolean isValid(ResultConverter resultConverter) throws SemanticException {
		for (Element root : newUtil.getResourceContainer().getUserResources().getRootElement()) {
			String file = root.eResource() == null ? "" : root.eResource().getURI().lastSegment();
			if (root instanceof Namespace namespace && !namespace.getOwnedImport().isEmpty()) {
				throw new SemanticException("%s: imports are only allowed inside a package".formatted(file));
			}
			for (Element element : root.getOwnedElement()) {
				if (element instanceof Type) {
					throw new SemanticException("%s: '%s' is outside a package; a file may only contain packages".formatted(file, element.getName()));
				}
				if (element instanceof Package pkg) {
					checkPackage(file, pkg);
				}
			}
		}
		return true;
	}

	private void checkPackage(String file, Package pkg) throws SemanticException {
		for (Element member : pkg.getOwnedElement()) {
			if (member instanceof Package) {
				throw new SemanticException("%s: package '%s' is inside package '%s'; packages cannot be nested".formatted(file, member.getName(), pkg.getName()));
			}
			if (member instanceof Usage) {
				throw new SemanticException("%s: '%s' in package '%s' is a usage; a package may only contain definitions".formatted(file, member.getName(), pkg.getName()));
			}
		}
	}
}
