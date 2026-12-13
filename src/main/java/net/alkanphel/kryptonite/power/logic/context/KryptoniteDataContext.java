package net.alkanphel.kryptonite.power.logic.context;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.context.DataContextKeys;
import org.jetbrains.annotations.Nullable;

public class KryptoniteDataContext {
    private KryptoniteDataContext() {}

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