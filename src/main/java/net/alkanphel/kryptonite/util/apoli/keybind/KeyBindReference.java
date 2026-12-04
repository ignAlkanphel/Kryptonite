package net.alkanphel.kryptonite.util.apoli.keybind;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.Documented;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.logic.value.holder.StringValueHolder;

public record KeyBindReference(StringValueHolder id, BooleanValueHolder continuous) {

    public static final KeyBindReference NONE = new KeyBindReference("none");

    public static final MapCodec<KeyBindReference> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringValueHolder.CODEC.fieldOf("id").forGetter(KeyBindReference::id),
            BooleanValueHolder.CODEC.optionalFieldOf("continuous", BooleanValueHolder.FALSE).forGetter(KeyBindReference::continuous)
    ).apply(instance, KeyBindReference::new));

    public static final Codec<KeyBindReference> CODEC = MAP_CODEC.codec();

    public static SettingType documentation() {
        return new CodecDocumentationBuilder<>(MAP_CODEC, null)
                .add("id", Documented.TYPE_STRING_VALUE, "The id of the keybinding.")
                .add("continuous", Documented.TYPE_BOOLEAN_VALUE, "If true, checks if the keybinding is being held. If false, checks only when it was initially pressed.")
                .buildObject("Key Bind");
    }

    public KeyBindReference(String id) {
        this(id, false);
    }

    public KeyBindReference(String id, boolean continuous) {
        this(new StringValueHolder(id), continuous ? BooleanValueHolder.TRUE : BooleanValueHolder.FALSE);
    }

    public KeyBindReference(StringValueHolder id, boolean continuous) {
        this(id, continuous ? BooleanValueHolder.TRUE : BooleanValueHolder.FALSE);
    }

}