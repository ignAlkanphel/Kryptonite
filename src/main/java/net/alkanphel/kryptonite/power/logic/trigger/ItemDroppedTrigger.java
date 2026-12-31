package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemCondition;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.threetag.palladium.logic.context.DataContext;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class ItemDroppedTrigger extends SimpleCriterionTrigger<ItemDroppedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, DataContext context) {
        this.trigger(player, new Matcher(context));
    }

    private record Matcher(DataContext context) implements Predicate<TriggerInstance> {

        @Override
        public boolean test(TriggerInstance instance) {
            if (!instance.matches(this.context)) {
                return false;
            }

            instance.runActions(this.context);
            return true;
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, List<ItemCondition> itemCondition, List<ItemAction> itemAction) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                ItemCondition.LIST_CODEC.optionalFieldOf("item_conditions", List.of()).forGetter(TriggerInstance::itemCondition),
                ItemAction.LIST_CODEC.optionalFieldOf("item_actions", List.of()).forGetter(TriggerInstance::itemAction)

        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> itemDropped() {
            return KryptoniteCriteriaTriggers.ITEM_DROPPED.get().createCriterion(new TriggerInstance(Optional.empty(), List.of(), List.of()));
        }

        public boolean matches(DataContext context) {
            return this.itemCondition.isEmpty() || ItemCondition.checkConditions(this.itemCondition, context);
        }

        public void runActions(DataContext context) {
            if (!this.itemAction.isEmpty()) ItemAction.runList(this.itemAction, context);
        }
    }

}