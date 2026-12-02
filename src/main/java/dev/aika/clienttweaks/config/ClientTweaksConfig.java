package dev.aika.clienttweaks.config;

import dev.aika.clienttweaks.util.ModLoaderAccess;
import dev.aika.clienttweaks.util.NumberExpression;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter @Setter
@Accessors(fluent = true)
public class ClientTweaksConfig {
    private transient final boolean isDevEnv = ModLoaderAccess.INSTANCE.isDevelopmentEnvironment();

    private boolean removeRealmsButton = isDevEnv;
    private boolean languageCodeFilter = true;
    private boolean hideFireOverlay = false;
    private boolean hideInsecureWarningToast = isDevEnv;
    private boolean unfocusedMute = isDevEnv;
    private int unfocusedFpsLimit = 10;
    private int clientPingRefresh = 0;

    private PingFpsHudConfig pingFpsHud = new PingFpsHudConfig();
    private NumericPingConfig numericPing = new NumericPingConfig();

    private Set<String> disabledMixins = new LinkedHashSet<>();

    void normalize() {
        if (numericPing == null) numericPing = new NumericPingConfig();
        if (numericPing.rules == null) numericPing.rules = new NumericPingConfig().rules;
        else numericPing.rules = new ArrayList<>(numericPing.rules.stream()
                .filter(rule -> rule != null && rule.range != null && rule.color != null)
                .toList());
    }

    @Getter @Setter
    @Accessors(fluent = true)
    public static class PingFpsHudConfig {
        private boolean enabled = true;
        private Content content = Content.PING_AND_FPS;
        private Anchor anchor = Anchor.TOP_LEFT;
        private Format format = Format.COMPACT;
        private int scale = 100;

        public enum Content {
            PING_AND_FPS, PING_ONLY, FPS_ONLY
        }

        public enum Anchor {
            TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
        }

        public enum Format {
            COMPACT, LABELED
        }
    }

    @Getter @Setter
    @Accessors(fluent = true)
    public static class NumericPingConfig {
        private boolean enabled = true;
        private boolean showPingIcon = true;
        private int slotPaddingLeft = 48;
        private List<Rule> rules = List.of(
                new Rule("> 600", Color.RED),
                new Rule("> 300", Color.ORANGE),
                new Rule(">= 0", Color.GREEN),
                new Rule("*", Color.GRAY)
        );

        @SuppressWarnings("unused")
        @Getter @Setter
        @Accessors(fluent = true)
        public static class Rule {
            private NumberExpression range;
            private Color color;

            public Rule(String range, Color color) {
                this.range = NumberExpression.parse(range);
                this.color = color;
            }

            public Rule(String range, Color color, float opacity) {
                this(range, new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.round(opacity * 255)));
            }
        }
    }
}
