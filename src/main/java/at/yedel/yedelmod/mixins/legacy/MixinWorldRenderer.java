//? legacy {
/*package at.yedel.yedelmod.mixins.legacy;



import at.yedel.yedelmod.utils.EntityGlow;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;



@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer {
    @Unique private boolean yedelmod$glowing;

    @ModifyReturnValue(method = "shouldRenderEntityOutlines", at = @At("RETURN"))
    private boolean yedelmod$skipGlobalOutlineCheck(boolean original) {
        if (yedelmod$glowing = EntityGlow.shouldGlow(null)) {
            return true;
        }
        return original;
    }

    /^*
     * shoutouts to the one and only
     *
     * rdh
     *
     * https://git.taumc.org/rdh/client/src/commit/e7dcaca5294143174f8d3c91db946b9667e882d3/src/main/java/dev/rdh/client/mixin/hypixel/bw/WorldRendererMixin.java#L19
     * (he needed his own line)
     ^/
    @ModifyExpressionValue(method = "renderEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;shouldRender(DDD)Z", ordinal = 1))
    private boolean yedelmod$glowInsteadOfPlayerCheck(boolean original, @Local(ordinal = 2) Entity entity) {
        if (yedelmod$glowing) return EntityGlow.shouldGlow(entity);
        return original;
    }
}
*///?}
