package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageCondition;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.AsSourceAction;
import net.threetag.palladium.logic.action.RunCommandAction;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.condition.TrueCondition;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.ParsedCommands;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

public class ModifyKnockbackAbility extends Ability {

    public static final MapCodec<ModifyKnockbackAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ApplyTo.CODEC.optionalFieldOf("apply_to", ApplyTo.OTHER).forGetter(a -> a.applyTo),
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("strength_modifiers", List.of()).forGetter(a -> a.strengthModifiers),
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("ratio_x_modifiers", List.of()).forGetter(a -> a.ratioXModifiers),
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.optionalFieldOf("ratio_z_modifiers", List.of()).forGetter(a -> a.ratioZModifiers),
            Action.LIST_CODEC.optionalFieldOf("target_actions", List.of()).forGetter(a -> a.targetAction),
            Condition.CODEC.optionalFieldOf("target_conditions", TrueCondition.INSTANCE).forGetter(a -> a.targetCondition),
            DamageCondition.LIST_CODEC.optionalFieldOf("damage_conditions", List.of()).forGetter(a -> a.damageCondition),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyKnockbackAbility::new));

    public final ApplyTo applyTo;
    public final List<KryptoniteModifiers.ValueModifier> strengthModifiers, ratioXModifiers, ratioZModifiers;
    public final List<Action> targetAction;
    public final Condition targetCondition;
    public final List<DamageCondition> damageCondition;

    public ModifyKnockbackAbility(ApplyTo applyTo, List<KryptoniteModifiers.ValueModifier> strengthModifiers, List<KryptoniteModifiers.ValueModifier> ratioXModifiers, List<KryptoniteModifiers.ValueModifier> ratioZModifiers, List<Action> targetAction, Condition targetCondition, List<DamageCondition> damageCondition, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.applyTo = applyTo;
        this.strengthModifiers = strengthModifiers;
        this.ratioXModifiers = ratioXModifiers;
        this.ratioZModifiers = ratioZModifiers;
        this.targetAction = targetAction;
        this.targetCondition = targetCondition;
        this.damageCondition = damageCondition;
    }

    public boolean doesApplyToSelf() {
        return applyTo == ApplyTo.SELF;
    }

    public boolean doesApplyToTarget(LivingEntity source, LivingEntity target, DamageSource damageSource, float amount, AbilityInstance<?> instance) {
        if (this.applyTo != ApplyTo.OTHER) return false;
        if (!damageCondition.isEmpty() && !DamageCondition.checkConditions(damageCondition, damageSource, amount)) return false;
        return targetCondition.test(DataContext.forAffected(target, source, instance));
    }

    public void runTargetActions(Entity source, LivingEntity target, AbilityInstance<?> instance) {
        if (!targetAction.isEmpty()) Action.runList(targetAction, DataContext.forAffected(target, source, instance));
    }

    public float applyStrength(float value, LivingEntity owner, AbilityInstance<?> instance) {
        return Math.max(0F, KryptoniteModifiers.applyModifiers(value, strengthModifiers, DataContext.forAbility(owner, instance)));
    }

    public double applyRatioX(double value, LivingEntity owner, AbilityInstance<?> instance) {
        return KryptoniteModifiers.applyModifiers((float) value, ratioXModifiers, DataContext.forAbility(owner, instance));
    }

    public double applyRatioZ(double value, LivingEntity owner, AbilityInstance<?> instance) {
        return KryptoniteModifiers.applyModifiers((float) value, ratioZModifiers, DataContext.forAbility(owner, instance));
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_KNOCKBACK.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyKnockbackAbility> {

        @Override
        public MapCodec<ModifyKnockbackAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyKnockbackAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies knockback dealt or received. For this ability, the \"source\" is the entity that deals knockback & the \"target\" is the entity that receives knockback. For the \"apply_to\" field, \"self\" and \"other\" refer to the entity that has this ability.")
                    .addOptional("apply_to", SettingType.enumList(ApplyTo.values()), "Whether this ability modifies knockback received by the target or knockback dealt to another entity.", ApplyTo.OTHER)
                    .addOptional("strength_modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to knockback strength.")
                    .addOptional("ratio_x_modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to knockback X ratio.")
                    .addOptional("ratio_z_modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to knockback Z ratio.")
                    .addOptional("target_actions", TYPE_ACTION_LIST, "Action(s) performed on the target when it receives knockback.")
                    .addOptional("target_conditions", TYPE_CONDITION_LIST, "Condition(s) the target must meet for the modifiers and actions to apply. Only used with \"other\".")
                    .addOptional("damage_conditions", KryptoniteDocumented.TYPE_DAMAGE_CONDITION_LIST, "Damage condition(s) the incoming damage must meet for the modifiers and actions to apply. Only used with \"other\".")
                    .addExampleObject(new ModifyKnockbackAbility(ApplyTo.SELF, List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(-1), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(), List.of(), List.of(new RunCommandAction(new ParsedCommands("say I cannot be knocked back!"))), TrueCondition.INSTANCE, List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyKnockbackAbility(ApplyTo.SELF, List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0.75), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(new RunCommandAction(new ParsedCommands("say I received increased knockback!"))), TrueCondition.INSTANCE, List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyKnockbackAbility(ApplyTo.OTHER, List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0.75), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0), KryptoniteModifiers.Operation.ADD_BASE_EARLY)), List.of(new RunCommandAction(new ParsedCommands("say I received increased knockback from another entity!")), new AsSourceAction(List.of(new RunCommandAction(new ParsedCommands("say I dealt increased knockback to another entity!"))))), TrueCondition.INSTANCE, List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

    public enum ApplyTo implements StringRepresentable {
        SELF, OTHER;

        public static final Codec<ApplyTo> CODEC = StringRepresentable.fromEnum(ApplyTo::values);

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

}