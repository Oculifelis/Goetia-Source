package teamroots.goetia;
import net.minecraftforge.common.ForgeConfigSpec;
public final class GoetiaConfig {
 public static final ForgeConfigSpec SPEC;
 public static final ForgeConfigSpec.IntValue THRESHOLD,OFFSET_X,OFFSET_Y;
 public static final ForgeConfigSpec.BooleanValue ALIGNMENT_MODELS;
 static { var b=new ForgeConfigSpec.Builder();THRESHOLD=b.defineInRange("alignmentThreshold",1000,0,Integer.MAX_VALUE);OFFSET_X=b.defineInRange("alignmentIconAdjustX",0,-2000,2000);OFFSET_Y=b.defineInRange("alignmentIconAdjustY",0,-2000,2000);ALIGNMENT_MODELS=b.define("alignmentModels",true);SPEC=b.build(); }
 private GoetiaConfig(){}
}
