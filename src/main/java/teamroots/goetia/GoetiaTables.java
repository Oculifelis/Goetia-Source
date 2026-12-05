package teamroots.goetia;
import com.google.gson.JsonObject;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import teamroots.goetia.recipes.DemonForgeRecipe;
import teamroots.goetia.recipes.DemonForgeRecipeManager;
/** Data pack tables: symbol costs and summons, daemon values, Demon Forge recipes. Defaults are the original numbers. */
public final class GoetiaTables {
 public static final String[] DAEMONS={"imp","fiend","demon"};
 public static final String[] SYMBOLS={"symbol_imp","symbol_fiend","symbol_demon","symbol_devils_trap","symbol_forge","symbol_open_soul"};
 private static final int[] COST={5,9,13,3,11,23};
 private static final int[][] DAEMON={{6,5,3,3,1},{10,7,5,4,2},{22,11,11,6,4}};
 public static final TagKey<EntityType<?>> DEMON_TAG=TagKey.create(Registries.ENTITY_TYPE,id("demons"));
 public static final ResourceKey<DamageType> HOLY=ResourceKey.create(Registries.DAMAGE_TYPE,id("holy"));
 public static final ResourceKey<DamageType> INFERNAL=ResourceKey.create(Registries.DAMAGE_TYPE,id("infernal"));
 public static DataTable<JsonObject> symbols,daemons,forge;
 public static void init(){
  symbols=DataTables.registerJson(id("symbols"),"goetia/symbols").synced();
  daemons=DataTables.registerJson(id("daemons"),"goetia/daemons");
  forge=DataTables.registerJson(id("forge_recipes"),"goetia/forge_recipes").onLoad(GoetiaTables::rebuildForge);
  // On a fresh server the table loads before item components are bound; build the recipes again once it has started.
  net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e)->rebuildForge(forge));
  net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TagsUpdatedEvent e)->rebuildForge(forge));
 }
 static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("goetia",path);}
 private static int num(JsonObject o,String key,int fallback){return o!=null&&o.has(key)?o.get(key).getAsInt():fallback;}
 public static int cost(int kind){return num(symbols==null?null:symbols.raw("goetia:"+SYMBOLS[kind]),"cost",COST[kind]);}
 public static EntityType<?> summon(int kind){var o=symbols==null?null:symbols.raw("goetia:"+SYMBOLS[kind]);if(o!=null&&o.has("summons")){var t=entity(o.get("summons").getAsString());if(t!=null)return t;}return GoetiaEntities.DEMONS.get(Math.min(kind,2)).get();}
 private static int daemonIndex(EntityType<?> type){var key=BuiltInRegistries.ENTITY_TYPE.getKey(type);if(key!=null&&key.getNamespace().equals("goetia"))for(int i=0;i<3;i++)if(DAEMONS[i].equals(key.getPath()))return i;return -1;}
 private static JsonObject daemon(EntityType<?> type){var key=BuiltInRegistries.ENTITY_TYPE.getKey(type);return daemons==null||key==null?null:daemons.raw(key.toString());}
 private static int field(Entity e,int col,String key,int fallback){int i=daemonIndex(e.getType());return num(daemon(e.getType()),key,i>=0?DAEMON[i][col]:fallback);}
 private static int size(Entity e){return e instanceof LivingEntity l?Math.max(1,(int)(l.getMaxHealth()/4)):1;}
 /** Forge and Open Soul worth of one daemon. */
 public static int value(Entity e,RandomSource r){int base=field(e,0,"value",size(e)),spread=field(e,1,"value_random",Math.max(1,size(e)/2));return base+(spread>0?r.nextInt(spread):0);}
 /** Impurity a player gains for summoning or killing this daemon. */
 public static int impurity(EntityType<?> type,RandomSource r){int i=daemonIndex(type);var o=daemon(type);int base=num(o,"impurity",i>=0?DAEMON[i][2]:3),spread=num(o,"impurity_random",i>=0?DAEMON[i][3]:3);return base+(spread>0?r.nextInt(spread):0);}
 public static float openSoulHealth(Entity e){return field(e,4,"open_soul_health",Math.max(1,size(e)/6));}
 public static boolean isDaemon(Entity e){return e.getType().builtInRegistryHolder().is(DEMON_TAG);}
 public static DamageSource holy(Level level,Entity attacker){return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(HOLY),attacker);}
 public static DamageSource infernal(Level level,Entity attacker){return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(INFERNAL),attacker);}
 /** Mirrors purity and impurity onto the Fundamentum alignment axes of the same name. GoetiaPlayer stays the source. */
 public static void mirror(Player p,String key,int value){if((key.equals("purity")||key.equals("impurity"))&&p instanceof ServerPlayer sp){var axis=com.fundamentum.port.FId.of("goetia",key);int before=(int)com.fundamentum.faction.Factions.alignment(sp,axis);com.fundamentum.faction.Factions.setAlignment(sp,axis,value);GoetiaHooks.aligned.run(sp,key,before,value);}}
 private static void rebuildForge(DataTable<JsonObject> table){
  try{buildForge(table);}catch(RuntimeException e){DemonForgeRecipeManager.recipes.clear();}
 }
 private static void buildForge(DataTable<JsonObject> table){
  DemonForgeRecipeManager.recipes.clear();
  for(var o:table.rawEntries().values()){
   var in=item(o.get("input").getAsString());var out=item(o.get("output").getAsString());
   if(in==null||out==null)continue;
   DemonForgeRecipeManager.instance.addDemonForgeRecipe(in,new DemonForgeRecipe(new ItemStack(out,num(o,"count",1)),num(o,"cost",45)));
  }
 }
 private static EntityType<?> entity(String s){var key=ResourceLocation.parse(s);return BuiltInRegistries.ENTITY_TYPE.containsKey(key)?BuiltInRegistries.ENTITY_TYPE.get(key):null;}
 private static net.minecraft.world.item.Item item(String s){var key=ResourceLocation.parse(s);return BuiltInRegistries.ITEM.containsKey(key)?BuiltInRegistries.ITEM.get(key):null;}
 private GoetiaTables(){}
}
