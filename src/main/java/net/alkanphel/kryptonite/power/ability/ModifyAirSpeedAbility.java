package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.List;

public class ModifyAirSpeedAbility extends Ability {

    public static final MapCodec<ModifyAirSpeedAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("modifiers", List.of()).forGetter(a -> a.modifiers),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyAirSpeedAbility::new));

    public final List<KryptoniteModifiers.ValueModifier> modifiers;

    public ModifyAirSpeedAbility(List<KryptoniteModifiers.ValueModifier> modifiers, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.modifiers = modifiers;
    }

    public float applyModifiers(float airSpeed, AbilityInstance<?> instance, LivingEntity entity) {
        return Math.max(0F, KryptoniteModifiers.applyModifiers(airSpeed, modifiers, DataContext.forAbility(entity, instance)));
    }

    public static float modifyAirSpeed(LivingEntity entity, float originalAirSpeed) {
        float airSpeed = originalAirSpeed;

        for (AbilityInstance<ModifyAirSpeedAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_AIR_SPEED.get())) {
            airSpeed = instance.getAbility().applyModifiers(airSpeed, instance, entity);
        }

        return airSpeed;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_AIR_SPEED.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyAirSpeedAbility> {

        @Override
        public MapCodec<ModifyAirSpeedAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyAirSpeedAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies the air speed (speed at which you move in the air) for the entity that has this ability.")
                    .addOptional("modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) to apply to the air speed.")
                    .addExampleObject(new ModifyAirSpeedAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(1.5), KryptoniteModifiers.Operation.MULTIPLY_TOTAL_MULTIPLICATIVE)), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}