package teamroots.goetia.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import teamroots.goetia.*;
@EventBusSubscriber(modid="goetia",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
@net.neoforged.fml.common.Mod(value="goetia",dist=Dist.CLIENT)
public final class GoetiaClient {
 public GoetiaClient(net.neoforged.fml.ModContainer container){container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,(mod,parent)->new GoetiaSettingsScreen(parent));}
 @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->{Goetia.tickVisual=GoetiaEffects::tick;Goetia.ritualVisual=GoetiaEffects::ritual;Goetia.attackVisual=GoetiaEffects::attack;Goetia.openScreen=(kind,hand)->Minecraft.getInstance().setScreen(new GoetiaScreen(kind,hand));for(var entry:GoetiaContent.BLOCK_MAP.entrySet())if(!entry.getKey().equals("altar"))ItemBlockRenderTypes.setRenderLayer(entry.getValue().get(),entry.getKey().contains("bowl")?RenderType.translucent():RenderType.cutout());ItemBlockRenderTypes.setRenderLayer(GoetiaFluids.SOURCE.get(),RenderType.translucent());ItemBlockRenderTypes.setRenderLayer(GoetiaFluids.FLOWING.get(),RenderType.translucent());});}
 @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){for(int i=0;i<3;i++){int kind=i;e.registerEntityRenderer(GoetiaEntities.DEMONS.get(i).get(),c->new GoetiaDemonRenderer(c,kind));}for(var h:GoetiaEntities.SYMBOLS)e.registerEntityRenderer(h.get(),GoetiaSymbolRenderer::new);e.registerEntityRenderer(GoetiaEntities.BLOOD.get(),net.minecraft.client.renderer.entity.NoopRenderer::new);}
 @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){for(var skin:e.getSkins()){var renderer=e.getSkin(skin);if(renderer instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer playerRenderer)playerRenderer.addLayer(new GoetiaPlayerLayer(playerRenderer));}}
 @SubscribeEvent public static void fluid(RegisterClientExtensionsEvent e){e.registerFluidType(new IClientFluidTypeExtensions(){public ResourceLocation getStillTexture(){return ResourceLocation.fromNamespaceAndPath("goetia","fluid/holy_still");}public ResourceLocation getFlowingTexture(){return ResourceLocation.fromNamespaceAndPath("goetia","fluid/holy_flowing");}},GoetiaFluids.TYPE.get());}
 @SubscribeEvent public static void items(RegisterColorHandlersEvent.Item e){e.register((s,t)->0xFF000000|(t==0&&GoetiaItem.tag(s).contains("color")?GoetiaItem.tag(s).getInt("color"):0xFFFFFF),GoetiaContent.item("liquid_bottle"));}
 @SubscribeEvent public static void blocks(RegisterColorHandlersEvent.Block e){e.register((state,level,pos,tint)->level!=null&&pos!=null&&tint==0&&level.getBlockEntity(pos) instanceof GoetiaBlockData d?d.color:0,GoetiaContent.block("full_bowl"),GoetiaContent.block("empty_bowl"));}
 public static final KeyMapping MOVE_ICON=new KeyMapping("key.goetia.move_alignment_icon",InputConstants.Type.KEYSYM,InputConstants.UNKNOWN.getValue(),"key.category.goetia.goetia");static boolean openEditor;
 @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(MOVE_ICON);}
 /** Icon with no player data, for the editor outside a world. */
 public static void drawIcon(GuiGraphics g,int x,int y){g.blit(ResourceLocation.fromNamespaceAndPath("goetia","textures/gui/gui_overlay.png"),x,y,21,0,20,20);}
 public static int iconX(int width){return width/2-144+GoetiaConfig.OFFSET_X.get();}
 public static int iconY(int height){return height-21+GoetiaConfig.OFFSET_Y.get();}
 public static void drawAlignment(GuiGraphics g,int x,int y){var mc=Minecraft.getInstance();var p=mc.player;if(p==null)return;boolean demon=GoetiaPlayer.lean(p)==GoetiaPlayer.Alignment.DEMON;String num=Integer.toString(GoetiaPlayer.data(p).getInt(demon?"impurity":"purity"));g.blit(ResourceLocation.fromNamespaceAndPath("goetia","textures/gui/gui_overlay.png"),x,y,demon?0:21,0,20,20);int color=GoetiaPlayer.data(p).getBoolean("locked")?16775680:demon?16729156:3006972;g.drawString(mc.font,num,x-2-mc.font.width(num),y+6,color,true);}
 @SubscribeEvent public static void hud(RegisterGuiLayersEvent e){e.registerAboveAll(ResourceLocation.fromNamespaceAndPath("goetia","alignment"),(g,delta)->drawAlignment(g,iconX(g.guiWidth()),iconY(g.guiHeight())));}
 @EventBusSubscriber(modid="goetia",value=Dist.CLIENT) public static final class Game {
  @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();while(MOVE_ICON.consumeClick())openEditor=true;if(openEditor){openEditor=false;if(mc.player!=null&&mc.screen==null)mc.setScreen(new AlignmentHudScreen());}}
  @SubscribeEvent public static void commands(RegisterClientCommandsEvent e){e.getDispatcher().register(net.minecraft.commands.Commands.literal("goetiahud").executes(c->{openEditor=true;return 1;}));}
 }
}
