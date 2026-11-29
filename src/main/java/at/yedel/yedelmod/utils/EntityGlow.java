package at.yedel.yedelmod.utils;



import at.yedel.yedelmod.config.YedelConfig;
import at.yedel.yedelmod.features.major.StrengthIndicators;
import at.yedel.yedelmod.features.major.TNTTagFeatures;
//~ if legacy 'world.entity' -> 'entity'
import net.minecraft.world.entity.Entity;



public class EntityGlow {
    public static boolean shouldGlow(Entity entity) {
        if (YedelConfig.getInstance().enabled) {
            return StrengthIndicators.getInstance().shouldGlow(entity) || TNTTagFeatures.getInstance().shouldGlow(entity);
        }
        return false;
    }
}
