package net.alkanphel.kryptonite.power.logic.context;

import net.alkanphel.kryptonite.util.apoli.SavedBlockPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.context.DataContextKeys;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class KryptoniteDataContext {
    private KryptoniteDataContext() {}

    // ------------------------------------------------------------------------------------------------------------------------

    public static DataContext forBlock(Level level, BlockPos pos, Optional<Direction> direction) {
        return DataContext.create()
                .with(DataContextKeys.LEVEL, level)
                .with(DataContextKeys.BLOCK_POS, pos)
                .with(KryptoniteDataContextKeys.DIRECTION, direction);
    }

    public static DataContext withBlockPos(DataContext context, BlockPos pos) {
        return context.copy()
                .with(DataContextKeys.BLOCK_POS, pos);
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public static DataContext forSavedBlockPosition(SavedBlockPosition savedBlockPosition) {
        return withSavedBlockPosition(DataContext.create(), savedBlockPosition);
    }

    public static DataContext forSavedBlockPosition(Level level, BlockPos pos) {
        return forSavedBlockPosition(new SavedBlockPosition(level, pos));
    }

    public static DataContext withSavedBlockPosition(DataContext context, Level level, BlockPos pos) {
        return withSavedBlockPosition(context, new SavedBlockPosition(level, pos));
    }

    public static DataContext withSavedBlockPosition(DataContext context, Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity) {
        return withSavedBlockPosition(context, new SavedBlockPosition(level, pos, state, blockEntity));
    }

    public static DataContext withSavedBlockPosition(DataContext context, LevelReader level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity) {
        return withSavedBlockPosition(context, new SavedBlockPosition(level, pos, state, blockEntity));
    }

    public static DataContext withSavedBlockPosition(DataContext context, SavedBlockPosition savedBlockPosition) {
        return context.copy()
                .with(KryptoniteDataContextKeys.SAVED_BLOCK_POSITION, savedBlockPosition)
                .with(DataContextKeys.LEVEL, (Level) savedBlockPosition.getLevel())
                .with(DataContextKeys.BLOCK_POS, savedBlockPosition.getPos())
                .with(KryptoniteDataContextKeys.BLOCK_STATE, savedBlockPosition.getState())
                .with(KryptoniteDataContextKeys.BLOCK_ENTITY, savedBlockPosition.getEntity());
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public static DataContext forItem(Level level, ItemStack stack) {
        return DataContext.create()
                .with(DataContextKeys.LEVEL, level)
                .with(DataContextKeys.ITEM, stack);
    }

    public static DataContext forItem(Entity entity, Level level, ItemStack stack) {
        return DataContext.forEntity(entity)
                .with(DataContextKeys.LEVEL, level)
                .with(DataContextKeys.ITEM, stack);
    }

    public static DataContext withItem(DataContext context, Level level, ItemStack stack) {
        return context.copy()
                .with(DataContextKeys.LEVEL, level)
                .with(DataContextKeys.ITEM, stack);
    }

    public static DataContext withSlotAccess(DataContext context, SlotAccess slotAccess) {
        return context.copy()
                .with(KryptoniteDataContextKeys.SLOT_ACCESS, slotAccess);
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public static DataContext forItemAction(Level level, SlotAccess slotAccess) {
        DataContext context = DataContext.create()
                .with(DataContextKeys.LEVEL, level);

        if (slotAccess != null) {
            context.with(KryptoniteDataContextKeys.SLOT_ACCESS, slotAccess);
            context.with(DataContextKeys.ITEM, slotAccess.get());
        }

        return context;
    }

    @Deprecated(forRemoval = true)
    public static DataContext forItemAction(ItemActionContext context) {
        return forItemAction(context.level(), context.slotAccess());
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public static DataContext forDamage(DamageSource source, float amount) {
        return withDamage(DataContext.create(), source, amount);
    }

    public static DataContext forDamage(Entity entity, DamageSource source, float amount) {
        return withDamage(DataContext.forEntity(entity), source, amount);
    }

    public static DataContext withDamage(DataContext context, DamageSource source, float amount) {
        return context.copy()
                .with(KryptoniteDataContextKeys.DAMAGE_SOURCE, source)
                .with(KryptoniteDataContextKeys.DAMAGE_AMOUNT, amount);
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public static DataContext forDimension(DimensionType dimensionType, @Nullable Level level, @Nullable Entity entity) {
        DataContext context = entity != null ? DataContext.forEntity(entity) : DataContext.create();
        if (level != null) context.with(DataContextKeys.LEVEL, level);

        return context.with(KryptoniteDataContextKeys.DIMENSION_TYPE, dimensionType);
    }

    public static DataContext withDimension(DataContext context, DimensionType dimensionType, @Nullable Level level) {
        DataContext result = context.copy();
        if (level != null) result.with(DataContextKeys.LEVEL, level);

        return result.with(KryptoniteDataContextKeys.DIMENSION_TYPE, dimensionType);
    }

}