package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.damage.DamageTypeDamageCondition;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageCondition;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.entity.PlayerSlot;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.condition.*;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.List;

public class ModifyDamageTakenAbility extends Ability {

    public static final MapCodec<ModifyDamageTakenAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("modifiers", List.of()).forGetter(a -> a.modifiers),
            Action.LIST_CODEC.optionalFieldOf("target_actions", List.of()).forGetter(a -> a.targetActions),
            Condition.CODEC.optionalFieldOf("target_conditions", TrueCondition.INSTANCE).forGetter(a -> a.targetConditions),
            DamageCondition.LIST_CODEC.optionalFieldOf("damage_conditions", List.of()).forGetter(a -> a.damageConditions),
            Condition.CODEC.optionalFieldOf("armor_reduction_conditions", FalseCondition.INSTANCE).forGetter(a -> a.armorReductionConditions),
            Condition.CODEC.optionalFieldOf("armor_durability_conditions", FalseCondition.INSTANCE).forGetter(a -> a.armorDurabilityConditions),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyDamageTakenAbility::new));

    public final List<KryptoniteModifiers.ValueModifier> modifiers;
    public final List<Action> targetActions;
    public final Condition targetConditions;
    public final List<DamageCondition> damageConditions;
    public final Condition armorReductionConditions, armorDurabilityConditions;

    public ModifyDamageTakenAbility(List<KryptoniteModifiers.ValueModifier> modifiers, List<Action> targetActions, Condition targetConditions, List<DamageCondition> damageConditions, Condition armorReductionConditions, Condition armorDurabilityConditions, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.modifiers = modifiers;
        this.targetActions = targetActions;
        this.targetConditions = targetConditions;
        this.damageConditions = damageConditions;
        this.armorReductionConditions = armorReductionConditions;
        this.armorDurabilityConditions = armorDurabilityConditions;
    }

    public boolean modifiesArmorReduction() {
        return this.armorReductionConditions != FalseCondition.INSTANCE;
    }

    public boolean shouldArmorReduceDamage(LivingEntity target) {
        return armorReductionConditions.test(DataContext.forEntity(target));
    }

    public boolean modifiesArmorDurability() {
        return this.armorDurabilityConditions != FalseCondition.INSTANCE;
    }

    public boolean shouldArmorLoseDurability(LivingEntity target) {
        return armorDurabilityConditions.test(DataContext.forEntity(target));
    }

    public boolean doesApply(DamageSource damageSource, float damageAmount, Entity target, AbilityInstance<?> instance) {
        Entity source = damageSource.getEntity();

        return DamageCondition.checkConditions(damageConditions, damageSource, damageAmount)
                && (source == null || targetConditions.test(DataContext.forAffected(target, source, instance)));
    }

    public void runActions(Entity source, Entity target, AbilityInstance<?> instance) {
        if (!targetActions.isEmpty()) Action.runList(targetActions, DataContext.forAffected(target, source, instance));
    }

    public float applyModifiers(float damage, AbilityInstance<?> instance, LivingEntity target) {
        if (modifiers.isEmpty()) return damage;

        return Math.max(0F, KryptoniteModifiers.applyModifiers(damage, modifiers, DataContext.forAbility(target, instance)));
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_DAMAGE_TAKEN.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyDamageTakenAbility> {

        @Override
        public MapCodec<ModifyDamageTakenAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyDamageTakenAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies the amount of damage the entity that has this ability takes. For this ability, the \"source\" is the entity that dealt the damage & the \"target\" is the entity that took the damage.")
                    .addOptional("modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to the damage taken by the target.")
                    .addOptional("target_actions", TYPE_ACTION_LIST, "Action(s) performed on the target when the damage is modified.")
                    .addOptional("target_conditions", TYPE_CONDITION_LIST, "Condition(s) the target must meet for the modifiers and actions to apply. Always met if there is no source.")
                    .addOptional("damage_conditions", KryptoniteDocumented.TYPE_DAMAGE_CONDITION_LIST, "Damage condition(s) the damage taken must meet for the modifiers and actions to apply.")
                    .addOptional("armor_reduction_conditions", TYPE_CONDITION_LIST, "Condition(s) the target must meet for its armor to reduce the damage taken. Armor provides no damage reduction otherwise.")
                    .addOptional("armor_durability_conditions", TYPE_CONDITION_LIST, "Condition(s) the target must meet for its armor to lose durability when taking damage. Armor does not lose durability otherwise.")
                    .addExampleObject(new ModifyDamageTakenAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-0.5), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(), TrueCondition.INSTANCE, List.of(), FalseCondition.INSTANCE, FalseCondition.INSTANCE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyDamageTakenAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-0.5), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(), TrueCondition.INSTANCE, List.of(new DamageTypeDamageCondition(PalladiumHolderSet.direct(provider.lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypeTags.IS_PROJECTILE)))), FalseCondition.INSTANCE, FalseCondition.INSTANCE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyDamageTakenAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-1), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(), new AsSourceCondition(List.of(new ItemInSlotCondition(Ingredient.of(Items.NETHERITE_SWORD), PlayerSlot.get(EquipmentSlot.MAINHAND)), new HasEffectCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.MOB_EFFECT, Identifier.withDefaultNamespace("glowing")))))))), List.of(), FalseCondition.INSTANCE, FalseCondition.INSTANCE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}