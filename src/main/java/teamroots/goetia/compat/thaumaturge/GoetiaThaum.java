package teamroots.goetia.compat.thaumaturge;
import java.util.List;
import java.util.Map;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.capability.KnowledgeAccess;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealType;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPartKind;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.content.golem.ItemSealPlacer;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandCap;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandRod;
import com.leclowndu93150.thaumaturge.content.wands.WandRodPrimalOnUpdate;
import com.leclowndu93150.thaumaturge.registry.TTGolemTraits;
import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import teamroots.goetia.GoetiaHooks;
import teamroots.goetia.GoetiaSymbol;
import teamroots.goetia.GoetiaTables;
/** Thaumaturge support. Loaded only when Thaumaturge is present; every number comes from the goetia:thaumaturge table. */
public final class GoetiaThaum {
 public static final String NS="goetia";
 public static final DeferredRegister<WandCap> CAPS=DeferredRegister.create(WandCap.REGISTRY_KEY,NS);
 public static final DeferredRegister<WandRod> RODS=DeferredRegister.create(WandRod.REGISTRY_KEY,NS);
 public static final DeferredRegister<SealType> SEALS=DeferredRegister.create(SealType.REGISTRY_KEY,NS);
 public static final DeferredRegister<SpellBehaviorType<?>> BEHAVIORS=DeferredRegister.create(SpellBehaviorType.REGISTRY_KEY,NS);
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(NS);
 public static final DeferredHolder<WandCap,WandCap> CAP_DEMON_HORN=CAPS.register("demon_horn",()->new WandCap(0.95F,List.of(TTAspects.IGNIS,TTAspects.PERDITIO),0.8F,5,id("textures/models/wand_cap_demon_horn.png")));
 public static final DeferredHolder<WandRod,WandRod> ROD_DEMON_HIDE=RODS.register("demon_hide",()->new WandRod(60,5,id("textures/models/wand_rod_demon_hide.png"),new WandRodPrimalOnUpdate(TTAspects.IGNIS),false,false,false,id("demon_wand_parts")));
 public static final DeferredItem<ItemWandCap> WAND_CAP=ITEMS.registerItem("wand_cap_demon_horn",p->new ItemWandCap(p,CAP_DEMON_HORN));
 public static final DeferredItem<ItemWandRod> WAND_ROD=ITEMS.registerItem("wand_rod_demon_hide",p->new ItemWandRod(p,ROD_DEMON_HIDE));
 public static final DeferredItem<ItemSealPlacer> TRAP_SEAL=ITEMS.registerItem("devils_trap_seal",p->new ItemSealPlacer(id("devils_trap"),p.rarity(Rarity.UNCOMMON)));
 public static final DeferredHolder<SealType,SealType> TRAP=SEALS.register("devils_trap",()->SealType.builder(DevilsTrapSeal::new).area().requires(TTGolemTraits.FIGHTER,TTGolemTraits.SMART).placer(TRAP_SEAL).icon(id("item/devils_trap_seal")).build());
 public static final DeferredHolder<SpellBehaviorType<?>,SpellBehaviorType<GoetiaFocusSpell>> SPELL=BEHAVIORS.register("goetia_spell",()->new SpellBehaviorType<>(SpellPartKind.EFFECT,GoetiaFocusSpell.CODEC));
 public static final TagKey<EntityType<?>> CULT=TagKey.create(Registries.ENTITY_TYPE,id("crimson_cult"));
 /** Research entries a lost note's knowledge key completes. */
 public static final Map<String,String> NOTE_RESEARCH=Map.of("impSymbol","imp_symbol","fiendSymbol","fiend_symbol","demonSymbol","demon_symbol","devilsTrap","devils_trap","forgeSymbol","forge_symbol","openSoulSymbol","open_soul_symbol");
 public static DataTable<JsonObject> table;
 public static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath(NS,path);}
 public static void init(IEventBus bus){
  CAPS.register(bus);RODS.register(bus);SEALS.register(bus);BEHAVIORS.register(bus);ITEMS.register(bus);
  table=DataTables.registerJson(id("thaumaturge"),"goetia/thaumaturge").synced();
  bus.addListener(GoetiaThaum::tab);
  NeoForge.EVENT_BUS.addListener(GoetiaThaum::allies);
  GoetiaInfusions.init(bus);
  GoetiaHooks.activated=GoetiaThaum::activated;
  GoetiaHooks.openSoul=(p,s,v)->flux(s,v*rate("open_soul_flux_per_value",0.2));
  GoetiaHooks.forged=s->flux(s,rate("forge_flux",2));
  GoetiaHooks.forgeBonus=GoetiaThaum::essentia;
  GoetiaHooks.learned=GoetiaThaum::learned;
  GoetiaHooks.aligned=GoetiaThaum::aligned;
  GoetiaHooks.inHolyWater=e->{if(e instanceof Player p)ward(p,(int)rate("holy_water_ward_ticks",200));};
 }
 /** A number from rates.json, or the shipped default. */
 public static double rate(String key,double fallback){var o=table==null?null:table.raw("goetia:rates");return o!=null&&o.has(key)?o.get(key).getAsDouble():fallback;}
 /** A number from infusions.json for one weapon, or the shipped default. */
 public static double infusion(String weapon,String key,double fallback){var o=table==null?null:table.raw("goetia:infusions");if(o==null||!o.has(weapon))return fallback;var w=o.getAsJsonObject(weapon);return w.has(key)?w.get(key).getAsDouble():fallback;}
 private static void tab(BuildCreativeModeTabContentsEvent event){if(event.getTabKey().equals(ResourceKey.create(Registries.CREATIVE_MODE_TAB,id("main")))){event.accept(WAND_CAP.get());event.accept(WAND_ROD.get());event.accept(TRAP_SEAL.get());}}
 private static void activated(Player p,GoetiaSymbol s,int levels){
  if(s.kind>2||s.level().isClientSide())return;
  float vis=(float)(levels*rate("summon_vis_per_level",0.5));
  AuraHelper.drainVis(s.level(),s.blockPosition(),vis,false);
  flux(s,levels*rate("summon_flux_per_level",0.25));
 }
 private static void flux(Entity at,double amount){if(amount>0&&!at.level().isClientSide())AuraHelper.addFlux(at.level(),at.blockPosition(),(float)amount);}
 /** Essentia in jars and tubes beside the forge symbol pays part of a recipe. All or nothing: it pays only when it covers the whole shortfall. */
 static int essentia(GoetiaSymbol s,int missing){
  Level level=s.level();if(level.isClientSide()||missing<=0)return 0;
  double worth=rate("essentia_value_per_point",1);int cap=(int)rate("essentia_max_value",20);
  if(worth<=0||missing>cap)return 0;
  int need=(int)Math.ceil(missing/worth),found=0;
  var sources=new java.util.ArrayList<Object[]>();
  BlockPos centre=s.blockPosition();
  for(BlockPos pos:BlockPos.betweenClosed(centre.offset(-2,-1,-2),centre.offset(2,1,2))){
   for(Direction d:Direction.values()){
    var t=com.leclowndu93150.thaumaturge.api.essentia.EssentiaAccess.transport(level,pos.immutable(),d);
    if(t==null||!t.canOutputTo(d))continue;
    var type=t.getEssentiaType(d);int amount=t.getEssentiaAmount(d);
    if(type==null||amount<=0)continue;
    sources.add(new Object[]{t,type,d,amount});found+=amount;break;
   }
   if(found>=need)break;
  }
  if(found<need)return 0;
  int left=need;
  for(var src:sources){if(left<=0)break;var t=(com.leclowndu93150.thaumaturge.api.essentia.IEssentiaTransport)src[0];
   @SuppressWarnings("unchecked") var type=(net.minecraft.core.Holder<com.leclowndu93150.thaumaturge.api.aspect.IAspect>)src[1];
   left-=t.takeEssentia(type,Math.min(left,(int)src[3]),(Direction)src[2]);}
  return left<=0?missing:0;
 }
 private static void learned(Player p,String key){
  if(!(p instanceof ServerPlayer sp))return;
  ResearchManager.complete(sp,id("goetia"));
  var entry=NOTE_RESEARCH.get(key);if(entry!=null)ResearchManager.complete(sp,id(entry));
 }
 /** True when the player has finished a Goetia research entry. */
 public static boolean knows(Player p,String entry){return KnowledgeAccess.of(p).isResearchComplete(id(entry));}
 private static void aligned(Player p,String axis,int before,int after){
  if(!(p instanceof ServerPlayer sp))return;
  if(axis.equals("impurity")){int step=Math.max(1,(int)rate("impurity_per_warp",10));int gained=after/step-before/step;if(gained>0)WarpHelper.addWarp(sp,gained,WarpType.NORMAL);}
  else if(axis.equals("purity")&&after>before)ward(p,(int)((after-before)*rate("purity_ward_ticks_per_point",100)));
 }
 static void ward(Player p,int ticks){if(ticks<=0||p.level().isClientSide())return;var have=p.getEffect(TTMobEffects.WARP_WARD);int keep=have==null?0:have.getDuration();p.addEffect(new MobEffectInstance(TTMobEffects.WARP_WARD,Math.max(keep,ticks),0,true,false,true));}
 private static void allies(LivingChangeTargetEvent event){
  LivingEntity from=event.getEntity(),to=event.getNewAboutToBeSetTarget();if(to==null)return;
  boolean fromCult=from.getType().builtInRegistryHolder().is(CULT),toCult=to.getType().builtInRegistryHolder().is(CULT);
  if((fromCult&&GoetiaTables.isDaemon(to))||(GoetiaTables.isDaemon(from)&&toCult))event.setCanceled(true);
 }
 /** Whether cultists and daemons leave each other alone. Used by tests. */
 public static boolean allied(Entity a,Entity b){boolean ac=a.getType().builtInRegistryHolder().is(CULT),bc=b.getType().builtInRegistryHolder().is(CULT);return (ac&&GoetiaTables.isDaemon(b))||(GoetiaTables.isDaemon(a)&&bc);}
 private GoetiaThaum(){}
}
