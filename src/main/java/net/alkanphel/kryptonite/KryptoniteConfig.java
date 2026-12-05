package net.alkanphel.kryptonite;

import net.neoforged.neoforge.common.ModConfigSpec;

public class KryptoniteConfig {

    public static class Client {
        private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        // Tooltips

        static {
            BUILDER.translation("config.kryptonite.category.tooltips").push("tooltips");
        }

        public static final ModConfigSpec.BooleanValue SHOW_USABILITY_HINTS = BUILDER
                .translation("config.kryptonite.tooltips.show_usability_hints")
                .comment("Whether to show a tooltip on items that an ability prevents you from using.")
                .define("show_usability_hints", true);

        public static final ModConfigSpec.BooleanValue COMPACT_USABILITY_HINTS = BUILDER
                .translation("config.kryptonite.tooltips.compact_usability_hints")
                .comment("Whether to collapse the usability hint into an ability count instead (with an expandable list) when several abilities apply.")
                .define("compact_usability_hints", false);

        static {
            BUILDER.pop();
        }

        public static final ModConfigSpec SPEC = BUILDER.build();
    }

}