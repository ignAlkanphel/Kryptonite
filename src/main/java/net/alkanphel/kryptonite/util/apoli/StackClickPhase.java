package net.alkanphel.kryptonite.util.apoli;

import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

public enum StackClickPhase implements StringRepresentable {
    CURSOR, SLOT;

    public static final Codec<StackClickPhase> CODEC = StringRepresentable.fromEnum(StackClickPhase::values);
    public static final Codec<EnumSet<StackClickPhase>> SET_CODEC = ExtraCodecs.compactListCodec(CODEC).xmap(list -> list.isEmpty() ? EnumSet.noneOf(StackClickPhase.class) : EnumSet.copyOf(list), List::copyOf);

    @Override
    public @NotNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}