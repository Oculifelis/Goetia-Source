package teamroots.goetia.compat.thaumaturge;
import java.util.List;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Player;
import teamroots.goetia.GoetiaSpells;
/** A Goetia spell as a focus effect. The caster still needs the alignment and the purity or impurity the spell asks for. */
public record GoetiaFocusSpell(String spell) implements SpellBehavior {
 public static final MapCodec<GoetiaFocusSpell> CODEC=RecordCodecBuilder.mapCodec(i->i.group(Codec.STRING.fieldOf("spell").forGetter(GoetiaFocusSpell::spell)).apply(i,GoetiaFocusSpell::new));
 @Override public SpellBehaviorType<?> type(){return GoetiaThaum.SPELL.get();}
 @Override public void execute(CastContext ctx,List<SpellTarget> targets){
  if(ctx.caster() instanceof Player p){var s=find(spell);if(s!=null&&GoetiaSpells.eligible(p,s))GoetiaSpells.apply(p,s,ctx.level());}
  ctx.proceed(targets);
 }
 public static GoetiaSpells.Spell find(String name){for(var s:GoetiaSpells.ALL)if(s.name().equals(name))return s;return null;}
}
