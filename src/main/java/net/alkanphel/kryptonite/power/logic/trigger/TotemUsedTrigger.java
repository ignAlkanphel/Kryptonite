package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageCondition;
import net.alkanphel.kryptonite.util.KryptoniteCodecs;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.threetag.palladium.logic.context.DataContext;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class TotemUsedTrigger extends SimpleCriterionTrigger<TotemUsedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, DataContext context, InteractionHand hand) {
        this.trigger(player, new Matcher(context, hand));
    }

    private record Matcher(DataContext context, InteractionHand hand) implements Predicate<TriggerInstance> {

        @Override
        public boolean test(TriggerInstance instance) {
            return instance.matches(this.context, this.hand);
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, List<DamageCondition> damageConditions, EnumSet<InteractionHand> hands) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                DamageCondition.LIST_CODEC.optionalFieldOf("damage_conditions", List.of()).forGetter(TriggerInstance::damageConditions),
                KryptoniteCodecs.HAND_CODEC.listOf().xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("hands", EnumSet.allOf(InteractionHand.class)).forGetter(TriggerInstance::hands)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> totemUsed() {
            return KryptoniteCriteriaTriggers.TOTEM_USED.get().createCriterion(new TriggerInstance(Optional.empty(), List.of(), EnumSet.allOf(InteractionHand.class)));
        }

        public boolean matches(DataContext context, InteractionHand hand) {
            return this.hands.contains(hand) && (this.damageConditions.isEmpty() || DamageCondition.checkConditions(this.damageConditions, context));
        }
    }

}