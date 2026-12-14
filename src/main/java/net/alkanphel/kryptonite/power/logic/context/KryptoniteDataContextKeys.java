package net.alkanphel.kryptonite.power.logic.context;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.util.apoli.SavedBlockPosition;
import net.minecraft.core.Direction;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.Optional;

public class KryptoniteDataContextKeys {

    public static final ContextKey<DamageSource> DAMAGE_SOURCE = new ContextKey<>(Kryptonite.id("damage_source"));
    public static final ContextKey<Float> DAMAGE_AMOUNT = new ContextKey<>(Kryptonite.id("damage_amount"));
    public static final ContextKey<DimensionType> DIMENSION_TYPE = new ContextKey<>(Kryptonite.id("dimension_type"));
    public static final ContextKey<SlotAccess> SLOT_ACCESS = new ContextKey<>(Kryptonite.id("slot_access"));
    public static final ContextKey<Optional<Direction>> DIRECTION = new ContextKey<>(Kryptonite.id("direction"));
    public static final ContextKey<SavedBlockPosition> SAVED_BLOCK_POSITION = new ContextKey<>(Kryptonite.id("saved_block_position"));
    public static final ContextKey<BlockState> BLOCK_STATE = new ContextKey<>(Kryptonite.id("block_state"));
    public static final ContextKey<BlockEntity> BLOCK_ENTITY = new ContextKey<>(Kryptonite.id("block_entity"));

}