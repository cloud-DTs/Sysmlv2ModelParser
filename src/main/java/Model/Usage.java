package Model;

import Mapper.Mapper;
import Model.Core.Core;
import lombok.Getter;

import org.omg.sysml.lang.sysml.*;
import org.omg.sysml.util.TypeUtil;

import java.lang.Class;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import Mapper.NewUtil;

public abstract class Usage<C extends Core<? super U>, U extends Feature,D extends Definition<?,?>> extends AbstractType<U, C> {



	@Getter private ElemWithMult multiplicity;
	/** All usages this usage specializes: its redefinitions and its subsettings, in declared order. */
	@Getter private List<Usage<?, ?, ?>> specializations = List.of();
	/** Usages this usage redefines ({@code :>>}), each where it is declared. */
	@Getter private List<Usage<?, ?, ?>> redefinitions = List.of();
	/** Usages this usage subsets ({@code :>}), resolved in this usage's context. */
	@Getter private List<Usage<?, ?, ?>> subsettings = List.of();
	@Getter private Optional<D> definition = Optional.empty();

	protected Usage(U sysmlElement, Mapper newMappe) {
		super(sysmlElement,newMappe);
		multiplicity = NewUtil.getMultiplicityRange(sysmlElement);
	}

	@Override
	public void fillSlots() {
		super.fillSlots();
		mapSpecializations();
		List<Classifier> definitions = sysmlElement.getType().stream()
				.filter(Classifier.class::isInstance).map(Classifier.class::cast)
				.filter(x -> !instance.getNewUtil().isFromStandardLibrary(x)).toList();
		if (definitions.isEmpty()){
			return;
		}
		Classifier def = mostSpecificDefinition(definitions);
		AbstractType<?, ?> mappedDef = instance.map(def, null);
		if(mappedDef == null){
			return;
		}
		// typed map throws a clear error if the definition does not fit the D of this usage class
		definition = Optional.of(instance.map(def, null, Slots.<D>rawClassOf(instance.getRequiredDefinitionType(getClass()))));
	}

	private Classifier mostSpecificDefinition(List<Classifier> definitions){
		List<Classifier> mostSpecific = definitions.stream().filter(candidate -> definitions.stream().filter(other -> other != candidate).noneMatch(other -> TypeUtil.getSupertypesOf(other, true).contains(candidate))).toList();

		if (mostSpecific.size() == 1) {
			return mostSpecific.getFirst();
		}

		if (mostSpecific.isEmpty()) {
			throw new IllegalArgumentException("No most specific definition found.");
		}

		throw new IllegalArgumentException("Multiple unrelated definitions found: " + mostSpecific.stream().map(Classifier::getQualifiedName).toList());
	}

	private void mapSpecializations() {
		Class<Usage<?, ?, ?>> usageClass = Slots.rawClassOf(Usage.class);
		List<Usage<?, ?, ?>> all = new ArrayList<>();
		List<Usage<?, ?, ?>> redefined = new ArrayList<>();
		List<Usage<?, ?, ?>> subsetted = new ArrayList<>();
		for (Subsetting subsetting : sysmlElement.getOwnedSubsetting()) {
			if (subsetting instanceof ReferenceSubsetting) {
				continue;
			}
			Feature general = subsetting.getSubsettedFeature();
			if (general == null || instance.getNewUtil().isfromLibraryRawType(general) || instance.getNewUtil().isFromStandardLibrary(general)) {
				continue;
			}
			if (subsetting instanceof Redefinition && general.getChainingFeature().isEmpty()) {
				// In this usage's context the redefined feature is replaced by this usage,
				// so it is mapped where it is declared.
				AbstractType<?, ?> mapped = mapDeclared(general);
				if (!usageClass.isInstance(mapped)) {
					throw new IllegalStateException("Redefined feature '%s' mapped as %s, expected %s"
							.formatted(general.getName(), mapped == null ? "nothing" : mapped.getClass().getSimpleName(), usageClass.getSimpleName()));
				}
				Usage<?, ?, ?> usage = usageClass.cast(mapped);
				redefined.add(usage);
				all.add(usage);
			} else {
				Usage<?, ?, ?> usage = instance.mapChain(general.getChainingFeature().isEmpty() ? List.of(general) : general.getChainingFeature(), this, usageClass);
				if (subsetting instanceof Redefinition) redefined.add(usage);
				else subsetted.add(usage);
				all.add(usage);
			}
		}
		specializations = List.copyOf(all);
		redefinitions = List.copyOf(redefined);
		subsettings = List.copyOf(subsetted);
	}

	/** Maps a feature in the context of the types that own it, from the outermost one in. */
	private AbstractType<?, ?> mapDeclared(Type type) {
		Type owner = type instanceof Feature feature ? feature.getOwningType() : null;
		AbstractType<?, ?> context = owner == null ? null : mapDeclared(owner);
		return instance.map(type, context);
	}

	public Optional<FeatureDirectionKind> getDirection() {
		FeatureDirectionKind direction = sysmlElement.getDirection();
		if (direction == null) return Optional.empty();
		return Optional.of(direction);
	}




}
