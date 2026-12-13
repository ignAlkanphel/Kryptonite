package net.alkanphel.kryptonite.power.logic.condition.item.internal;

import net.alkanphel.kryptonite.power.logic.ItemLogicEnvironment;
import net.alkanphel.kryptonite.registry.KryptoniteRegistries;
import net.minecraft.resources.Identifier;
import net.threetag.palladium.logic.context.DataContext;

public record SidedItemCondition(ItemCondition condition, ItemLogicEnvironment environment, Identifier typeId) implements ItemCondition {

    public static ItemCondition wrap(ItemCondition condition) {
        var serializer = condition.getSerializer();
        var environment = serializer.getEnvironment();

        if (environment == ItemLogicEnvironment.BOTH) {
            return condition;
        }

        return new SidedItemCondition(condition, environment, KryptoniteRegistries.ITEM_CONDITION_SERIALIZER.getKey(serializer));
    }

    public static ItemCondition unwrap(ItemCondition condition) {
        return condition instanceof SidedItemCondition sided ? sided.condition : condition;
    }

    @Override
    public boolean test(DataContext context) {
        if (!this.environment.matches(context)) {
            this.environment.warnMismatch(this.typeId);
        }

        return this.condition.test(context);
    }

    @Override
    public ItemConditionSerializer<?> getSerializer() {
        return condition.getSerializer();
    }

}