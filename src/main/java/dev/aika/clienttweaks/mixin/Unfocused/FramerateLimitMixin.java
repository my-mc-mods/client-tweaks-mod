package dev.aika.clienttweaks.mixin.Unfocused;

import dev.aika.clienttweaks.feature.Unfocused;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(/*? if <=1.21.1 {*/ /*net.minecraft.client.Minecraft.class*//*?} else {*/com.mojang.blaze3d.platform.FramerateLimitTracker.class/*?}*/)
public abstract class FramerateLimitMixin {
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void limitFramerate(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(Unfocused.limitFramerate(cir.getReturnValueI()));
    }
}
