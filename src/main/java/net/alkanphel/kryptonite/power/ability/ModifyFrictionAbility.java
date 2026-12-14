package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.List;

public class ModifyFrictionAbility extends Ability {

    public static final MapCodec<ModifyFrictionAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.fieldOf("modifiers").forGetter(a -> a.modifiers),
            BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(a -> a.blockCondition),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyFrictionAbility::new));

    public final List<KryptoniteModifiers.ValueModifier> modifiers;
    public final List<BlockCondition> blockCondition;

    public ModifyFrictionAbility(List<KryptoniteModifiers.ValueModifier> modifiers, List<BlockCondition> blockCondition, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.modifiers = modifiers;
        this.blockCondition = blockCondition;
    }

    public boolean doesApply(DataContext context) {
        return blockCondition.isEmpty() || BlockCondition.checkConditions(blockCondition, context);
    }

    public float applyModifiers(float friction, AbilityInstance<?> instance, LivingEntity entity) {
        if (modifiers.isEmpty()) {
            return friction;
        }

        return KryptoniteModifiers.applyModifiers(friction, modifiers, DataContext.forAbility(entity, instance));
    }

    public static float modifyFriction(LivingEntity entity, DataContext context, float originalFriction) {
        float friction = originalFriction;

        for (AbilityInstance<ModifyFrictionAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_FRICTION.get())) {
            DataContext abilityContext = KryptoniteDataContext.withSavedBlockPosition(DataContext.forAbility(entity, instance), context.getLevel(), context.getBlockPos());

            if (instance.getAbility().doesApply(abilityContext)) {
                friction = instance.getAbility().applyModifiers(friction, instance, entity);
            }
        }

        return friction;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_FRICTION.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyFrictionAbility> {

        @Override
        public MapCodec<ModifyFrictionAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyFrictionAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies the friction of blocks for the entity that has this ability.")
                    .add("modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to the friction.")
                    .addOptional("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) the blocks must meet for the modifiers to apply.")
                    .addExampleObject(new ModifyFrictionAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0.75), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}