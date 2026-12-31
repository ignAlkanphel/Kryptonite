package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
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

public class FarmlandTrampleTrigger extends SimpleCriterionTrigger<FarmlandTrampleTrigger.TriggerInstance> {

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
            return instance.matches(this.context);
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, List<BlockCondition> blockConditions) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(TriggerInstance::blockConditions)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> farmlandTrample() {
            return KryptoniteCriteriaTriggers.FARMLAND_TRAMPLE.get().createCriterion(new TriggerInstance(Optional.empty(), List.of()));
        }

        public boolean matches(DataContext context) {
            return this.blockConditions.isEmpty() || BlockCondition.checkConditions(this.blockConditions, context);
        }
    }

}