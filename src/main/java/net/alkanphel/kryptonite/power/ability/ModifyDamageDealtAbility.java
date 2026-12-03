package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageCondition;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.condition.*;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.List;

public class ModifyDamageDealtAbility extends Ability {

    public static final MapCodec<ModifyDamageDealtAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("modifiers", List.of()).forGetter(a -> a.modifiers),
            Action.LIST_CODEC.optionalFieldOf("target_actions", List.of()).forGetter(a -> a.targetAction),
            Condition.CODEC.optionalFieldOf("target_conditions", TrueCondition.INSTANCE).forGetter(a -> a.targetCondition),
            DamageCondition.LIST_CODEC.optionalFieldOf("damage_conditions", List.of()).forGetter(a -> a.damageCondition),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyDamageDealtAbility::new));

    public final List<KryptoniteModifiers.ValueModifier> modifiers;
    public final List<Action> targetAction;
    public final Condition targetCondition;
    public final List<DamageCondition> damageCondition;

    public ModifyDamageDealtAbility(List<KryptoniteModifiers.ValueModifier> modifiers, List<Action> targetAction, Condition targetCondition, List<DamageCondition> damageCondition, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.modifiers = modifiers;
        this.targetAction = targetAction;
        this.targetCondition = targetCondition;
        this.damageCondition = damageCondition;
    }

    public boolean doesApply(DamageSource damageSource, float damageAmount, Entity source, Entity target, AbilityInstance<?> instance) {
        return DamageCondition.checkConditions(damageCondition, damageSource, damageAmount)
                && targetCondition.test(DataContext.forAffected(target, source, instance));
    }

    public void runActions(Entity source, Entity target, AbilityInstance<?> instance) {
        if (!targetAction.isEmpty()) Action.runList(targetAction, DataContext.forAffected(target, source, instance));
    }

    public float applyModifiers(float damage, AbilityInstance<?> instance, LivingEntity source) {
        if (modifiers.isEmpty()) return damage;
        return Math.max(0F, KryptoniteModifiers.applyModifiers(damage, modifiers, DataContext.forAbility(source, instance)));
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_DAMAGE_DEALT.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyDamageDealtAbility> {

        @Override
        public MapCodec<ModifyDamageDealtAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyDamageDealtAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies the amount of damage the entity that has this ability deals. For this ability, the \"source\" is the entity that dealt the damage & the \"target\" is the entity that was hit.")
                    .add("modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to the damage dealt by the source.")
                    .addOptional("target_actions", TYPE_ACTION_LIST, "Action(s) performed on the target when the damage is modified.")
                    .addOptional("target_conditions", TYPE_CONDITION_LIST, "Condition(s) the target must meet for the modifiers and actions to apply.")
                    .addOptional("damage_conditions", KryptoniteDocumented.TYPE_DAMAGE_CONDITION_LIST, "Damage condition(s) the damage dealt must meet for the modifiers and actions to apply.")
                    .addExampleObject(new ModifyDamageDealtAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(1), KryptoniteModifiers.Operation.SET_TOTAL)), List.of(), TrueCondition.INSTANCE, List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyDamageDealtAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(4), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(), TrueCondition.INSTANCE, List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyDamageDealtAbility(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-1), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE)), List.of(), new AndCondition(List.of(new TamedCondition(), new EntityTypeCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("wolf")))))))), List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}