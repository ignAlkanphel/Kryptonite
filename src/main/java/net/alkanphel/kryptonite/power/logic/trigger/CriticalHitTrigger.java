package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class CriticalHitTrigger extends SimpleCriterionTrigger<CriticalHitTrigger.TriggerInstance> {

    @Override
    public @NotNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, Entity target) {
        LootContext targetContext = EntityPredicate.createContext(player, target);
        this.trigger(player, instance -> instance.matches(targetContext));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> target) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("target").forGetter(TriggerInstance::target)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> criticalHit() {
            return KryptoniteCriteriaTriggers.CRITICAL_HIT.get().createCriterion(new TriggerInstance(Optional.empty(), Optional.empty()));
        }

        public static Criterion<TriggerInstance> criticalHit(Optional<EntityPredicate> target) {
            return KryptoniteCriteriaTriggers.CRITICAL_HIT.get().createCriterion(new TriggerInstance(Optional.empty(), EntityPredicate.wrap(target)));
        }

        public boolean matches(LootContext target) {
            return this.target.isEmpty() || this.target.get().matches(target);
        }

        @Override
        public void validate(ValidationContextSource validator) {
            SimpleCriterionTrigger.SimpleInstance.super.validate(validator);
            Validatable.validate(validator.entityContext(), "target", this.target);
        }
    }

}