package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.threetag.palladium.logic.context.DataContext;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class FarmlandTrampledTrigger extends SimpleCriterionTrigger<FarmlandTrampledTrigger.TriggerInstance> {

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

    public record TriggerInstance(Optional<ContextAwarePredicate> player, List<BlockCondition> blockCondition, List<BlockAction> blockAction) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(TriggerInstance::blockCondition),
                BlockAction.LIST_CODEC.optionalFieldOf("block_actions", List.of()).forGetter(TriggerInstance::blockAction)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> farmlandTrampled() {
            return KryptoniteCriteriaTriggers.FARMLAND_TRAMPLED.get().createCriterion(new TriggerInstance(Optional.empty(), List.of(), List.of()));
        }

        public boolean matches(DataContext context) {
            return this.blockCondition.isEmpty() || BlockCondition.checkConditions(this.blockCondition, context);
        }

        public void runActions(DataContext context) {
            if (!this.blockAction.isEmpty()) BlockAction.runList(this.blockAction, context);
        }
    }

}