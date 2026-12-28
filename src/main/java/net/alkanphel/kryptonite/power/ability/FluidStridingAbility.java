package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteSettingType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.logic.value.holder.FloatValueHolder;
import net.threetag.palladium.logic.value.holder.IntValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.Collections;
import java.util.List;

public class FluidStridingAbility extends Ability {

    public static final MapCodec<FluidStridingAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.compactListCodec(TagKey.hashedCodec(Registries.FLUID)).optionalFieldOf("fluid_tag", Collections.singletonList(FluidTags.WATER)).forGetter(ab -> ab.fluidTags),
            IntValueHolder.codec(ExtraCodecs.POSITIVE_INT, 1, 16).optionalFieldOf("collision_height", new IntValueHolder(8)).forGetter(ab -> ab.collisionHeight),
            BooleanValueHolder.CODEC.optionalFieldOf("float", BooleanValueHolder.TRUE).forGetter(ab -> ab.floating),
            FloatValueHolder.CODEC.optionalFieldOf("float_speed", new FloatValueHolder(0.5F)).forGetter(ab -> ab.floatSpeed),
            FloatValueHolder.CODEC.optionalFieldOf("float_strength", new FloatValueHolder(0.05F)).forGetter(ab -> ab.floatStrength),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, FluidStridingAbility::new));

    public final List<TagKey<Fluid>> fluidTags;
    public final IntValueHolder collisionHeight;
    public final BooleanValueHolder floating;
    public final FloatValueHolder floatSpeed;
    public final FloatValueHolder floatStrength;

    public FluidStridingAbility(List<TagKey<Fluid>> fluidTags, IntValueHolder collisionHeight, BooleanValueHolder floating, FloatValueHolder floatSpeed, FloatValueHolder floatStrength, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(properties, conditions, energyBarUsages);
        this.fluidTags = fluidTags;
        this.collisionHeight = collisionHeight;
        this.floating = floating;
        this.floatSpeed = floatSpeed;
        this.floatStrength = floatStrength;
    }

    public boolean matchesFluid(FluidState fluid) {
        return this.fluidTags.stream().anyMatch(fluid::is);
    }

    public boolean isSubmergedInFluid(LivingEntity entity) {
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getBoundingBox().minY, entity.getZ());
        return this.matchesFluidAt(entity, pos);
    }

    public boolean matchesFluidAt(LivingEntity entity, BlockPos pos) {
        return this.matchesFluid(entity.level().getFluidState(pos));
    }

    public VoxelShape getLiquidCollisionShape(LivingEntity entity, AbilityInstance<?> instance) {
        return Block.column(16.0, 0.0, this.collisionHeight.get(DataContext.forAbility(entity, instance)));
    }

    public static boolean canWalkOn(LivingEntity entity, FluidState fluid) {
        return AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.FLUID_STRIDING.get())
                .stream()
                .anyMatch(instance -> instance.getAbility().matchesFluid(fluid));
    }

    public static boolean isFloating(LivingEntity entity) {
        return AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.FLUID_STRIDING.get())
                .stream()
                .anyMatch(instance -> instance.getAbility().isSubmergedInFluid(entity) && instance.getAbility().floating.get(DataContext.forAbility(entity, instance)));
    }

    public static boolean isFluidAt(LivingEntity entity, BlockPos pos) {
        return AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.FLUID_STRIDING.get())
                .stream()
                .anyMatch(instance -> instance.getAbility().matchesFluidAt(entity, pos));
    }

    public static VoxelShape getLiquidCollisionShape(LivingEntity entity, FluidState fluid) {
        return AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.FLUID_STRIDING.get())
                .stream()
                .filter(instance -> instance.getAbility().matchesFluid(fluid))
                .map(instance -> instance.getAbility().getLiquidCollisionShape(entity, instance))
                .findFirst()
                .orElse(Block.column(16.0, 0.0, 16.0));
    }

    public static float getFloatSpeed(LivingEntity entity) {
        float speed = 1.0F;

        for (AbilityInstance<FluidStridingAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.FLUID_STRIDING.get())) {
            FluidStridingAbility ability = instance.getAbility();
            DataContext context = DataContext.forAbility(entity, instance);

            if (ability.isSubmergedInFluid(entity) && ability.floating.get(context)) {
                speed *= ability.floatSpeed.get(context);
            }
        }

        return speed;
    }

    public static float getFloatStrength(LivingEntity entity) {
        float strength = 0.0F;

        for (AbilityInstance<FluidStridingAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.FLUID_STRIDING.get())) {
            FluidStridingAbility ability = instance.getAbility();
            DataContext context = DataContext.forAbility(entity, instance);

            if (ability.isSubmergedInFluid(entity) && ability.floating.get(context)) {
                strength += ability.floatStrength.get(context);
            }
        }

        return strength;
    }

    @Override
    public AbilitySerializer<FluidStridingAbility> getSerializer() {
        return KryptoniteAbilitySerializers.FLUID_STRIDING.get();
    }

    public static class Serializer extends AbilitySerializer<FluidStridingAbility> {

        @Override
        public MapCodec<FluidStridingAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, FluidStridingAbility> builder, net.minecraft.core.HolderLookup.Provider provider) {
            builder.setDescription("Allows the entity to walk on specified fluids and float upwards while submerged just like a strider.")
                    .addOptional("fluid_tag", SettingType.listOrPrimitive(TYPE_FLUID_TAG), "The fluid tag(s) the entity can walk on and float in.", FluidTags.WATER.location().toString())
                    .addOptional("collision_height", KryptoniteSettingType.intValueRange(1, 16), "How high entities stand above the bottom of the fluid block.", 8)
                    .addOptional("float", TYPE_BOOLEAN_VALUE, "If the entity floats upwards while submerged in the fluid.", true)
                    .addOptional("float_speed", TYPE_FLOAT_VALUE, "The multiplier applied to the entity's movement while floating upward. Stacks multiplicatively with other ability instances.", 0.5F)
                    .addOptional("float_strength", TYPE_FLOAT_VALUE, "The upward force added to the entity's movement while floating upward. Stacks additively with other ability instances.", 0.05F)
                    .addExampleObject(new FluidStridingAbility(List.of(FluidTags.LAVA), new IntValueHolder(8), BooleanValueHolder.FALSE, new FloatValueHolder(0.5F), new FloatValueHolder(0.05F), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}