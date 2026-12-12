package com.leadcounter.mixin;

import com.leadcounter.FoxHighlight;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void leadcounter$isGlowing(CallbackInfoReturnable<Boolean> cir) {
        if (FoxHighlight.shouldHighlight((Entity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void leadcounter$teamColor(CallbackInfoReturnable<Integer> cir) {
        if (FoxHighlight.shouldHighlight((Entity) (Object) this)) {
            cir.setReturnValue(FoxHighlight.color());
        }
    }
}
