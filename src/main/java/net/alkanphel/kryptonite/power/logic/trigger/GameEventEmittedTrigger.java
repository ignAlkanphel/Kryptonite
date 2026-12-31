package net.alkanphel.kryptonite.power.logic.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gameevent.GameEvent;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.Optional;
import java.util.function.Predicate;

public class GameEventEmittedTrigger extends SimpleCriterionTrigger<GameEventEmittedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, DataContext context, Holder<GameEvent> event) {
        this.trigger(player, new Matcher(context, event));
    }

    private record Matcher(DataContext context, Holder<GameEvent> event) implements Predicate<TriggerInstance> {

        @Override
        public boolean test(TriggerInstance instance) {
            return instance.matches(this.context, this.event);
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, PalladiumHolderSet<GameEvent> gameEvents) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                PalladiumHolderSet.codec(Registries.GAME_EVENT).optionalFieldOf("game_events", PalladiumHolderSet.direct(HolderSet.empty())).forGetter(TriggerInstance::gameEvents)
        ).apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> gameEventEmitted() {
            return KryptoniteCriteriaTriggers.GAME_EVENT_EMITTED.get().createCriterion(new TriggerInstance(Optional.empty(), PalladiumHolderSet.direct(HolderSet.empty())));
        }

        public boolean matches(DataContext context, Holder<GameEvent> event) {
            return this.gameEvents.resolve(context.getEntity().registryAccess()).contains(event);
        }
    }

}