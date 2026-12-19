package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.util.KryptoniteCodecs;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.EnumSet;
import java.util.List;

public class ModifyVelocityAbility extends Ability {

    public static final MapCodec<ModifyVelocityAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            KryptoniteCodecs.DIRECTION_AXIS_CODEC.optionalFieldOf("axes", EnumSet.allOf(Direction.Axis.class)).forGetter(a -> a.axes),
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("modifiers", List.of()).forGetter(a -> a.modifiers),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyVelocityAbility::new));

    public final EnumSet<Direction.Axis> axes;
    public final List<KryptoniteModifiers.ValueModifier> modifiers;

    public ModifyVelocityAbility(EnumSet<Direction.Axis> axes, List<KryptoniteModifiers.ValueModifier> modifiers, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.axes = axes;
        this.modifiers = modifiers;
    }

    public boolean doesApply(Direction.Axis axis) {
        return axes.contains(axis);
    }

    public double applyModifiers(double velocity, AbilityInstance<?> instance, LivingEntity entity) {
        return KryptoniteModifiers.applyModifiers(velocity, modifiers, DataContext.forAbility(entity, instance));
    }

    public static double modifyVelocity(LivingEntity entity, Direction.Axis axis, double originalVelocity) {
        double velocity = originalVelocity;

        for (AbilityInstance<ModifyVelocityAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_VELOCITY.get())) {
            if (instance.getAbility().doesApply(axis)) {
                velocity = instance.getAbility().applyModifiers(velocity, instance, entity);
            }
        }

        return velocity;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_VELOCITY.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyVelocityAbility> {

        @Override
        public MapCodec<ModifyVelocityAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyVelocityAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies movement velocity for the entity that has this ability.")
                    .addOptional("axes", KryptoniteDocumented.TYPE_DIRECTION_AXES, "The axes on which to modify velocity.", EnumSet.allOf(Direction.Axis.class))
                    .addOptional("modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) to apply to velocity.")
                    .addExampleObject(new ModifyVelocityAbility(EnumSet.allOf(Direction.Axis.class), List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(1.5), KryptoniteModifiers.Operation.MULTIPLY_TOTAL_MULTIPLICATIVE)), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyVelocityAbility(EnumSet.allOf(Direction.Axis.class), List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-2), KryptoniteModifiers.Operation.MULTIPLY_TOTAL_MULTIPLICATIVE)), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}