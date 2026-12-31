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
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class BlockBrokenTrigger extends SimpleCriterionTrigger<BlockBrokenTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, DataContext context, boolean harvestedSuccessfully) {
        this.trigger(player, new Matcher(context, harvestedSuccessfully));
    }

    private record Matcher(DataContext context, boolean harvestedSuccessfully) implements Predicate<TriggerInstance> {

        @Override
        public boolean test(TriggerInstance instance) {
            if (!instance.matches(this.context, this.harvestedSuccessfully)) {
                return false;
            }

            instance.runActions(this.context);
            return true;
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, List<BlockCondition> blockConditions, List<BlockAction> blockActions, BooleanValueHolder onlyWhenHarvested) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(TriggerInstance::blockConditions),
                BlockAction.LIST_CODEC.optionalFieldOf("block_actions", List.of()).forGetter(TriggerInstance::blockActions),
                BooleanValueHolder.CODEC.optionalFieldOf("only_when_harvested", BooleanValueHolder.FALSE).forGetter(TriggerInstance::onlyWhenHarvested)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> blockBroken() {
            return KryptoniteCriteriaTriggers.BLOCK_BROKEN.get().createCriterion(new TriggerInstance(Optional.empty(), List.of(), List.of(), BooleanValueHolder.FALSE));
        }

        public boolean matches(DataContext context, boolean harvestedSuccessfully) {
            if (this.onlyWhenHarvested.get(context) && !harvestedSuccessfully) return false;

            return this.blockConditions.isEmpty() || BlockCondition.checkConditions(this.blockConditions, context);
        }

        public void runActions(DataContext context) {
            if (!this.blockActions.isEmpty()) BlockAction.runList(this.blockActions, context);
        }
    }

}