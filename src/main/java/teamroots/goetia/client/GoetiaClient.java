package teamroots.goetia.client;
import java.util.List;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.renderstate.*;
import teamroots.goetia.*;
@EventBusSubscriber(modid="goetia",value=Dist.CLIENT)
@net.neoforged.fml.common.Mod(value="goetia",dist=Dist.CLIENT)
public final class GoetiaClient {
 public GoetiaClient(net.neoforged.fml.ModContainer container){container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,(mod,parent)->new GoetiaSettingsScreen(parent));}
 @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->{Goetia.tickVisual=GoetiaEffects::tick;Goetia.ritualVisual=GoetiaEffects::ritual;Goetia.attackVisual=GoetiaEffects::attack;Goetia.openScreen=(kind,hand)->Minecraft.getInstance().gui.setScreen(new GoetiaScreen(kind,hand));});}
 @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){for(int i=0;i<3;i++){int kind=i;e.registerEntityRenderer(GoetiaEntities.DEMONS.get(i).get(),c->new GoetiaDemonRenderer(c,kind));}for(var h:GoetiaEntities.SYMBOLS)e.registerEntityRenderer(h.get(),GoetiaSymbolRenderer::new);e.registerEntityRenderer(GoetiaEntities.BLOOD.get(),net.minecraft.client.renderer.entity.NoopRenderer::new);}
 @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){for(var skin:e.getSkins()){var renderer=e.getPlayerRenderer(skin);renderer.addLayer(new GoetiaPlayerLayer(renderer));}}
 @SubscribeEvent public static void states(RegisterRenderStateModifiersEvent e){e.registerAvatarEntityModifier(new AvatarRenderStateModifier(){@Override public <T extends Avatar & ClientAvatarEntity> void accept(T avatar,AvatarRenderState state){state.setRenderData(GoetiaPlayerLayer.ALIGNMENT_KEY,avatar instanceof Player p?GoetiaPlayer.alignment(p):GoetiaPlayer.Alignment.HUMAN);}});}
 @SubscribeEvent public static void pipelines(RegisterRenderPipelinesEvent e){e.registerPipeline(GoetiaPlayerLayer.AURA_PIPELINE);}
 @SubscribeEvent public static void fluid(RegisterFluidModelsEvent e){e.register(new FluidModel.Unbaked(new Material(Identifier.fromNamespaceAndPath("goetia","fluid/holy_still"),true),new Material(Identifier.fromNamespaceAndPath("goetia","fluid/holy_flowing"),true),null,FluidTintSources.constant(0xFFFFFFFF)),GoetiaFluids.SOURCE.get(),GoetiaFluids.FLOWING.get());}
 @SubscribeEvent public static void items(RegisterColorHandlersEvent.ItemTintSources e){e.register(Identifier.fromNamespaceAndPath("goetia","blood"),GoetiaBloodTint.CODEC);}
 @SubscribeEvent public static void blocks(RegisterColorHandlersEvent.BlockTintSources e){e.register(List.of(new BlockTintSource(){@Override public int color(BlockState state){return 0xFF000000;}@Override public int colorInWorld(BlockState state,BlockAndTintGetter level,BlockPos pos){return 0xFF000000|(level.getBlockEntity(pos) instanceof GoetiaBlockData d?d.color:0);}}),GoetiaContent.block("full_bowl"),GoetiaContent.block("empty_bowl"));}
 public static final KeyMapping.Category KEYS=new KeyMapping.Category(Identifier.fromNamespaceAndPath("goetia","goetia"));
 public static final KeyMapping MOVE_ICON=new KeyMapping("key.goetia.move_alignment_icon",InputConstants.Type.KEYBOARD,InputConstants.UNKNOWN.getValue(),KEYS);static boolean openEditor;
 @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.registerCategory(KEYS);e.register(MOVE_ICON);}
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();while(MOVE_ICON.consumeClick())openEditor=true;if(openEditor){openEditor=false;if(mc.player!=null&&mc.gui.screen()==null)mc.gui.setScreen(new AlignmentHudScreen());}}
 @SubscribeEvent public static void commands(RegisterClientCommandsEvent e){e.getDispatcher().register(net.minecraft.commands.Commands.literal("goetiahud").executes(c->{openEditor=true;return 1;}));}
 /** Icon with no player data, for the editor outside a world. */
 public static void drawIcon(GuiGraphicsExtractor g,int x,int y){g.blit(RenderPipelines.GUI_TEXTURED,Identifier.fromNamespaceAndPath("goetia","textures/gui/gui_overlay.png"),x,y,21,0,20,20,256,256);}
 public static int iconX(int width){return width/2-144+GoetiaConfig.OFFSET_X.get();}
 public static int iconY(int height){return height-21+GoetiaConfig.OFFSET_Y.get();}
 public static void drawAlignment(GuiGraphicsExtractor g,int x,int y){var mc=Minecraft.getInstance();var p=mc.player;if(p==null)return;boolean demon=GoetiaPlayer.lean(p)==GoetiaPlayer.Alignment.DEMON;String num=Integer.toString(GoetiaPlayer.data(p).getIntOr(demon?"impurity":"purity",0));g.blit(RenderPipelines.GUI_TEXTURED,Identifier.fromNamespaceAndPath("goetia","textures/gui/gui_overlay.png"),x,y,demon?0:21,0,20,20,256,256);int color=GoetiaPlayer.data(p).getBooleanOr("locked",false)?16775680:demon?16729156:3006972;g.text(mc.font,num,x-2-mc.font.width(num),y+6,0xFF000000|color,true);}
 @SubscribeEvent public static void hud(RegisterGuiLayersEvent e){e.registerAboveAll(Identifier.fromNamespaceAndPath("goetia","alignment"),(g,delta)->drawAlignment(g,iconX(g.guiWidth()),iconY(g.guiHeight())));}
}
