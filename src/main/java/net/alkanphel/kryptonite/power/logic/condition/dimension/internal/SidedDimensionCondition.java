package net.alkanphel.kryptonite.power.logic.condition.dimension.internal;

import net.alkanphel.kryptonite.power.logic.DimensionLogicEnvironment;
import net.alkanphel.kryptonite.registry.KryptoniteRegistries;
import net.minecraft.resources.Identifier;
import net.threetag.palladium.logic.context.DataContext;

public record SidedDimensionCondition(DimensionCondition condition, DimensionLogicEnvironment environment, Identifier typeId) implements DimensionCondition {

    public static DimensionCondition wrap(DimensionCondition condition) {
        var serializer = condition.getSerializer();
        var environment = serializer.getEnvironment();

        if (environment == DimensionLogicEnvironment.BOTH) {
            return condition;
        }

        return new SidedDimensionCondition(condition, environment, KryptoniteRegistries.DIMENSION_CONDITION_SERIALIZER.getKey(serializer));
    }

    public static DimensionCondition unwrap(DimensionCondition condition) {
        return condition instanceof SidedDimensionCondition sided ? sided.condition : condition;
    }

    @Override
    public boolean test(DataContext context) {
        if (!this.environment.matches(context)) {
            this.environment.warnMismatch(this.typeId);
        }

        return this.condition.test(context);
    }

    @Override
    public DimensionConditionSerializer<?> getSerializer() {
        return condition.getSerializer();
    }

}