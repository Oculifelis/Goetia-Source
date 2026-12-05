package teamroots.goetia;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
/** Extension points for compatibility code. Every hook does nothing until another mod's compat sets it. */
public final class GoetiaHooks {
 public interface SymbolUse{void run(Player p,GoetiaSymbol symbol,int value);}
 public interface ForgeBonus{int bonus(GoetiaSymbol symbol,int missing);}
 public interface Aligned{void run(Player p,String axis,int before,int after);}
 /** A symbol was activated; value is the experience level cost. */
 public static SymbolUse activated=(p,s,v)->{};
 /** Open Soul consumed daemons worth value. */
 public static SymbolUse openSoul=(p,s,v)->{};
 /** Extra worth for a Demon Forge recipe that is short by missing. */
 public static ForgeBonus forgeBonus=(s,m)->0;
 public static java.util.function.Consumer<GoetiaSymbol> forged=s->{};
 public static java.util.function.BiConsumer<Player,String> learned=(p,k)->{};
 public static Aligned aligned=(p,a,b,c)->{};
 public static java.util.function.Consumer<Entity> inHolyWater=e->{};
 /** Reach of the held Holy Cross burning aura, in blocks. */
 public static java.util.function.ToDoubleFunction<Player> crossReach=p->5;
 private GoetiaHooks(){}
}
