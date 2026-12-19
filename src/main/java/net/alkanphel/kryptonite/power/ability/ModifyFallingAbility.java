package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.List;

public class ModifyFallingAbility extends Ability {

    public static final MapCodec<ModifyFallingAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Value.NUMBER_CODEC.fieldOf("velocity").forGetter(a -> a.velocity),
            BooleanValueHolder.CODEC.optionalFieldOf("fall_damage", BooleanValueHolder.FALSE).forGetter(a -> a.fallDamage),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyFallingAbility::new));

    public final Value velocity;
    public final BooleanValueHolder fallDamage;

    public ModifyFallingAbility(Value velocity, BooleanValueHolder fallDamage, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.velocity = velocity;
        this.fallDamage = fallDamage;
    }

    @Override
    public boolean tick(LivingEntity entity, AbilityInstance<?> abilityInstance, boolean enabled) {
        if (enabled) {
            if (!entity.onGround() && entity.getDeltaMovement().y < 0D) {
                float fallSpeed = modifyFallingSpeed(entity, (float) entity.getDeltaMovement().y);
                entity.setDeltaMovement(entity.getDeltaMovement().x, fallSpeed, entity.getDeltaMovement().z);
            }

            if (!isFallDamageAllowed(entity)) {
                entity.fallDistance = 0F;
            }
        }

        return super.tick(entity, abilityInstance, enabled);
    }

    public float applyFallingSpeed(float fallSpeed, AbilityInstance<?> instance, LivingEntity entity) {
        return fallSpeed * velocity.getAsFloat(DataContext.forAbility(entity, instance));
    }

    public static float modifyFallingSpeed(LivingEntity entity, float originalFallSpeed) {
        float fallSpeed = originalFallSpeed;

        for (AbilityInstance<ModifyFallingAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_FALLING.get())) {
            fallSpeed = instance.getAbility().applyFallingSpeed(fallSpeed, instance, entity);
        }

        return fallSpeed;
    }

    public static boolean isFallDamageAllowed(LivingEntity entity) {
        for (AbilityInstance<ModifyFallingAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_FALLING.get())) {
            if (!instance.getAbility().fallDamage.get(DataContext.forAbility(entity, instance))) {
                return false;
            }
        }

        return true;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_FALLING.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyFallingAbility> {

        @Override
        public MapCodec<ModifyFallingAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyFallingAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies the falling speed of the entity that has this ability.")
                    .addOptional("velocity", TYPE_VALUE, "The multiplier applied to the entity's downward velocity each tick.")
                    .addOptional("fall_damage", TYPE_BOOLEAN_VALUE, "If the entity should take fall damage.", false)
                    .addExampleObject(new ModifyFallingAbility(new StaticValue(0.6F), BooleanValueHolder.FALSE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}