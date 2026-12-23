package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.KryptoniteConfig;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteSettingType;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.condition.TrueCondition;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.DoubleValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.List;

public class ScareMobsAbility extends Ability {

    public static final MapCodec<ScareMobsAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Condition.CODEC.optionalFieldOf("target_conditions", TrueCondition.INSTANCE).forGetter(a -> a.targetCondition),
            DoubleValueHolder.CODEC.optionalFieldOf("radius", new DoubleValueHolder(6.0)).forGetter(a -> a.radius),
            DoubleValueHolder.CODEC.optionalFieldOf("walk_speed", new DoubleValueHolder(1.0)).forGetter(a -> a.walkSpeed),
            DoubleValueHolder.CODEC.optionalFieldOf("sprint_speed", new DoubleValueHolder(1.5)).forGetter(a -> a.sprintSpeed),
            DoubleValueHolder.CODEC.optionalFieldOf("sprint_distance", new DoubleValueHolder(7.0)).forGetter(a -> a.sprintDistance),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ScareMobsAbility::new));

    public final Condition targetCondition;
    public final DoubleValueHolder radius;
    public final DoubleValueHolder walkSpeed;
    public final DoubleValueHolder sprintSpeed;
    public final DoubleValueHolder sprintDistance;

    public ScareMobsAbility(Condition targetCondition, DoubleValueHolder radius, DoubleValueHolder walkSpeed, DoubleValueHolder sprintSpeed, DoubleValueHolder sprintDistance, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.targetCondition = targetCondition;
        this.radius = radius;
        this.walkSpeed = walkSpeed;
        this.sprintSpeed = sprintSpeed;
        this.sprintDistance = sprintDistance;
    }

    public static double getScareWalkSpeed(LivingEntity source, Mob target) {
        for (AbilityInstance<ScareMobsAbility> instance : AbilityUtil.getEnabledInstances(source, KryptoniteAbilitySerializers.SCARE_MOBS.get())) {
            ScareMobsAbility ability = instance.getAbility();
            DataContext context = DataContext.forAbility(source, instance);
            double radius = ability.radius.get(context);

            if (source.distanceToSqr(target) > radius * radius) continue;
            if (!ability.targetCondition.test(DataContext.forAffected(target, source, instance))) continue;

            return ability.walkSpeed.get(context);
        }

        return 0.0;
    }

    public static double getScareSprintSpeed(LivingEntity source, Mob target) {
        for (AbilityInstance<ScareMobsAbility> instance : AbilityUtil.getEnabledInstances(source, KryptoniteAbilitySerializers.SCARE_MOBS.get())) {
            ScareMobsAbility ability = instance.getAbility();
            DataContext context = DataContext.forAbility(source, instance);
            double radius = ability.radius.get(context);

            if (source.distanceToSqr(target) > radius * radius) continue;
            if (!ability.targetCondition.test(DataContext.forAffected(target, source, instance))) continue;

            return ability.sprintSpeed.get(context);
        }

        return 0.0;
    }

    public static double getScareSprintDistance(LivingEntity source, Mob target) {
        for (AbilityInstance<ScareMobsAbility> instance : AbilityUtil.getEnabledInstances(source, KryptoniteAbilitySerializers.SCARE_MOBS.get())) {
            ScareMobsAbility ability = instance.getAbility();
            DataContext context = DataContext.forAbility(source, instance);
            double radius = ability.radius.get(context);

            if (source.distanceToSqr(target) > radius * radius) continue;
            if (!ability.targetCondition.test(DataContext.forAffected(target, source, instance))) continue;

            return ability.sprintDistance.get(context);
        }

        return 0.0;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.SCARE_MOBS.get();
    }

    public static class Serializer extends AbilitySerializer<ScareMobsAbility> {

        @Override
        public MapCodec<ScareMobsAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ScareMobsAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Makes nearby mobs flee. For this ability, the \"source\" is the entity with this ability & the \"target\" is the scared mob.")
                    .addOptional("target_conditions", TYPE_CONDITION_LIST, "Condition(s) the mobs must meet to be scared.")
                    .addOptional("radius", KryptoniteSettingType.doubleValueRange(0.0, KryptoniteConfig.Server.SCARE_MOBS_SEARCH_RADIUS.get()), "Distance (in blocks) within which mobs are scared.", 6.0)
                    .addOptional("walk_speed", TYPE_DOUBLE_VALUE, "The speed modifier scared mobs use while walking away.", 1.0)
                    .addOptional("sprint_speed", TYPE_DOUBLE_VALUE, "The speed modifier scared mobs use while sprinting away.", 1.5)
                    .addOptional("sprint_distance", KryptoniteSettingType.doubleValueRange(0.0, KryptoniteConfig.Server.SCARE_MOBS_SEARCH_RADIUS.get()), "Distance (in blocks) at which scared mobs switch from walking to sprinting.", 7.0)
                    .addExampleObject(new ScareMobsAbility(TrueCondition.INSTANCE, new DoubleValueHolder(6.0), DoubleValueHolder.ONE, new DoubleValueHolder(1.5), new DoubleValueHolder(7.0), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}