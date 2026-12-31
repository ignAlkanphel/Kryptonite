package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.threetag.palladium.logic.automation.AutomationContextEnricher;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.context.DataContextKeys;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Predicate;

public class AnimalTamedTrigger extends SimpleCriterionTrigger<AnimalTamedTrigger.TriggerInstance> {

    @Override
    public @NotNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, Animal animal) {
        this.trigger(player, new Matcher(player, animal));
    }

    private record Matcher(ServerPlayer player, Animal animal) implements Predicate<TriggerInstance>, AutomationContextEnricher {

        @Override
        public boolean test(TriggerInstance instance) {
            return instance.matches(this.player, this.animal);
        }

        @Override
        public void enrich(DataContext context) {
            context.with(DataContextKeys.SOURCE, this.player)
                    .with(DataContextKeys.TARGET, this.animal);
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> target) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("target").forGetter(TriggerInstance::target)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> animalTamed() {
            return KryptoniteCriteriaTriggers.ANIMAL_TAMED.get().createCriterion(new TriggerInstance(Optional.empty(), Optional.empty()));
        }

        public boolean matches(ServerPlayer player, Animal animal) {
            LootContext targetContext = EntityPredicate.createContext(player, animal);
            return this.target.isEmpty() || this.target.get().matches(targetContext);
        }

        @Override
        public void validate(ValidationContextSource validator) {
            SimpleCriterionTrigger.SimpleInstance.super.validate(validator);
            Validatable.validate(validator.entityContext(), "target", this.target);
        }
    }

}