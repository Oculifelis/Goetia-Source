package teamroots.goetia.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
/** Config screen from the Mods list: opens the alignment icon editor. */
public final class GoetiaSettingsScreen extends Screen {
 private final Screen parent;
 public GoetiaSettingsScreen(Screen parent){super(Component.translatable("goetia.settings.title"));this.parent=parent;}
 @Override protected void init(){addRenderableWidget(Button.builder(Component.translatable("goetia.settings.move_icon"),b->minecraft.gui.setScreen(new AlignmentHudScreen(this))).bounds(width/2-100,height/2-24,200,20).build());addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(width/2-100,height/2+4,200,20).build());}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float a){super.extractRenderState(g,mx,my,a);g.centeredText(font,title,width/2,height/2-44,0xFFFFFFFF);}
 @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
