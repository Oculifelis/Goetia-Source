package teamroots.goetia.thaumtest;
import java.util.UUID;
import com.fundamentum.trait.Traits;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.capability.KnowledgeAccess;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.content.aspect.EntityAspects;
import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import teamroots.goetia.*;
import teamroots.goetia.compat.thaumaturge.DevilsTrapSeal;
import teamroots.goetia.compat.thaumaturge.GoetiaFocusSpell;
import teamroots.goetia.compat.thaumaturge.GoetiaInfusions;
import teamroots.goetia.compat.thaumaturge.GoetiaThaum;

/** Thaumaturge support: infusion upgrades, research, aspects, allies, aura and warp hooks, the seal and the focus spells. */
@net.neoforged.neoforge.gametest.GameTestHolder("goetia")
@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
public final class GoetiaThaumTests {
 private static FakePlayer player(GameTestHelper h){var p=FakePlayerFactory.get(h.getLevel(),new GameProfile(UUID.randomUUID(),"GoetiaThaum"));p.setGameMode(GameType.SURVIVAL);var at=h.absolutePos(new BlockPos(3,2,3));p.setPos(at.getX()+.5,at.getY(),at.getZ()+.5);p.getPersistentData().remove("goetia");return p;}
 private static ItemStack weapon(String id,boolean infused){var s=new ItemStack(GoetiaContent.item(id));if(infused)GoetiaInfusions.mark(s);return s;}
 private static <T extends LivingEntity> T spawn(GameTestHelper h,EntityType<T> type,int x,int z){var w=h.getLevel();T e=type.create(w);var at=h.absolutePos(new BlockPos(x,2,z));e.setPos(at.getX()+.5,at.getY(),at.getZ()+.5);if(e instanceof Mob m)m.setNoAi(true);w.addFreshEntity(e);return e;}
 private static GoetiaDemon daemon(GameTestHelper h,int kind,int x,int z){return spawn(h,GoetiaEntities.DEMONS.get(kind).get(),x,z);}
 /** Damage a fresh target takes from one melee hit by a player holding the stack. */
 private static float hit(GameTestHelper h,FakePlayer p,ItemStack held,LivingEntity target,float amount){p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,held);float before=target.getHealth();target.hurt(p.damageSources().playerAttack(p),amount);return before-target.getHealth();}
 private static boolean near(double a,double b,double slack){return Math.abs(a-b)<=slack;}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void infusionValuesComeFromData(GameTestHelper h){
  h.assertTrue(GoetiaThaum.infusion(GoetiaInfusions.BLADE,"burn_seconds",-1)==6&&GoetiaThaum.infusion(GoetiaInfusions.BLADE,"kill_vis",-1)==2,"blade numbers load");
  h.assertTrue(GoetiaThaum.infusion(GoetiaInfusions.SPEAR,"armour_ignored",-1)==0.5&&GoetiaThaum.infusion(GoetiaInfusions.SPEAR,"reach",-1)==1,"spear numbers load");
  h.assertTrue(GoetiaThaum.infusion(GoetiaInfusions.KNIFE,"heal_share",-1)==0.35&&GoetiaThaum.infusion(GoetiaInfusions.KNIFE,"bleed_ticks",-1)==60,"knife numbers load");
  h.assertTrue(GoetiaThaum.infusion(GoetiaInfusions.CROSS,"daemon_bonus",-1)==6&&GoetiaThaum.infusion(GoetiaInfusions.CROSS,"reach_multiplier",-1)==2,"cross numbers load");
  h.assertTrue(GoetiaThaum.rate("impurity_per_warp",-1)>0&&GoetiaThaum.rate("summon_vis_per_level",-1)>0,"rates load");
  var recipes=h.getLevel().getServer().getRecipeManager();
  for(String r:new String[]{"infusion/abyssal_blade","infusion/demon_horn_spear","infusion/blood_knife","infusion/holy_cross","arcane/wand_cap_demon_horn","arcane/wand_rod_demon_hide","crucible/devils_trap_seal"})
   h.assertTrue(recipes.byKey(GoetiaThaum.id(r)).isPresent(),"recipe goetia:"+r+" loads");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void bladeSoulfireEdge(GameTestHelper h){
  var p=player(h);
  // Daemons are fire immune and never count as burning, so the bonus is checked on zombies.
  var a=spawn(h,EntityType.ZOMBIE,1,1);a.igniteForSeconds(10);var b=spawn(h,EntityType.ZOMBIE,5,1);b.igniteForSeconds(10);
  float plain=hit(h,p,weapon("abyssal_blade",false),a,4),infused=hit(h,p,weapon("abyssal_blade",true),b,4);
  h.assertTrue(infused>plain+1.5f,"infused blade adds 2 against a burning target, plain "+plain+" infused "+infused);
  var c=daemon(h,2,1,5);hit(h,p,weapon("abyssal_blade",true),c,1);
  h.assertTrue(c.getRemainingFireTicks()>=110,"infused blade sets 6 s of fire, got "+c.getRemainingFireTicks());
  var d=daemon(h,2,5,5);hit(h,p,weapon("abyssal_blade",false),d,1);
  h.assertTrue(d.getRemainingFireTicks()<=60,"plain blade keeps 3 s of fire, got "+d.getRemainingFireTicks());
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void bladeVisHunger(GameTestHelper h){
  var p=player(h);var w=h.getLevel();var imp=daemon(h,0,3,3);var at=imp.blockPosition();
  AuraHelper.drainVis(w,at,10000,false);float before=AuraHelper.getVis(w,at);
  hit(h,p,weapon("abyssal_blade",true),imp,1000);
  float after=AuraHelper.getVis(w,at);
  h.assertTrue(!imp.isAlive()&&after>=before+1.9f,"a kill with the infused blade returns 2 vis, before "+before+" after "+after);
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void spearImpaler(GameTestHelper h){
  var p=player(h);
  LivingEntity[] z=new LivingEntity[2];
  for(int i=0;i<2;i++){z[i]=spawn(h,EntityType.ZOMBIE,1+i*4,3);z[i].setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));z[i].setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.DIAMOND_CHESTPLATE));z[i].setItemSlot(EquipmentSlot.LEGS,new ItemStack(Items.DIAMOND_LEGGINGS));z[i].setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.DIAMOND_BOOTS));z[i].getAttribute(Attributes.ARMOR).setBaseValue(20);z[i].getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(8);}
  float plain=hit(h,p,weapon("demon_horn_spear",false),z[0],10),infused=hit(h,p,weapon("demon_horn_spear",true),z[1],10);
  h.assertTrue(infused>plain*1.15f,"infused spear ignores more armour, plain "+plain+" infused "+infused);
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void spearLongHaft(GameTestHelper h){
  double[] reach={0,0};
  for(int i=0;i<2;i++){int k=i;weapon("demon_horn_spear",i==1).forEachModifier(EquipmentSlot.MAINHAND,(attr,mod)->{if(attr.equals(Attributes.ENTITY_INTERACTION_RANGE))reach[k]+=mod.amount();});}
  h.assertTrue(near(reach[1]-reach[0],1,0.001),"infused spear adds 1 reach, plain "+reach[0]+" infused "+reach[1]);
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void knifeSanguine(GameTestHelper h){
  var p=player(h);float[] healed=new float[2];
  for(int i=0;i<2;i++){p.setHealth(4);var d=daemon(h,2,1+i*4,3);float dealt=hit(h,p,weapon("blood_knife",i==1),d,6);healed[i]=(p.getHealth()-4)/Math.max(0.01f,dealt);}
  h.assertTrue(near(healed[0],0.2,0.05)&&near(healed[1],0.35,0.05),"knife heals 20% plain and 35% infused, got "+healed[0]+" and "+healed[1]);
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void knifeBleed(GameTestHelper h){
  var p=player(h);var a=daemon(h,2,1,3);var b=daemon(h,2,5,3);
  hit(h,p,weapon("blood_knife",false),a,1);hit(h,p,weapon("blood_knife",true),b,1);
  var effect=b.getEffect(Traits.BLEED);
  h.assertTrue(!a.hasEffect(Traits.BLEED)&&effect!=null&&near(effect.getDuration(),60,2),"infused knife bleeds for 3 s");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void crossSanctified(GameTestHelper h){
  var p=player(h);var a=daemon(h,2,1,3);var b=daemon(h,2,5,3);
  float plain=hit(h,p,weapon("holy_cross",false),a,2),infused=hit(h,p,weapon("holy_cross",true),b,2);
  h.assertTrue(infused>plain+2f,"infused cross deals 6 bonus against daemons, plain "+plain+" infused "+infused);
  p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,weapon("holy_cross",false));double near=GoetiaHooks.crossReach.applyAsDouble(p);
  p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,weapon("holy_cross",true));double far=GoetiaHooks.crossReach.applyAsDouble(p);
  h.assertTrue(near(far,near*2,0.001),"infused cross burns at twice the reach, "+near+" and "+far);
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void crossWarding(GameTestHelper h){
  var p=player(h);p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,weapon("holy_cross",false));p.tickCount=40;
  NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p));
  h.assertTrue(!p.hasEffect(TTMobEffects.WARP_WARD),"plain cross gives no ward");
  p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,weapon("holy_cross",true));
  NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p));
  h.assertTrue(p.hasEffect(TTMobEffects.WARP_WARD),"infused cross gives warp ward while held");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void notesCompleteResearch(GameTestHelper h){
  var p=player(h);var k=KnowledgeAccess.of(p);
  h.assertTrue(!k.isResearchComplete(GoetiaThaum.id("goetia")),"research starts locked");
  GoetiaPlayer.learn(p,"impSymbol");
  h.assertTrue(k.isResearchComplete(GoetiaThaum.id("goetia"))&&k.isResearchComplete(GoetiaThaum.id("imp_symbol")),"a lost note completes the Goetia entry and its symbol");
  h.assertTrue(GoetiaThaum.knows(p,"imp_symbol")&&!GoetiaThaum.knows(p,"forge_symbol"),"only the learned symbol is known");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void daemonsCarryAspects(GameTestHelper h){
  var reg=h.getLevel().registryAccess();
  for(int i=0;i<3;i++){var list=EntityAspects.of(GoetiaEntities.DEMONS.get(i).get());
   h.assertTrue(list.amountOf(TTAspects.IGNIS,reg)>0&&list.amountOf(TTAspects.MORTUUS,reg)>0&&list.amountOf(TTAspects.PRAECANTATIO,reg)>0,"daemon "+i+" has ignis, mortuus and praecantatio");}
  h.assertTrue(EntityAspects.of(GoetiaEntities.DEMONS.get(2).get()).amountOf(TTAspects.POTENTIA,reg)>0,"the demon also has potentia");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void cultistsAndDaemonsAreAllies(GameTestHelper h){
  @SuppressWarnings("unchecked") var type=(EntityType<Mob>)(EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("thaumaturge","cultist_knight"));
  var cultist=spawn(h,type,1,3);var imp=daemon(h,0,5,3);var cow=spawn(h,EntityType.COW,3,5);
  h.assertTrue(GoetiaThaum.allied(cultist,imp)&&GoetiaThaum.allied(imp,cultist)&&!GoetiaThaum.allied(imp,cow),"cultists and daemons are allied");
  imp.setTarget(cultist);cultist.setTarget(imp);
  h.assertTrue(imp.getTarget()==null&&cultist.getTarget()==null,"neither targets the other");
  imp.setTarget(cow);h.assertTrue(imp.getTarget()==cow,"other targets still work");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void summoningDrainsVisAndAddsFlux(GameTestHelper h){
  var p=player(h);var w=h.getLevel();var symbol=spawn(h,GoetiaEntities.SYMBOLS.get(0).get(),3,3);var at=symbol.blockPosition();
  AuraHelper.addVis(w,at,50);float vis=AuraHelper.getVis(w,at),flux=AuraHelper.getFlux(w,at);
  GoetiaHooks.activated.run(p,symbol,10);
  h.assertTrue(AuraHelper.getVis(w,at)<vis-4.5f,"summoning drains vis, before "+vis+" after "+AuraHelper.getVis(w,at));
  h.assertTrue(AuraHelper.getFlux(w,at)>flux+2f,"summoning adds flux");
  float f2=AuraHelper.getFlux(w,at);GoetiaHooks.forged.accept(symbol);
  h.assertTrue(AuraHelper.getFlux(w,at)>f2+1.5f,"the forge adds flux");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void impurityGivesWarpAndPurityWards(GameTestHelper h){
  var p=player(h);int before=WarpHelper.getWarp(p).get(WarpType.NORMAL);
  GoetiaPlayer.set(p,"impurity",5);GoetiaPlayer.set(p,"impurity",25);
  h.assertTrue(WarpHelper.getWarp(p).get(WarpType.NORMAL)==before+2,"crossing two impurity steps gives 2 warp");
  GoetiaPlayer.set(p,"purity",3);
  var ward=p.getEffect(TTMobEffects.WARP_WARD);h.assertTrue(ward!=null&&ward.getDuration()>=290,"purity gives warp ward");
  var q=player(h);GoetiaHooks.inHolyWater.accept(q);
  var ward2=q.getEffect(TTMobEffects.WARP_WARD);h.assertTrue(ward2!=null&&ward2.getDuration()>=190,"holy water gives warp ward");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void sealBindsWeakDaemons(GameTestHelper h){
  h.assertTrue(GoetiaThaum.TRAP.isBound()&&GoetiaThaum.TRAP_SEAL.get()!=null,"the seal is registered");
  var d=daemon(h,0,3,3);
  h.assertTrue(!DevilsTrapSeal.bindable(d),"a healthy daemon is not bindable");
  d.setHealth(d.getMaxHealth()*0.25f);h.assertTrue(DevilsTrapSeal.bindable(d),"a weakened daemon is bindable");
  d.trap();h.assertTrue(!DevilsTrapSeal.bindable(d),"a trapped daemon is not bound twice");
  h.succeed();}

 @GameTest(template="port_empty9",timeoutTicks=80)
 public static void wandPartsAndFocusSpells(GameTestHelper h){
  h.assertTrue(new ItemStack(GoetiaThaum.WAND_CAP.get()).is(TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath("thaumaturge","wand_caps"))),"cap is tagged");
  h.assertTrue(new ItemStack(GoetiaThaum.WAND_ROD.get()).is(TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath("thaumaturge","wand_rods"))),"rod is tagged");
  var parts=h.getLevel().registryAccess().lookupOrThrow(SpellPart.REGISTRY_KEY).listElements().filter(e->e.key().location().getNamespace().equals("goetia")).toList();
  h.assertTrue(parts.size()==13,"13 Goetia spell parts, got "+parts.size());
  for(var e:parts)h.assertTrue(e.value().behavior() instanceof GoetiaFocusSpell s&&GoetiaFocusSpell.find(s.spell())!=null,"spell part "+e.key().location()+" names a Goetia spell");
  h.succeed();}
 private GoetiaThaumTests(){}
}
