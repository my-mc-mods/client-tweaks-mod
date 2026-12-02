package dev.aika.clienttweaks.feature;

import dev.aika.clienttweaks.boot.ModConfig;
import dev.aika.clienttweaks.event.ClientEvents;
import lombok.Getter;
import lombok.experimental.UtilityClass;
import net.minecraft.client.Minecraft;

@UtilityClass
public class Unfocused {
    @Getter
    private static boolean muted;

    public void onWindowFocusChanged(boolean focused) {
        if (!ClientEvents.isInitialized()) return;

        if (ModConfig.get().unfocusedMute()) setMuted(!focused);
    }

    public int limitFramerate(int vanillaLimit) {
        final int limit = ModConfig.get().unfocusedFpsLimit();
        return limit > 0 && !Minecraft.getInstance().isWindowActive() ? Math.min(vanillaLimit, limit) : vanillaLimit;
    }

    private void setMuted(boolean value) {
        if (value != muted) {
            muted = value;
            refreshMasterVolume();
        }
    }

    @SuppressWarnings("SameParameterValue")
    private void refreshMasterVolume() {
        //? if >=1.21.11 {
        Minecraft.getInstance().getSoundManager().refreshCategoryVolume(net.minecraft.sounds.SoundSource.MASTER); //?} else {
        /*var engine = Minecraft.getInstance().getSoundManager().soundEngine;
        if (!(engine instanceof dev.aika.clienttweaks.mixin.Unfocused.SoundEngineAccessor soundEngine)) return;
        if (!soundEngine.clienttweaks$isLoaded()) return;

        soundEngine.clienttweaks$getInstanceToChannel().forEach((instance, handle) -> {
            float volume = muted ? 0.0f : soundEngine.clienttweaks$calculateVolume(instance);
            handle.execute((channel) -> channel.setVolume(volume));
        });*///?}
    }

}
