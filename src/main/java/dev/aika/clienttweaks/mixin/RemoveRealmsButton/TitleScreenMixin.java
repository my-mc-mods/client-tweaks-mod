package dev.aika.clienttweaks.mixin.RemoveRealmsButton;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
//? if >=1.21.11 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//?} else
//import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import dev.aika.clienttweaks.compat.ModMenuTitleScreenCompat;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Shadow private RealmsNotificationsScreen realmsNotificationsScreen;

    @Inject(method = "realmsNotificationsEnabled", at = @At("HEAD"))
    public void realmsNotificationsEnabled(CallbackInfoReturnable<Boolean> cir) {
        this.realmsNotificationsScreen = null;
    }

    @WrapOperation(
        method = "createNormalMenuOptions",
        slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=menu.online")),
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/TitleScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"
        )
    )
    private GuiEventListener hideRealmsButton(
        TitleScreen instance, GuiEventListener widget, Operation<GuiEventListener> original
    ) {
        ModMenuTitleScreenCompat.clearDeferred(instance);
        if (widget instanceof Button button) {
            switch (ModMenuTitleScreenCompat.resolveAction()) {
                case HIDE_AND_COMPACT -> ModMenuTitleScreenCompat.hideButton(button);
                case DEFER_SHRINK -> ModMenuTitleScreenCompat.deferShrink(instance, button);
                case SKIP -> {
                }
            }
        }
        return original.call(instance, widget);
    }

    //? if >=1.21.11 {
    @ModifyReturnValue(method = "createNormalMenuOptions", at = @At("RETURN")) @SuppressWarnings("LocalMayUseName")
    private int compactNormalMenuBottom(int original, @Local(argsOnly = true, ordinal = 1) int spacing) {
        return ModMenuTitleScreenCompat.resolveAction() == ModMenuTitleScreenCompat.Action.HIDE_AND_COMPACT
            ? original - spacing
            : original;
    } //?} else {
    /*@WrapOperation(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/TitleScreen;createNormalMenuOptions(II)V"
        ))
    private void compactNormalMenuBottom(
        TitleScreen instance, int y, int rowHeight,
        Operation<Void> original,
        @Local(ordinal = 3) LocalIntRef topPos
    ) {
        original.call(instance, y, rowHeight);
        if (ModMenuTitleScreenCompat.resolveAction() == ModMenuTitleScreenCompat.Action.HIDE_AND_COMPACT) {
            topPos.set(topPos.get() - rowHeight);
        }
    } *///?}
}
