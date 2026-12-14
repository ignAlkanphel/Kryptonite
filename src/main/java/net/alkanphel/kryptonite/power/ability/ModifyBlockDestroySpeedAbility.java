package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.BlockBlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.List;

public class ModifyBlockDestroySpeedAbility extends Ability {

    public static final MapCodec<ModifyBlockDestroySpeedAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("modifiers", List.of()).forGetter(a -> a.modifiers),
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("hardness_modifiers", List.of()).forGetter(a -> a.hardnessModifiers),
            BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(a -> a.blockCondition),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyBlockDestroySpeedAbility::new));

    public final List<KryptoniteModifiers.ValueModifier> modifiers, hardnessModifiers;
    public final List<BlockCondition> blockCondition;

    public ModifyBlockDestroySpeedAbility(List<KryptoniteModifiers.ValueModifier> modifiers, List<KryptoniteModifiers.ValueModifier> hardnessModifiers, List<BlockCondition> blockCondition, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.modifiers = modifiers;
        this.hardnessModifiers = hardnessModifiers;
        this.blockCondition = blockCondition;
    }

    public boolean doesApply(DataContext context) {
        return blockCondition.isEmpty() || BlockCondition.checkConditions(blockCondition, context);
    }

    public float applySpeedModifiers(float value, AbilityInstance<?> instance, LivingEntity entity) {
        if (modifiers.isEmpty()) return value;
        return KryptoniteModifiers.applyModifiers(value, modifiers, DataContext.forAbility(entity, instance));
    }

    public float applyHardnessModifiers(float value, AbilityInstance<?> instance, LivingEntity entity) {
        if (hardnessModifiers.isEmpty()) return value;
        return KryptoniteModifiers.applyModifiers(value, hardnessModifiers, DataContext.forAbility(entity, instance));
    }

    public static float applySpeedModifiers(float value, LivingEntity entity, BlockPos pos) {
        DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(DataContext.forEntity(entity), entity.level(), pos);

        for (AbilityInstance<ModifyBlockDestroySpeedAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_BLOCK_DESTROY_SPEED.get())) {
            var ability = instance.getAbility();
            if (!ability.doesApply(blockContext)) continue;

            value = ability.applySpeedModifiers(value, instance, entity);
        }

        return value;
    }

    public static float applyHardnessModifiers(float value, LivingEntity entity, BlockPos pos) {
        DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(DataContext.forEntity(entity), entity.level(), pos);

        for (AbilityInstance<ModifyBlockDestroySpeedAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_BLOCK_DESTROY_SPEED.get())) {
            var ability = instance.getAbility();
            if (!ability.doesApply(blockContext)) continue;

            value = ability.applyHardnessModifiers(value, instance, entity);
        }

        return value;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_BLOCK_DESTROY_SPEED.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyBlockDestroySpeedAbility> {

        @Override
        public MapCodec<ModifyBlockDestroySpeedAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyBlockDestroySpeedAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies how fast the player destroys blocks.")
                    .addOptional("modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to the destroy speed of the block.")
                    .addOptional("hardness_modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to the effective destroy speed value of the block while calculating the block's destroy speed.")
                    .addOptional("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) the blocks must meet for the modifiers to apply.")
                    .addExampleObject(new ModifyBlockDestroySpeedAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0.5), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(), List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyBlockDestroySpeedAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0.35), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(), List.of(new BlockBlockCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("stone"))))))), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyBlockDestroySpeedAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-0.9), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-1.0), KryptoniteModifiers.Operation.MAX_TOTAL), new KryptoniteModifiers.ValueModifier(new StaticValue(0.1), KryptoniteModifiers.Operation.MIN_TOTAL)), List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}