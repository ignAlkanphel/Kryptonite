package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.alkanphel.kryptonite.power.ability.ActionOnItemUseAbility;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.util.apoli.ability.PriorityPhase;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;
import net.threetag.palladium.logic.context.DataContext;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class ItemUsedTrigger extends SimpleCriterionTrigger<ItemUsedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, ItemStack stack, EnumSet<ActionOnItemUseAbility.PhaseType> phase, PriorityPhase priorityPhase) {
        ServerLevel level = player.level();
        SlotAccess slotAccess = SlotAccess.of(() -> stack, _ -> {});
        DataContext context = KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(player, level, stack), slotAccess);

        this.trigger(player, new Matcher(context, phase, priorityPhase));
    }

    private record Matcher(DataContext context, EnumSet<ActionOnItemUseAbility.PhaseType> phase, PriorityPhase priorityPhase) implements Predicate<TriggerInstance>, AutomationTriggerActions {

        @Override
        public boolean test(TriggerInstance instance) {
            return instance.matches(this.context, this.phase, this.priorityPhase);
        }

        @Override
        public void runAutomationActions(Object triggerInstance) {
            if (triggerInstance instanceof TriggerInstance instance) {
                instance.runActions(this.context);
            }
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, List<ItemCondition> itemConditions, List<ItemAction> itemActions, EnumSet<ActionOnItemUseAbility.PhaseType> phase, int priority) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                ItemCondition.LIST_CODEC.optionalFieldOf("item_conditions", List.of()).forGetter(TriggerInstance::itemConditions),
                ItemAction.LIST_CODEC.optionalFieldOf("item_actions", List.of()).forGetter(TriggerInstance::itemActions),
                ActionOnItemUseAbility.PhaseType.CODEC.listOf().xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("phases", EnumSet.allOf(ActionOnItemUseAbility.PhaseType.class)).forGetter(TriggerInstance::phase),
                Codec.INT.optionalFieldOf("priority", 0).forGetter(TriggerInstance::priority)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> itemUsed() {
            return KryptoniteCriteriaTriggers.ITEM_USED.get().createCriterion(new TriggerInstance(Optional.empty(), List.of(), List.of(), EnumSet.allOf(ActionOnItemUseAbility.PhaseType.class), 0));
        }

        public boolean matches(DataContext context, EnumSet<ActionOnItemUseAbility.PhaseType> phase, PriorityPhase priorityPhase) {
            return !Collections.disjoint(this.phase, phase)
                    && priorityPhase.test(this.priority)
                    && (this.itemConditions.isEmpty() || ItemCondition.checkConditions(this.itemConditions, context));
        }

        public void runActions(DataContext context) {
            if (!this.itemActions.isEmpty()) ItemAction.runList(this.itemActions, context);
        }
    }

}