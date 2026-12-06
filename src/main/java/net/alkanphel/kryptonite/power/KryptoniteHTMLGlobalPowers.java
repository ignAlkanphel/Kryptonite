package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.threetag.palladium.documentation.Documented;
import net.threetag.palladium.documentation.HTMLBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class KryptoniteHTMLGlobalPowers {

    public static final String TITLE = "Global Powers";
    public static final String TITLE_SET = "Global Power Set";
    public static final String ID = "global_powers";

    public static void bootstrap() {
        HTMLBuilder builder = new HTMLBuilder(Identifier.fromNamespaceAndPath(Kryptonite.MOD_ID, "extra/" + ID), TITLE);

        builder.add(HTMLBuilder.heading(TITLE));
        builder.add(HTMLBuilder.hr());

        builder.add(HTMLBuilder.subHeading(TITLE_SET));

        builder.add(HTMLBuilder.paragraph("A Global Power Set is a JSON file that defines powers automatically added to entities in the world."));
        builder.add(HTMLBuilder.br());
        builder.add(HTMLBuilder.paragraph("JSON files must be placed inside the path ", new HTMLBuilder.HTMLObject("code", "data/&lt;namespace&gt;/kryptonite/global_powers/your_file_here.json"), " of an addon/datapack."));
        builder.add(HTMLBuilder.paragraph(""));
        builder.add(HTMLBuilder.paragraph("The ", new HTMLBuilder.HTMLObject("code", "/kryptonite/"), " folder in the path above is required. Files placed directly in ", new HTMLBuilder.HTMLObject("code", "data/&lt;namespace&gt;/global_powers/"), " will not be loaded."));
        builder.add(HTMLBuilder.br());
        builder.add(HTMLBuilder.paragraph("Global Power Sets are reloaded whenever datapacks are, so the /reload command can refresh them in-game."));

        builder.add(HTMLBuilder.subSubHeading("Settings:"));
        builder.add(HTMLBuilder.table(List.of("Setting", "Type", "Description", "Required", "Fallback"), List.of(
                setting("entity_types", Documented.TYPE_ENTITY_TYPE_HOLDER_SET, "The specified entities this set applies to. If unspecified, applies to all.", false),
                setting("conditions", Documented.TYPE_CONDITION_LIST, "The condition(s) an entity must meet for this set to apply. If unspecified, this set always applies.", false),
                setting("powers", Documented.TYPE_POWER, "The powers from this set that are added to the specified entities.", true),
                setting("priority", Documented.TYPE_INT, "The priority of this set. When \"replace\" is true, higher-priority sets replace lower-priority sets. Equal-priority sets are tie-broken using the alphabetical order of their file name & path. ", false, 0),
                setting("replace", Documented.TYPE_BOOLEAN, "If true, replaces ANOTHER packs' set if THIS set has the same file name & path. Any other Global Power Sets are unaffected.", false, false),
                setting("power_priority", Documented.TYPE_INT, "The priority assigned to powers from this set. Higher-priority powers can determine some stuff like animation controller priority.", false, 0)
        )));

        builder.add(HTMLBuilder.br());
        builder.add(HTMLBuilder.paragraph("Conditions in Global Power Sets reevaluate every 7 ticks by default. This can be changed via server config."));

        builder.add(HTMLBuilder.subSubHeading("Examples:"));

        builder.add(example("Add a power to all entities", """
        {
          "powers": [
            "namespace:powerid"
          ]
        }
        """));

        builder.add(example("Add a power to a specific entity:", """
        {
          "entity_types": "minecraft:zombie",
          "powers": [
            "namespace:powerid"
          ]
        }
        """));

        builder.add(example("Add a power to specific entities:", """
        {
          "entity_types": [
            "minecraft:pig",
            "minecraft:sheep"
          ],
          "powers": [
            "namespace:powerid"
          ]
        }
        """));

        builder.add(example("Add a power to a specific entity type:", """
        {
          "entity_types": "#minecraft:zombies",
          "powers": [
            "namespace:powerid"
          ]
        }
        """));

        builder.add(example("A conditional set:", """
        {
          "entity_types": "minecraft:player",
          "conditions": {
            "type": "palladium:gamemode",
            "gamemode": "creative"
          },
          "powers": [
            "namespace:powerid"
          ]
        }
        """));

        builder.add(HTMLBuilder.paragraph("In this example, the set only applies on players that are in creative mode."));

        builder.add(HTMLBuilder.subSubHeading("Replacing the Global Power Set of another pack:"));

        builder.add(packExample("Pack A", "data/coolheroes/kryptonite/global_powers/skeletons_glow_n_vanish.json", """
        {
          "entity_types": "#minecraft:skeletons",
          "powers": [
            "example:glow",
            "example:invisibility"
          ],
          "priority": 0,
          "replace": false
        }
        """));

        builder.add(packExample("Pack B", "data/coolheroes/kryptonite/global_powers/skeletons_glow_n_vanish.json", """
        {
          "entity_types": "minecraft:sheep",
          "powers": [
            "example:super_speed"
          ],
          "priority": 10,
          "replace": true
        }
        """));

        builder.add(HTMLBuilder.paragraph("In this example, the set applies to sheep entities instead of skeleton entity types, adding only the power \"example:super_speed\" and to sheep only."));
        builder.add(HTMLBuilder.br());
        builder.add(HTMLBuilder.paragraph("Pack B has a higher priority and sets \"replace\" to true, so it takes the place of Pack A's set."));
        builder.add(HTMLBuilder.br());
        builder.add(HTMLBuilder.paragraph("Take note of the fact that both packs define a Global Power Set with the same namespace & JSON file name."));
        builder.add(HTMLBuilder.paragraph(""));
        builder.add(HTMLBuilder.paragraph("Global Power Sets with different namespaces or file names are unaffected."));
        builder.add(HTMLBuilder.br());
        builder.add(HTMLBuilder.paragraph("The directory names do not need to match."));

        try {
            ObfuscationReflectionHelper.setPrivateValue(HTMLBuilder.class, builder, true, "hasJson");
        } catch (ObfuscationReflectionHelper.UnableToFindFieldException | ObfuscationReflectionHelper.UnableToAccessFieldException ignored) {
            // ignore
        }

        builder.save();
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static List<Object> row(Object... values) {
        return Arrays.asList(values);
    }

    private static List<Object> setting(String name, Object type, String description, boolean required, @Nullable Object fallback) {
        return row(name, type, description, required, fallback != null ? fallback : "/");
    }

    private static List<Object> setting(String name, Object type, String description, boolean required) {
        return setting(name, type, description, required, null);
    }

    private static HTMLBuilder.HTMLObject example(String title, String json) {
        return HTMLBuilder.div(HTMLBuilder.subSubHeading(title), new HTMLBuilder.HTMLObject("pre", json).addAttribute("class", "json-snippet"));
    }

    private static HTMLBuilder.HTMLObject packExample(String pack, String path, String json) {
        return HTMLBuilder.div(HTMLBuilder.paragraph(new HTMLBuilder.HTMLObject("strong", pack + ": "), new HTMLBuilder.HTMLObject("code", path)), new HTMLBuilder.HTMLObject("pre", json).addAttribute("class", "json-snippet"));
    }

}