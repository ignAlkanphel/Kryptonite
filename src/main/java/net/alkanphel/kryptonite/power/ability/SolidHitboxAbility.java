package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.condition.TrueCondition;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SolidHitboxAbility extends Ability {

    public static final MapCodec<SolidHitboxAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BooleanValueHolder.CODEC.optionalFieldOf("pushable", BooleanValueHolder.FALSE).forGetter(a -> a.pushable),
            Condition.CODEC.optionalFieldOf("target_conditions", TrueCondition.INSTANCE).forGetter(a -> a.targetCondition),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, SolidHitboxAbility::new));

    public final BooleanValueHolder pushable;
    public final Condition targetCondition;

    public SolidHitboxAbility(BooleanValueHolder pushable, Condition targetCondition, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.pushable = pushable;
        this.targetCondition = targetCondition;
    }

    public static boolean isSolidFor(Entity target, @Nullable Entity source) {
        if (!(target instanceof LivingEntity living)) return false;

        for (AbilityInstance<SolidHitboxAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.SOLID_HITBOX.get())) {
            if (source == null || instance.getAbility().targetCondition.test(DataContext.forAffected(source, target, instance))) {
                return true;
            }
        }

        return false;
    }

    public static boolean isPushable(Entity target) {
        if (!(target instanceof LivingEntity living)) return true;

        for (AbilityInstance<SolidHitboxAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.SOLID_HITBOX.get())) {
            if (!instance.getAbility().pushable.get(DataContext.forAbility(living, instance))) {
                return false;
            }
        }

        return true;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.SOLID_HITBOX.get();
    }

    public static class Serializer extends AbilitySerializer<SolidHitboxAbility> {

        @Override
        public MapCodec<SolidHitboxAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, SolidHitboxAbility> builder, HolderLookup.Provider provider) {
            builder.setName("Solid Hitbox")
                    .setDescription("Makes the hitbox of the entity solid like a shulker or boat. For this ability, the \"source\" is the entity that has this ability & the \"target\" is the entity colliding.")
                    .addOptional("pushable", TYPE_BOOLEAN, "If the source can still be pushed.", false)
                    .addOptional("target_conditions", TYPE_CONDITION_LIST, "Condition(s) the target must meet to be affected.")
                    .addExampleObject(new SolidHitboxAbility(BooleanValueHolder.FALSE, TrueCondition.INSTANCE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}