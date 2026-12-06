package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.minecraft.resources.Identifier;
import net.threetag.palladium.documentation.HTMLBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class KryptoniteHTMLDataAttachments {

    public static final String TITLE = "Data Attachments";
    public static final String ID = "data_attachments";

    private static final String SETTINGS = "Settings:";
    private static final String TYPE = "Type";
    private static final String SYNC_WITH = "Sync With";
    private static final String COPY_ON_DEATH = "Copy On Death";
    private static final String DEFAULT = "Default";

    public static void bootstrap() {
        HTMLBuilder builder = new HTMLBuilder(Identifier.fromNamespaceAndPath(Kryptonite.MOD_ID, "extra/" + ID), TITLE);

        builder.add(HTMLBuilder.heading(TITLE));
        builder.add(HTMLBuilder.paragraph("A reference for some data attachments supplied by Kryptonite that can be used for addons."));
        builder.add(HTMLBuilder.paragraph("See also: ", HTMLBuilder.link("https://docs-preview.threetag.net/docs/advanced/data-attachments", "https://docs-preview.threetag.net/docs/advanced/data-attachments")));
        builder.add(HTMLBuilder.hr());

        builder.add(HTMLBuilder.subHeading("Overview"));

        builder.add(HTMLBuilder.subSubHeading("Kryptonite"));
        builder.add(HTMLBuilder.list(List.of(
                HTMLBuilder.link("Immediate Respawn", "#immediate_respawn"),
                HTMLBuilder.link("Keep Inventory", "#keep_inventory")
        )));

        builder.add(HTMLBuilder.hr());
        addImmediateRespawn(builder);

        builder.add(HTMLBuilder.hr());
        addKeepInventory(builder);

        builder.save();
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addImmediateRespawn(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Immediate Respawn").setId("immediate_respawn"));
        builder.add(HTMLBuilder.paragraph("If true, allows the player to respawn immediately without the death screen showing."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(TYPE, SYNC_WITH, COPY_ON_DEATH, DEFAULT), List.of(
                setting("palladium:boolean", "self", true)
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static void addKeepInventory(HTMLBuilder builder) {
        builder.add(HTMLBuilder.subHeading("Keep Inventory").setId("keep_inventory"));
        builder.add(HTMLBuilder.paragraph("If true, allows the player to keep their inventory upon death."));

        builder.add(HTMLBuilder.subSubHeading(SETTINGS));
        builder.add(HTMLBuilder.table(List.of(TYPE, SYNC_WITH, COPY_ON_DEATH, DEFAULT), List.of(
                setting("palladium:boolean", "none", true)
        )));
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    private static List<Object> row(Object... values) {
        return Arrays.asList(values);
    }

    private static List<Object> setting(Object type, String syncWith, boolean copyOnDeath, @Nullable Object defaultType) {
        return row(type, syncWith, copyOnDeath, defaultType != null ? defaultType : "/");
    }

    private static List<Object> setting(Object type, String syncWith, boolean copyOnDeath) {
        return setting(type, syncWith, copyOnDeath, null);
    }

}