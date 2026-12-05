package teamroots.goetia.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import teamroots.goetia.GoetiaConfig;
/** Drag the alignment icon to a new spot; Reset puts it back by the hotbar, Esc or Done saves and returns to the parent screen if any. */
public final class AlignmentHudScreen extends Screen {
 private final Screen parent;private boolean dragging;private int grabX,grabY;
 public AlignmentHudScreen(){this(null);}
 public AlignmentHudScreen(Screen parent){super(Component.translatable("key.goetia.move_alignment_icon"));this.parent=parent;}
 @Override protected void init(){addRenderableWidget(Button.builder(Component.translatable("goetia.hud_editor.reset"),b->{GoetiaConfig.OFFSET_X.set(0);GoetiaConfig.OFFSET_Y.set(0);}).bounds(width/2-82,height/2-10,80,20).build());addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(width/2+2,height/2-10,80,20).build());}
 @Override public boolean isPauseScreen(){return false;}
 private boolean over(double mx,double my){int x=GoetiaClient.iconX(width),y=GoetiaClient.iconY(height);return mx>=x&&my>=y&&mx<x+20&&my<y+20;}
 private void moveTo(double left,double top){int x=Math.max(0,Math.min(width-20,(int)Math.round(left))),y=Math.max(0,Math.min(height-20,(int)Math.round(top)));GoetiaConfig.OFFSET_X.set(Math.max(-2000,Math.min(2000,x-(width/2-144))));GoetiaConfig.OFFSET_Y.set(Math.max(-2000,Math.min(2000,y-(height-21))));}
 @Override public boolean mouseClicked(MouseButtonEvent event,boolean doubleClick){if(super.mouseClicked(event,doubleClick))return true;if(event.button()!=0||!over(event.x(),event.y()))return false;dragging=true;grabX=(int)event.x()-GoetiaClient.iconX(width);grabY=(int)event.y()-GoetiaClient.iconY(height);return true;}
 @Override public boolean mouseDragged(MouseButtonEvent event,double dx,double dy){if(dragging){moveTo(event.x()-grabX,event.y()-grabY);return true;}return super.mouseDragged(event,dx,dy);}
 @Override public boolean mouseReleased(MouseButtonEvent event){dragging=false;return super.mouseReleased(event);}
 @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float a){g.fill(0,0,width,height,minecraft.level==null?0xFF202020:0x80000000);if(minecraft.player==null)g.fill(width/2-91,height-22,width/2+91,height,0x30FFFFFF);}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float a){super.extractRenderState(g,mx,my,a);g.centeredText(font,Component.translatable("goetia.hud_editor.hint"),width/2,height/2-24,0xFFFFFFFF);int x=GoetiaClient.iconX(width),y=GoetiaClient.iconY(height);g.fill(x-1,y-1,x+21,y+21,dragging||over(mx,my)?0x60FFFFFF:0x30FFFFFF);if(minecraft.player==null)GoetiaClient.drawIcon(g,x,y);else GoetiaClient.drawAlignment(g,x,y);}
 @Override public void onClose(){GoetiaConfig.SPEC.save();if(parent!=null)minecraft.gui.setScreen(parent);else super.onClose();}
}
