package dev.aika.clienttweaks.compat;

import dev.aika.clienttweaks.util.ModLoaderAccess;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//? if fabric && modmenu {
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.widget.ModMenuButtonWidget;
import dev.aika.clienttweaks.Constants;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.resources.Identifier;

import java.util.WeakHashMap;
//?}

public final class ModMenuTitleScreenCompat {
    public enum Action {
        HIDE_AND_COMPACT,
        SKIP,
        DEFER_SHRINK
    }

    private ModMenuTitleScreenCompat() {
    }

    public static void hideButton(Button button) {
        //? if <=26.3 {
        button.visible = false; //?} else
        //button.setVisible(false);
        button.setFocused(false);
    }

    public static void register() {
        //? if fabric && modmenu {
        if (isCompatAvailable()) {
            Impl.register();
        }
        //?}
    }

    public static Action resolveAction() {
        //? if fabric && modmenu {
        if (isCompatAvailable()) {
            return Impl.resolveAction();
        }
        //?}
        return Action.HIDE_AND_COMPACT;
    }

    public static void deferShrink(Screen screen, Button realmsButton) {
        //? if fabric && modmenu {
        if (isCompatAvailable()) {
            Impl.deferShrink(screen, realmsButton);
        }
        //?}
    }

    public static void clearDeferred(Screen screen) {
        //? if fabric && modmenu {
        if (isCompatAvailable()) {
            Impl.clearDeferred(screen);
        }
        //?}
    }

    private static boolean isCompatAvailable() {
        //? if fabric && modmenu {
        if (ModLoaderAccess.INSTANCE.isModLoaded("modmenu")
            && ModLoaderAccess.INSTANCE.isModLoaded("fabric-screen-api-v1")) {
            return true;
        }
        //?}
        return false;
    }

    //? if fabric && modmenu {
    private static final class Impl {
        private static final Identifier AFTER_MODMENU_PHASE =
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "after_modmenu_title_screen");
        private static final WeakHashMap<Screen, PendingRealms> PENDING_SHRINK = new WeakHashMap<>();

        private record PendingRealms(Button realmsButton, int originalWidth) {
        }

        private static void register() {
            ScreenEvents.AFTER_INIT.addPhaseOrdering(Event.DEFAULT_PHASE, AFTER_MODMENU_PHASE);
            ScreenEvents.AFTER_INIT.register(AFTER_MODMENU_PHASE, Impl::onAfterScreenInit);
        }

        private static Action resolveAction() {
            if (!ModMenuConfig.MODIFY_TITLE_SCREEN.getValue()) {
                return Action.HIDE_AND_COMPACT;
            }
            return switch (ModMenuConfig.MODS_BUTTON_STYLE.getValue()) {
                case REPLACE_REALMS -> Action.SKIP;
                case SHRINK -> Action.DEFER_SHRINK;
                default -> Action.HIDE_AND_COMPACT;
            };
        }

        private static void deferShrink(Screen screen, Button realmsButton) {
            PENDING_SHRINK.put(screen, new PendingRealms(realmsButton, realmsButton.getWidth()));
        }

        private static void clearDeferred(Screen screen) {
            PENDING_SHRINK.remove(screen);
        }

        private static void onAfterScreenInit(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
            final PendingRealms pending = PENDING_SHRINK.remove(screen);
            if (pending == null) return;

            final Button realmsButton = pending.realmsButton();
            hideButton(realmsButton);
            for (GuiEventListener child : screen.children()) {
                if (child instanceof ModMenuButtonWidget modsButton && modsButton.getY() == realmsButton.getY()) {
                    modsButton.setX(realmsButton.getX());
                    modsButton.setWidth(pending.originalWidth());
                    break;
                }
            }
        }
    }
    //?}
}
