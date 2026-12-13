package net.alkanphel.kryptonite.power.logic.context;

import net.alkanphel.kryptonite.Kryptonite;
import net.minecraft.core.Direction;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.Optional;

public class KryptoniteDataContextKeys {

    public static final ContextKey<DamageSource> DAMAGE_SOURCE = new ContextKey<>(Kryptonite.id("damage_source"));
    public static final ContextKey<Float> DAMAGE_AMOUNT = new ContextKey<>(Kryptonite.id("damage_amount"));
    public static final ContextKey<DimensionType> DIMENSION_TYPE = new ContextKey<>(Kryptonite.id("dimension_type"));
    public static final ContextKey<SlotAccess> SLOT_ACCESS = new ContextKey<>(Kryptonite.id("slot_access"));
    public static final ContextKey<Optional<Direction>> DIRECTION = new ContextKey<>(Kryptonite.id("direction"));

}