package net.alkanphel.kryptonite.util.apoli;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum BlockUsePhase implements StringRepresentable {
    BLOCK, ITEM;

    public static final Codec<BlockUsePhase> CODEC = StringRepresentable.fromEnum(BlockUsePhase::values);

    @Override
    public @NotNull String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

}