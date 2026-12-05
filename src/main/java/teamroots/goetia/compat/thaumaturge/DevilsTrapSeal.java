package teamroots.goetia.compat.thaumaturge;
import com.leclowndu93150.thaumaturge.api.golems.GolemHelper;
import com.leclowndu93150.thaumaturge.api.golems.IGolemAPI;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealBehavior;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealEntity;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealArea;
import com.leclowndu93150.thaumaturge.api.golems.tasks.Task;
import net.minecraft.server.level.ServerLevel;
import teamroots.goetia.GoetiaDemon;
/** Golems at this seal bind weakened daemons in its area, as a Devil's Trap symbol does. */
public final class DevilsTrapSeal implements ISealBehavior {
 private int delay;
 /** A daemon the seal may bind: alive, free, at or under the trap health share. */
 public static boolean bindable(GoetiaDemon d){return d.isAlive()&&!d.trapped()&&d.getHealth()<=d.getMaxHealth()*GoetiaThaum.rate("seal_trap_health_share",0.3);}
 @Override public void tick(ServerLevel level,ISealEntity seal){
  if(++delay%20!=0)return;
  for(GoetiaDemon d:level.getEntitiesOfClass(GoetiaDemon.class,SealArea.bounds(seal))){
   if(!bindable(d))continue;
   Task task=Task.onEntity(seal.pos(),d);task.setPriority(seal.priority());task.setLife(30);
   GolemHelper.addGolemTask(level,task);
  }
 }
 @Override public void onTaskStarted(ServerLevel level,ISealEntity seal,IGolemAPI golem,Task task){
  if(task.entity() instanceof GoetiaDemon d&&bindable(d))d.trap();
  task.end();
 }
 @Override public boolean completeTask(ServerLevel level,ISealEntity seal,IGolemAPI golem,Task task){return true;}
 @Override public boolean canPerform(ISealEntity seal,IGolemAPI golem,Task task){return true;}
}
