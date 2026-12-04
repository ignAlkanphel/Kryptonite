package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.minecraft.resources.Identifier;
import net.threetag.palladium.documentation.Documented;
import net.threetag.palladium.documentation.HTMLBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class KryptoniteHTMLSettingTypes {

    public static final String TITLE = "Setting Types";
    public static final String ID = "setting_types";

    private static final String SETTING = "Setting";
    private static final String SETTINGS = "Settings";
    private static final String TYPE = "Type";
    private static final String DESCRIPTION = "Description";
    private static final String REQUIRED = "Required";
    private static final String FALLBACK = "Fallback";

    public static void bootstrap() {
        HTMLBuilder builder = new HTMLBuilder(Identifier.fromNamespaceAndPath(Kryptonite.MOD_ID, "extra/" + ID), TITLE);

        builder.add(HTMLBuilder.heading(TITLE));
        builder.add(HTMLBuilder.paragraph("A reference for some setting types used by Kryptonite and Minecraft."));
        builder.add(HTMLBuilder.hr());

        builder.add(HTMLBuilder.subHeading("Overview"));

        builder.add(HTMLBuilder.subSubHeading("Kryptonite"));
        builder.add(HTMLBuilder.list(List.of(
                HTMLBuilder.link("(Dynamic) RGB Value Modifier", "#dynamic_rgb_value_modifier"),
                HTMLBuilder.link("(Dynamic) RGBA Value Modifier", "#dynamic_rgba_value_modifier"),
                HTMLBuilder.link("(Dynamic) Vector3d Value", "#dynamic_vector3d_value"),
                HTMLBuilder.link("(Dynamic) Vector3f Value", "#dynamic_vector3f_value"),
                HTMLBuilder.link("(Dynamic) Vector3i Value", "#dynamic_vector3i_value"),
                HTMLBuilder.link("Value Modifier", "#value_modifier"),
                HTMLBuilder.link("Block Use Phase", "#block_use_phase"),
                HTMLBuilder.link("Shape", "#shape"),
                HTMLBuilder.link("Space", "#space")
        )));

        builder.add(HTMLBuilder.subSubHeading("Minecraft"));
        builder.add(HTMLBuilder.list(List.of(
                HTMLBuilder.link("Clip Context (Block)", "#clip_context_block"),
                HTMLBuilder.link("Clip Context (Fluid)", "#clip_context_fluid"),
                HTMLBuilder.link("Explosion Interaction", "#explosion_interaction"),
                HTMLBuilder.link("Interaction Result", "#interaction_result")
        )));

        // Kryptonite
        builder.add(HTMLBuilder.hr());
        addDynamicRGBValueModifier(builder);

        builder.add(HTMLBuilder.hr());
        addDynamicRGBAValueModifier(builder);

        builder.add(HTMLBuilder.hr());
        addDynamicVector3dValue(builder);

        builder.add(HTMLBuilder.hr());
        addDynamicVector3fValue(builder);

        builder.add(HTMLBuilder.hr());
        addDynamicVector3iValue(builder);

        builder.add(HTMLBuilder.hr());
        addValueModifiers(builder);

        builder.add(HTMLBuilder.hr());
        addBlockUsePhase(builder);

        builder.add(HTMLBuilder.hr());
        addShape(builder);

        builder.add(HTMLBuilder.hr());
        addSpace(builder);

        // Minecraft
        builder.add(HTMLBuilder.hr());
        addClipContextBlock(builder);

        builder.add(HTMLBuilder.hr());
        addClipContextFluid(builder);

        builder.add(HTMLBuilder.hr());
        addExplosionInteraction(builder);

        builder.add(HTMLBuilder.hr());
        addInteractionResult(builder);

        builder.save();
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addDynamicRGBValueModifier(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("(Dynamic) RGB Value Modifier").setId("dynamic_rgb_value_modifier"));
        builder.add(HTMLBuilder.paragraph("An Object of value-driven color channels."));
        builder.add(HTMLBuilder.paragraph("See also: ", HTMLBuilder.link("https://docs-preview.threetag.net/docs/logic/values", "https://docs-preview.threetag.net/docs/logic/values")));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, TYPE, DESCRIPTION, REQUIRED, FALLBACK), List.of(
                setting("red", String.valueOf(Documented.TYPE_VALUE), "The value used for the red channel.", false, 1.0),
                setting("green", String.valueOf(Documented.TYPE_VALUE), "The value used for the green channel.", false, 1.0),
                setting("blue", String.valueOf(Documented.TYPE_VALUE), "The value used for the blue channel.", false, 1.0)
        )));
    }

    private static void addDynamicRGBAValueModifier(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("(Dynamic) RGB Value Modifier").setId("dynamic_rgba_value_modifier"));
        builder.add(HTMLBuilder.paragraph("An Object of value-driven color channels that support an alpha channel."));
        builder.add(HTMLBuilder.paragraph("See also: ", HTMLBuilder.link("https://docs-preview.threetag.net/docs/logic/values", "https://docs-preview.threetag.net/docs/logic/values")));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, TYPE, DESCRIPTION, REQUIRED, FALLBACK), List.of(
                setting("red", String.valueOf(Documented.TYPE_VALUE), "The value used for the red channel.", false, 1.0),
                setting("green", String.valueOf(Documented.TYPE_VALUE), "The value used for the green channel.", false, 1.0),
                setting("blue", String.valueOf(Documented.TYPE_VALUE), "The value used for the blue channel.", false, 1.0),
                setting("alpha", String.valueOf(Documented.TYPE_VALUE), "The value used for the alpha channel.", false, 1.0)
        )));
    }

    private static void addDynamicVector3dValue(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("(Dynamic) Vector 3d Value").setId("dynamic_vector3d_value"));
        builder.add(HTMLBuilder.paragraph("An Object that specifies the value-driven XYZ Vec3 coordinates of a certain point in space."));
        builder.add(HTMLBuilder.paragraph("See also: ", HTMLBuilder.link("https://docs-preview.threetag.net/docs/logic/values", "https://docs-preview.threetag.net/docs/logic/values")));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, TYPE, DESCRIPTION, REQUIRED, FALLBACK), List.of(
                setting("x", String.valueOf(Documented.TYPE_DOUBLE_VALUE), "The value used for the X-axis.", false, 0.0D),
                setting("y", String.valueOf(Documented.TYPE_DOUBLE_VALUE), "The value used for the Y-axis.", false, 0.0D),
                setting("z", String.valueOf(Documented.TYPE_DOUBLE_VALUE), "The value used for the Z-axis.", false, 0.0D)
        )));
    }

    private static void addDynamicVector3fValue(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("(Dynamic) Vector 3f Value").setId("dynamic_vector3f_value"));
        builder.add(HTMLBuilder.paragraph("An Object that specifies the value-driven XYZ Vector3f coordinates of a certain point in space."));
        builder.add(HTMLBuilder.paragraph("See also: ", HTMLBuilder.link("https://docs-preview.threetag.net/docs/logic/values", "https://docs-preview.threetag.net/docs/logic/values")));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, TYPE, DESCRIPTION, REQUIRED, FALLBACK), List.of(
                setting("x", String.valueOf(Documented.TYPE_FLOAT_VALUE), "The value used for the X-axis.", false, 0.0F),
                setting("y", String.valueOf(Documented.TYPE_FLOAT_VALUE), "The value used for the Y-axis.", false, 0.0F),
                setting("z", String.valueOf(Documented.TYPE_FLOAT_VALUE), "The value used for the Z-axis.", false, 0.0F)
        )));
    }

    private static void addDynamicVector3iValue(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("(Dynamic) Vector 3i Value").setId("dynamic_vector3i_value"));
        builder.add(HTMLBuilder.paragraph("An Object that specifies the value-driven XYZ Vec3i coordinates of a certain point in space."));
        builder.add(HTMLBuilder.paragraph("See also: ", HTMLBuilder.link("https://docs-preview.threetag.net/docs/logic/values", "https://docs-preview.threetag.net/docs/logic/values")));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, TYPE, DESCRIPTION, REQUIRED, FALLBACK), List.of(
                setting("x", String.valueOf(Documented.TYPE_INT_VALUE), "The value used for the X-axis.", false, 0),
                setting("y", String.valueOf(Documented.TYPE_INT_VALUE), "The value used for the Y-axis.", false, 0),
                setting("z", String.valueOf(Documented.TYPE_INT_VALUE), "The value used for the Z-axis.", false, 0)
        )));
    }

    private static void addValueModifiers(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Value Modifier").setId("value_modifier"));
        builder.add(HTMLBuilder.paragraph("A modifier that changes a value using a specified amount and operation."));
        builder.add(HTMLBuilder.paragraph("See also: ", HTMLBuilder.link("https://docs-preview.threetag.net/docs/logic/values", "https://docs-preview.threetag.net/docs/logic/values")));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, TYPE, DESCRIPTION, REQUIRED, FALLBACK), List.of(
                setting("amount", String.valueOf(Documented.TYPE_VALUE), "The value used by the modifier.", true),
                setting("operation", "Operation", "The operation used to modify the value.", true)
        )));

        builder.add(HTMLBuilder.subSubHeading("Operation"));
        builder.add(HTMLBuilder.paragraph("Base Phase operations establish the base value. Total Phase operations modify that base value to produce the final value."));
        builder.add(HTMLBuilder.paragraph("They have priority-based ordering. For example: \"add_base_early\" applies before the other modifiers & \"set_total\" applies last."));

        builder.add(HTMLBuilder.subSubHeading("Base Phase"));
        builder.add(HTMLBuilder.table(List.of("Operation", "Formula", DESCRIPTION), List.of(
                row("add_base_early", "NewBase = Base + Value", "Adds the modifier value to the base value."),
                row("multiply_base_additive", "NewBase = Base + (Base * Value)", "Adds the base value multiplied by the modifier value to the current base value."),
                row("multiply_base_multiplicative", "NewBase = Base * (1 + Value)", "Multiplies the current base value by 1 plus the modifier value."),
                row("add_base_late", "NewBase = Base + Value", "Adds the modifier value to the base value after multiplicative base modifiers."),
                row("min_base", "NewBase = max(Base, Value)", "Sets the greater of the base value and modifier value as the new base value."),
                row("max_base", "NewBase = min(Base, Value)", "Sets the lesser of the base value and modifier value as the new base value."),
                row("set_base", "NewBase = Value", "Sets the modifier value as the new base value.")
        )));

        builder.add(HTMLBuilder.subSubHeading("Total Phase"));
        builder.add(HTMLBuilder.table(List.of("Operation", "Formula", DESCRIPTION), List.of(
                row("add_total_early", "NewTotal = Total + Value", "Adds the modifier value to the total value."),
                row("multiply_total_additive", "NewTotal = Total + (TotalBase * Value)", "Adds the total base value multiplied by the modifier value to the current total value."),
                row("multiply_total_multiplicative", "NewTotal = Total * (1 + Value)", "Multiplies the current total value by 1 plus the modifier value."),
                row("add_total_late", "NewTotal = Total + Value", "Adds the modifier value to the total value after multiplicative total modifiers."),
                row("min_total", "NewTotal = max(Total, Value)", "Sets the greater of the total value and modifier value as the new total value."),
                row("max_total", "NewTotal = min(Total, Value)", "Sets the lesser of the total value and modifier value as the new total value."),
                row("set_total", "NewTotal = Value", "Sets the modifier value as the new total value.")
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addBlockUsePhase(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Block Use Phase").setId("block_use_phase"));
        builder.add(HTMLBuilder.paragraph("Determines the phase of the player using a block."));
        builder.add(HTMLBuilder.paragraph("The fields are ordered by priority: \"block\" is evaluated first & \"item\" is evaluated last."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, DESCRIPTION), List.of(
                row("block", "Determines that the player interacts with a block."),
                row("item", "Determines that the player used an item to interact with a block.")
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addShape(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Shape").setId("shape"));
        builder.add(HTMLBuilder.paragraph("Determines the shape of an area, which can be used for getting block positions and/or entities."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, DESCRIPTION), List.of(
                row("cube", "Determines the area to be shaped like a cube."),
                row("star", "Determines the area to be shaped like a diamond."),
                row("sphere", "Determines the area to be shaped like a sphere.")
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addSpace(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Space").setId("space"));
        builder.add(HTMLBuilder.paragraph("Determines which coordinate system is used for directions."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, DESCRIPTION), List.of(
                row("world", "The axes are global: \"x\" points to west (negative) or east (positive), \"y\" points to bottom (negative) or top (positive) and \"z\" points to north (negative) or south (positive)."),
                row("local", "The axes are local to the entity: \"x\" points to its left side and is always horizontal, \"y\" points to the top of the entity's head and \"z\" points to the direction the entity is facing."),
                row("local_horizontal", "Same as \"local\", except it considers the vertical length of the direction of the entity is facing to be 0, resulting in \"z\" being projected (flattened out) onto the horizontal plane, making it shorter. \"x\" and \"y\" also become shorter by the same amount and \"y\" always points upwards. The axes shrink as the direction the entity is facing diverges from being horizontal. (e.g: if the entity is looking straight up or straight down, the axes will have a length of 0, akin to forcing \"x\", \"y\" and \"z\" to be \"0\")"),
                row("local_horizontal_normalized", "Same as \"local_horizontal\", except the axes are normalized. (e.g: the axes' length are brought back to its previous length of 1 if it's of non-zero length)"),
                row("velocity", "The axes are local to the entity's velocity, similar to \"local\". If the velocity is purely vertical, the way the entity is pointing is used to determine the direction of \"x\" and \"y\" instead of the velocity. The axes scale based on how fast the entity is moving. (e.g: if the entity is not moving, the axes will have a length of 0, akin to forcing \"x\", \"y\" and \"z\" to be \"0\")"),
                row("velocity_normalized", "Same as \"velocity\", except the axes are normalized. (e.g: the axes' length are brought back to its previous length of 1 if it's of non-zero length, making it not depend on the speed of the entity's movement, only as long as the entity is moving)"),
                row("velocity_horizontal", "Same as \"velocity\", except the vertical velocity is considered to be \"0\"."),
                row("velocity_horizontal_normalized", "Same as \"velocity_horizontal\", except the axes are normalized. (e.g: the axes' length are brought back to its previous length of 1 if it's of non-zero length)")
        )));

        builder.add(new HTMLBuilder.HTMLObject("img")
                .addAttribute("src", "https://origins.readthedocs.io/en/latest/img/space_coordinate_systems.gif")
                .addAttribute("alt", "space coordinate systems")
                .addAttribute("style", "width: 700px; max-width: 100%; height: auto;"));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addClipContextBlock(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Clip Context (Block)").setId("clip_context_block"));
        builder.add(HTMLBuilder.paragraph("Determines how raycasts will handle blocks."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, DESCRIPTION), List.of(
                row("collider", "The ray will only stop when it hits a block with collision (e.g. a block that cannot be passed through)."),
                row("outline", "The ray will account for the block's shape, stopping only when it hits the visible outline of the block."),
                row("visual", "The ray will only stop when it hits a block that is not transparent (e.g. a block that cannot be seen through)."),
                row("falldamage_resetting", "The ray will only stop at blocks that reset fall damage or teleport players (e.g. blocks tagged with FALL_DAMAGE_RESETTING or End Portals).")
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addClipContextFluid(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Clip Context (Fluid)").setId("clip_context_fluid"));
        builder.add(HTMLBuilder.paragraph("Determines how raycasts will handle fluids."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, DESCRIPTION), List.of(
                row("none", "The ray will ignore fluids."),
                row("source_only", "The ray will only stop at source fluids."),
                row("any", "The ray will stop at both flowing and source fluids."),
                row("water", "The ray will only stop at water.")
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addExplosionInteraction(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Explosion Interaction").setId("explosion_interaction"));
        builder.add(HTMLBuilder.paragraph("Determines how an explosion affects the terrain."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, DESCRIPTION), List.of(
                row("none", "Explosion will not destroy nor drop blocks."),
                row("block", "Explosion will act like a bed explosion."),
                row("mob", "Explosion will act like a creeper explosion."),
                row("tnt", "Explosion will act like a tnt explosion."),
                row("trigger", "Explosion will act like a wind charge.")
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addInteractionResult(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Interaction Result").setId("interaction_result"));
        builder.add(HTMLBuilder.paragraph("Indicates the result of a certain action."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(SETTING, DESCRIPTION), List.of(
                row("success", "Indicates that the interaction is performed and the player's hand is swung on the client."),
                row("success_server", "Indicates that the interaction is performed and the player's hand is swung on the server."),
                row("consume", "Indicates that the interaction is performed but the player's hand is not swung."),
                row("fail", "Indicates that the interaction is not performed and prevents other actions from performing."),
                row("pass", "Indicates that the interaction is not performed but allows other actions to perform."),
                row("try_with_empty_hand", "Indicates that the interaction should be retried as though the player were holding an empty hand.")
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static List<Object> row(Object... values) {
        return Arrays.asList(values);
    }

    private static List<Object> setting(String name, String type, String description, boolean required, @Nullable Object fallback) {
        return row(name, type, description, required, fallback != null ? fallback : "/");
    }

    private static List<Object> setting(String name, String type, String description, boolean required) {
        return setting(name, type, description, required, null);
    }

}