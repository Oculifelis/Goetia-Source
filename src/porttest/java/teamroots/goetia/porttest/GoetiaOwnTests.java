package teamroots.goetia.porttest;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import com.fundamentum.faction.Factions;
import com.fundamentum.port.FId;
import com.fundamentum.trait.Traits;
import teamroots.goetia.*;
import teamroots.goetia.recipes.DemonForgeRecipeManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
@net.neoforged.neoforge.gametest.GameTestHolder("goetia")
@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
/** 0.4.0 checks: tags, creature type, traits, data tables, factions, holy damage and Nether spawns. */
public final class GoetiaOwnTests {
 private static FakePlayer player(GameTestHelper h){var p=FakePlayerFactory.get(h.getLevel(),new GameProfile(UUID.randomUUID(),"GoetiaTest"));p.setGameMode(GameType.SURVIVAL);var at=h.absolutePos(new BlockPos(3,2,3));p.setPos(at.getX()+.5,at.getY(),at.getZ()+.5);p.getPersistentData().remove("goetia");return p;}
 private static net.minecraft.resources.ResourceLocation rl(String ns,String path){return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ns,path);}
 private static boolean item(String id,String ns,String tag){return new ItemStack(GoetiaContent.item(id)).is(TagKey.create(Registries.ITEM,rl(ns,tag)));}
 @GameTest(template="port_empty9",timeoutTicks=80) public static void daemonTagsAndCreatureType(GameTestHelper h){
  var creature=TagKey.create(Registries.ENTITY_TYPE,rl("fundamentum","creature/demon"));
  for(var d:GoetiaEntities.DEMONS)h.assertTrue(d.get().builtInRegistryHolder().is(GoetiaTables.DEMON_TAG)&&d.get().builtInRegistryHolder().is(creature),"daemon in goetia:demons and the demon creature type");
  for(var s:GoetiaEntities.SYMBOLS)h.assertTrue(!s.get().builtInRegistryHolder().is(GoetiaTables.DEMON_TAG),"symbols are not daemons");
  h.assertTrue(item("abyssal_blade","minecraft","swords")&&item("blood_knife","fundamentum","weapon/dagger")&&item("demon_horn_spear","fundamentum","weapon/spear"),"weapon tags");
  h.assertTrue(item("holy_cross","goetia","holy")&&item("demon_hide","c","leathers")&&item("imp_tallow","c","tallow")&&item("lost_demon_notes_3","goetia","lost_notes"),"item tags");
  h.succeed();}
 private static boolean trait(String item,String trait){return Traits.traits(new ItemStack(GoetiaContent.item(item))).keySet().stream().anyMatch(k->k.toString().equals("goetia:"+trait));}
 @GameTest(template="port_empty9",timeoutTicks=80) public static void weaponTraitsAreAssigned(GameTestHelper h){
  h.assertTrue(trait("abyssal_blade","infernal_edge")&&trait("demon_horn_spear","infernal_edge")&&trait("demon_horn_spear","horn_pierce"),"blade and spear traits");
  h.assertTrue(trait("blood_knife","bloodletting")&&!trait("blood_knife","infernal_edge"),"blood knife heals and does not burn");
  h.assertTrue(trait("holy_cross","consecrated"),"holy cross trait");
  h.succeed();}
 @GameTest(template="port_empty9",timeoutTicks=80) public static void dataTablesLoad(GameTestHelper h){
  h.assertTrue(GoetiaTables.symbols.raw("goetia:symbol_imp")!=null&&GoetiaTables.cost(0)==5&&GoetiaTables.cost(5)==23,"symbol costs from data");
  h.assertTrue(GoetiaTables.summon(2)==GoetiaEntities.DEMONS.get(2).get(),"summon symbol names its daemon");
  var demon=GoetiaTables.daemons.raw("goetia:demon");h.assertTrue(demon!=null&&demon.get("value").getAsInt()==22,"daemon values from data");
  var r=DemonForgeRecipeManager.recipes.get(GoetiaContent.item("demon_horn"));h.assertTrue(r!=null&&r.cost==45&&r.result.getItem()==GoetiaContent.item("demon_horn_spear"),"forge recipe from data");
  h.assertTrue(DemonForgeRecipeManager.recipes.size()==2,"exactly the two shipped forge recipes");
  h.succeed();}
 @GameTest(template="port_empty9",timeoutTicks=80) public static void factionsAndAlignmentMirror(GameTestHelper h){
  h.assertTrue(Factions.get(FId.of("goetia","infernal_host"))!=null&&Factions.get(FId.of("goetia","heavenly_host"))!=null,"both factions load");
  var p=player(h);GoetiaPlayer.set(p,"impurity",40);GoetiaPlayer.set(p,"purity",12);
  h.assertTrue(Factions.alignment(p,FId.of("goetia","impurity"))==40&&Factions.alignment(p,FId.of("goetia","purity"))==12,"purity and impurity mirror onto the alignment axes");
  h.succeed();}
 private static float hit(GameTestHelper h,int x,boolean holy){var w=h.getLevel();var d=GoetiaEntities.DEMONS.get(0).get().create(w);var at=h.absolutePos(new BlockPos(x,2,3));d.setPos(at.getX()+.5,at.getY(),at.getZ()+.5);d.setNoAi(true);w.addFreshEntity(d);float before=d.getHealth();d.hurt(holy?GoetiaTables.holy(w,null):GoetiaTables.infernal(w,null),4);float taken=before-d.getHealth();d.discard();return taken;}
 @GameTest(template="port_empty9",timeoutTicks=80) public static void holyDamageHurtsDaemonsMore(GameTestHelper h){
  float holy=hit(h,2,true),infernal=hit(h,5,false);
  h.assertTrue(infernal>0&&holy>infernal*1.2f,"holy damage hits an imp harder than infernal damage, holy "+holy+" infernal "+infernal);
  h.succeed();}
 @GameTest(template="port_empty9",timeoutTicks=80) public static void netherSpawnsListDaemons(GameTestHelper h){
  var biome=h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.NETHER_WASTES);var type=GoetiaEntities.DEMONS.get(0).get();var fiend=GoetiaEntities.DEMONS.get(1).get();var demon=GoetiaEntities.DEMONS.get(2).get();
  var mobs=biome.value().getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
  h.assertTrue(mobs.stream().anyMatch(s->s.type==type),"imps spawn in the nether wastes");
  h.assertTrue(mobs.stream().anyMatch(s->s.type==fiend),"fiends spawn in the nether wastes");
  h.assertTrue(mobs.stream().noneMatch(s->s.type==demon),"demons are never natural spawns");
  h.succeed();}
 private GoetiaOwnTests(){}
}
