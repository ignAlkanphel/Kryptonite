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

        public static final ModConfigSpec.BooleanValue SHOW_USABILITY_HINT_DETAILS = BUILDER
                .translation("config.kryptonite.tooltips.show_usability_hint_details")
                .comment("Whether to conditionally show the power and ability IDs for usability hints.")
                .define("show_usability_hint_details", true);

        public static final ModConfigSpec.BooleanValue COMPACT_USABILITY_HINTS = BUILDER
                .translation("config.kryptonite.tooltips.compact_usability_hints")
                .comment("Whether to collapse the usability hint into an ability count instead (with an expandable list) when several abilities apply.")
                .define("compact_usability_hints", false);

        static {
            BUILDER.pop();
        }

        public static final ModConfigSpec SPEC = BUILDER.build();
    }

    public static class Server {
        private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        // Abilities

        static {
            BUILDER.translation("config.kryptonite.category.abilities").push("abilities");
        }

        public static final ModConfigSpec.DoubleValue SCARE_MOBS_SEARCH_RADIUS = BUILDER
                .translation("config.kryptonite.abilities.scare_mobs_search_radius")
                .comment("How far (in blocks) mobs look for entities with the \"kryptonite:scare_mobs\" ability.")
                .defineInRange("scare_mobs_search_radius", 32.0, 1.0, 128.0);

        static {
            BUILDER.pop();
        }

        // Global Powers

        static {
            BUILDER.translation("config.kryptonite.category.global_powers").push("global_powers");
        }

        public static final ModConfigSpec.IntValue GLOBAL_POWERS_TICK_RATE = BUILDER
                .translation("config.kryptonite.global_powers.tick_rate")
                .comment("The interval (in ticks) at which conditions in Global Power Sets are reevaluated. A value of 0 disables reevaluation.")
                .defineInRange("tick_rate", 7, 0, 1200);

        static {
            BUILDER.pop();
        }

        public static final ModConfigSpec SPEC = BUILDER.build();
    }

}