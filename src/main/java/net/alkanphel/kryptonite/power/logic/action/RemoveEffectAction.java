package net.alkanphel.kryptonite.power.logic.action;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteActionSerializers;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.ActionSerializer;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.List;
import java.util.Optional;

public class RemoveEffectAction extends Action {

    public static final MapCodec<RemoveEffectAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            PalladiumHolderSet.codec(Registries.MOB_EFFECT).optionalFieldOf("effects").forGetter(a -> a.effect)
    ).apply(instance, RemoveEffectAction::new));

    public final Optional<PalladiumHolderSet<MobEffect>> effect;

    public RemoveEffectAction(Optional<PalladiumHolderSet<MobEffect>> effect) {
        this.effect = effect;
    }

    @Override
    protected boolean execute(DataContext context) {
        var entity = context.getLivingEntity();

        if (entity == null || entity.level().isClientSide()) {
            return false;
        }

        List<Holder<MobEffect>> effects = this.effect
                .map(set -> set.resolve(entity.registryAccess()))
                .orElse(List.of());

        if (effects.isEmpty()) {
            return entity.removeAllEffects();
        }

        boolean removed = false;

        for (Holder<MobEffect> effect : effects) {
            if (entity.removeEffect(effect)) {
                removed = true;
            }
        }

        return removed;
    }

    @Override
    public ActionSerializer<?> getSerializer() {
        return KryptoniteActionSerializers.REMOVE_EFFECT.get();
    }

    public static class Serializer extends ActionSerializer<RemoveEffectAction> {

        @Override
        public MapCodec<RemoveEffectAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Action, RemoveEffectAction> builder, HolderLookup.Provider provider) {
            builder.setName("Remove Effect")
                    .setDescription("Removes mob effects from the entity.")
                    .addOptional("effects", TYPE_MOB_EFFECT_TYPE_HOLDER_SET, "IDs or tags of the effects to remove. If no effects are specified, all effects are removed.")
                    .addExampleObject(new RemoveEffectAction(Optional.empty()))
                    .addExampleObject(new RemoveEffectAction(Optional.of(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.MOB_EFFECT, Identifier.withDefaultNamespace("poison"))))))));
        }
    }

}