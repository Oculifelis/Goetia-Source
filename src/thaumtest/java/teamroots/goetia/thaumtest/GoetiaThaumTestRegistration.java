package teamroots.goetia.thaumtest;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
@EventBusSubscriber(modid="goetia")
public final class GoetiaThaumTestRegistration {
 private record Entry(String name,Consumer<GameTestHelper> body){}
 private static final List<Entry> TESTS=List.of(
  new Entry("thaum_infusion_values_come_from_data",GoetiaThaumTests::infusionValuesComeFromData),
  new Entry("thaum_blade_soulfire_edge",GoetiaThaumTests::bladeSoulfireEdge),
  new Entry("thaum_blade_vis_hunger",GoetiaThaumTests::bladeVisHunger),
  new Entry("thaum_spear_impaler",GoetiaThaumTests::spearImpaler),
  new Entry("thaum_spear_long_haft",GoetiaThaumTests::spearLongHaft),
  new Entry("thaum_knife_sanguine",GoetiaThaumTests::knifeSanguine),
  new Entry("thaum_knife_bleed",GoetiaThaumTests::knifeBleed),
  new Entry("thaum_cross_sanctified",GoetiaThaumTests::crossSanctified),
  new Entry("thaum_cross_warding",GoetiaThaumTests::crossWarding),
  new Entry("thaum_notes_complete_research",GoetiaThaumTests::notesCompleteResearch),
  new Entry("thaum_daemons_carry_aspects",GoetiaThaumTests::daemonsCarryAspects),
  new Entry("thaum_cultists_and_daemons_are_allies",GoetiaThaumTests::cultistsAndDaemonsAreAllies),
  new Entry("thaum_summoning_drains_vis_and_adds_flux",GoetiaThaumTests::summoningDrainsVisAndAddsFlux),
  new Entry("thaum_impurity_gives_warp_and_purity_wards",GoetiaThaumTests::impurityGivesWarpAndPurityWards),
  new Entry("thaum_seal_binds_weak_daemons",GoetiaThaumTests::sealBindsWeakDaemons),
  new Entry("thaum_wand_parts_and_focus_spells",GoetiaThaumTests::wandPartsAndFocusSpells)
 );
 private static Identifier id(String name){return Identifier.fromNamespaceAndPath("goetia",name);}
 @SubscribeEvent public static void functions(RegisterEvent event){if(event.getRegistryKey().equals(Registries.TEST_FUNCTION))event.register(Registries.TEST_FUNCTION,helper->{for(var test:TESTS)helper.register(id(test.name()),test.body());});}
 @SubscribeEvent public static void tests(RegisterGameTestsEvent event){for(var test:TESTS){var environment=event.registerEnvironment(id("isolated_"+test.name()),new TestEnvironmentDefinition.AllOf(List.of()));event.registerTest(id(test.name()),new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION,id(test.name())),new TestData<>(environment,id("port_empty9"),80,0,true)));}}
 private GoetiaThaumTestRegistration(){}
}
