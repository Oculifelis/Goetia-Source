package teamroots.goetia.compat.thaumaturge;
import com.fundamentum.trait.Traits;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import teamroots.goetia.GoetiaContent;
import teamroots.goetia.GoetiaHooks;
import teamroots.goetia.GoetiaItem;
import teamroots.goetia.GoetiaTables;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
/** Infusion upgrades for the four Goetia weapons. An infused weapon carries custom data goetia_infused. Numbers live in data/goetia/goetia/thaumaturge/infusions.json. */
public final class GoetiaInfusions {
 public static final String BLADE="abyssal_blade",SPEAR="demon_horn_spear",KNIFE="blood_knife",CROSS="holy_cross";
 public static final String MARK="goetia_infused";
 public static boolean infused(ItemStack stack){return !stack.isEmpty()&&GoetiaItem.tag(stack).getIntOr(MARK,0)>0;}
 public static boolean infused(ItemStack stack,String weapon){return GoetiaContent.is(stack,weapon)&&infused(stack);}
 public static void mark(ItemStack stack){GoetiaItem.edit(stack,d->d.putInt(MARK,1));stack.set(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE,true);}
 static double v(String weapon,String key,double fallback){return GoetiaThaum.infusion(weapon,key,fallback);}
 static void init(IEventBus bus){
  NeoForge.EVENT_BUS.addListener(GoetiaInfusions::incoming);
  NeoForge.EVENT_BUS.addListener(GoetiaInfusions::dealt);
  NeoForge.EVENT_BUS.addListener(GoetiaInfusions::death);
  NeoForge.EVENT_BUS.addListener(GoetiaInfusions::attributes);
  NeoForge.EVENT_BUS.addListener(GoetiaInfusions::tick);
  NeoForge.EVENT_BUS.addListener(GoetiaInfusions::tooltip);
  var base=GoetiaHooks.crossReach;
  GoetiaHooks.crossReach=p->{double r=base.applyAsDouble(p);return heldCross(p)?r*v(CROSS,"reach_multiplier",2):r;};
 }
 static boolean heldCross(Player p){return infused(p.getMainHandItem(),CROSS)||infused(p.getOffhandItem(),CROSS);}
 private static ItemStack weapon(LivingIncomingDamageEvent e){return e.getSource().getEntity() instanceof LivingEntity a&&e.getSource().getDirectEntity()==a?a.getMainHandItem():ItemStack.EMPTY;}
 private static void incoming(LivingIncomingDamageEvent e){
  ItemStack held=weapon(e);if(!infused(held))return;LivingEntity target=e.getEntity();
  if(GoetiaContent.is(held,SPEAR)){
   // The horn already ignores base_armour_pierce of armour through its trait; this scales the armour that is left so the total reaches armour_ignored.
   double total=v(SPEAR,"armour_ignored",0.5),base=v(SPEAR,"base_armour_pierce",0.25);
   float keep=(float)Math.max(0,(1-total)/Math.max(0.01,1-base));
   e.addReductionModifier(DamageContainer.Reduction.ARMOR,(c,r)->r*keep);
  }else if(GoetiaContent.is(held,CROSS)&&GoetiaTables.isDaemon(target)){
   e.setAmount(e.getAmount()+(float)(v(CROSS,"daemon_bonus",6)-v(CROSS,"base_daemon_bonus",3)));
  }else if(GoetiaContent.is(held,BLADE)&&target.isOnFire()){
   e.setAmount(e.getAmount()+(float)v(BLADE,"burning_bonus",2));
  }
 }
 private static void dealt(LivingDamageEvent.Post e){
  if(!(e.getSource().getEntity() instanceof LivingEntity a)||e.getSource().getDirectEntity()!=a||a.level().isClientSide())return;
  ItemStack held=a.getMainHandItem();if(!infused(held))return;LivingEntity target=e.getEntity();float dealt=e.getHealthDamage();
  if(GoetiaContent.is(held,KNIFE)){
   double extra=v(KNIFE,"heal_share",0.35)-v(KNIFE,"base_heal_share",0.2);
   if(extra>0&&dealt>0)a.heal((float)(dealt*extra));
   int ticks=(int)v(KNIFE,"bleed_ticks",60);
   if(ticks>0&&target.isAlive())target.addEffect(new MobEffectInstance(Traits.BLEED,ticks,0),a);
  }else if(GoetiaContent.is(held,BLADE)){
   int seconds=(int)v(BLADE,"burn_seconds",6);
   if(seconds>0&&target.isAlive())target.igniteForSeconds(seconds);
  }
 }
 private static void death(LivingDeathEvent e){
  if(!(e.getSource().getEntity() instanceof LivingEntity a)||a.level().isClientSide()||!infused(a.getMainHandItem(),BLADE))return;
  float vis=(float)v(BLADE,"kill_vis",2);if(vis>0)AuraHelper.addVis(a.level(),e.getEntity().blockPosition(),vis);
 }
 private static void attributes(ItemAttributeModifierEvent e){
  if(!infused(e.getItemStack(),SPEAR))return;
  double reach=v(SPEAR,"reach",1);
  if(reach!=0)e.addModifier(Attributes.ENTITY_INTERACTION_RANGE,new AttributeModifier(GoetiaThaum.id("infused_spear_reach"),reach,AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND);
 }
 private static void tick(PlayerTickEvent.Post e){
  Player p=e.getEntity();if(p.level().isClientSide()||p.tickCount%20!=0||!heldCross(p))return;
  GoetiaThaum.ward(p,(int)v(CROSS,"ward_ticks",40));
 }
 private static void tooltip(ItemTooltipEvent e){
  ItemStack s=e.getItemStack();if(!infused(s))return;
  for(String w:new String[]{BLADE,SPEAR,KNIFE,CROSS})if(GoetiaContent.is(s,w)){
   e.getToolTip().add(Component.translatable("tooltip.goetia.infused.a."+w).withStyle(ChatFormatting.GOLD));
   e.getToolTip().add(Component.translatable("tooltip.goetia.infused.b."+w).withStyle(ChatFormatting.GOLD));
  }
 }
 private GoetiaInfusions(){}
}
