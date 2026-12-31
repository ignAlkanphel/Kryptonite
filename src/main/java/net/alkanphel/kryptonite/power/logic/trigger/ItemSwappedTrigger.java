package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.alkanphel.kryptonite.power.ability.ActionOnItemSwapAbility;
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

public class ItemSwappedTrigger extends SimpleCriterionTrigger<ItemSwappedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, DataContext mainContext, DataContext offContext) {
        this.trigger(player, new Matcher(mainContext, offContext));
    }

    private record Matcher(DataContext mainContext, DataContext offContext) implements Predicate<TriggerInstance> {

        @Override
        public boolean test(TriggerInstance instance) {
            if (!instance.matches(this.mainContext, this.offContext)) {
                return false;
            }

            instance.runActions(this.mainContext, this.offContext);
            return true;
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, List<ItemCondition> mainItemConditions, List<ItemCondition> offItemConditions, List<ItemAction> mainItemActions, List<ItemAction> offItemActions, ActionOnItemSwapAbility.PhaseType phases) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                ItemCondition.LIST_CODEC.optionalFieldOf("main_item_conditions", List.of()).forGetter(TriggerInstance::mainItemConditions),
                ItemCondition.LIST_CODEC.optionalFieldOf("off_item_conditions", List.of()).forGetter(TriggerInstance::offItemConditions),
                ItemAction.LIST_CODEC.optionalFieldOf("main_item_actions", List.of()).forGetter(TriggerInstance::mainItemActions),
                ItemAction.LIST_CODEC.optionalFieldOf("off_item_actions", List.of()).forGetter(TriggerInstance::offItemActions),
                ActionOnItemSwapAbility.PhaseType.CODEC.optionalFieldOf("phases", ActionOnItemSwapAbility.PhaseType.BOTH).forGetter(TriggerInstance::phases)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> itemSwapped() {
            return KryptoniteCriteriaTriggers.ITEM_SWAPPED.get().createCriterion(new TriggerInstance(Optional.empty(), List.of(), List.of(), List.of(), List.of(), ActionOnItemSwapAbility.PhaseType.BOTH));
        }

        public boolean matches(DataContext mainContext, DataContext offContext) {
            boolean mainMatches = this.mainItemConditions.isEmpty() || ItemCondition.checkConditions(this.mainItemConditions, mainContext);
            boolean offMatches = this.offItemConditions.isEmpty() || ItemCondition.checkConditions(this.offItemConditions, offContext);

            return switch (this.phases) {
                case MAIN -> mainMatches;
                case OFF -> offMatches;
                case BOTH -> mainMatches && offMatches;
            };
        }

        public void runActions(DataContext mainContext, DataContext offContext) {
            if (!this.mainItemActions.isEmpty()) ItemAction.runList(this.mainItemActions, mainContext);
            if (!this.offItemActions.isEmpty()) ItemAction.runList(this.offItemActions, offContext);
        }
    }

}