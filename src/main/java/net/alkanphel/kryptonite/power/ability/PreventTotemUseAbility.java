package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.damage.DamageEntityDamageCondition;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageCondition;
import net.alkanphel.kryptonite.util.KryptoniteCodecs;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.RunCommandAction;
import net.threetag.palladium.logic.condition.EntityTypeCondition;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;
import net.threetag.palladium.util.ParsedCommands;

import java.util.EnumSet;
import java.util.List;

public class PreventTotemUseAbility extends Ability {

    public static final MapCodec<PreventTotemUseAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Action.LIST_CODEC.optionalFieldOf("actions", List.of()).forGetter(a -> a.action),
            DamageCondition.LIST_CODEC.optionalFieldOf("damage_conditions", List.of()).forGetter(a -> a.damageCondition),
            Codec.list(KryptoniteCodecs.HAND_CODEC).xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("hands", EnumSet.allOf(InteractionHand.class)).forGetter(a -> a.hands),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, PreventTotemUseAbility::new));

    public final List<Action> action;
    public final List<DamageCondition> damageCondition;
    public final EnumSet<InteractionHand> hands;

    public PreventTotemUseAbility(List<Action> action, List<DamageCondition> damageCondition, EnumSet<InteractionHand> hands, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.action = action;
        this.damageCondition = damageCondition;
        this.hands = hands;
    }

    public boolean doesApply(DamageSource source, float amount, InteractionHand hand) {
        return hands.contains(hand) && DamageCondition.checkConditions(damageCondition, source, amount);
    }

    public void runActions(LivingEntity entity) {
        if (!action.isEmpty()) Action.runList(action, DataContext.forEntity(entity));
    }

    public static boolean doesPrevent(LivingEntity entity, DamageSource source, float amount, InteractionHand hand) {
        boolean prevented = false;

        for (AbilityInstance<PreventTotemUseAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.PREVENT_TOTEM_USE.get())) {
            if (!instance.getAbility().doesApply(source, amount, hand)) {
                continue;
            }

            instance.getAbility().runActions(entity);
            prevented = true;
        }

        return prevented;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.PREVENT_TOTEM_USE.get();
    }

    public static class Serializer extends AbilitySerializer<PreventTotemUseAbility> {

        @Override
        public MapCodec<PreventTotemUseAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, PreventTotemUseAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Prevents the entity that has this ability from using a Totem of Undying.")
                    .addOptional("actions", TYPE_ACTION_LIST, "Action(s) performed when the totem is prevented.")
                    .addOptional("damage_conditions", KryptoniteDocumented.TYPE_DAMAGE_CONDITION_LIST, "Damage condition(s) the damage must meet for the totem to be prevented.")
                    .addOptional("hands", KryptoniteDocumented.TYPE_INTERACTION_HAND, "Hand(s) the totem must be in.", EnumSet.allOf(InteractionHand.class))
                    .addExampleObject(new PreventTotemUseAbility(List.of(new RunCommandAction(new ParsedCommands("say Prevented the use of a totem!"))), List.of(), EnumSet.allOf(InteractionHand.class), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new PreventTotemUseAbility(List.of(new RunCommandAction(new ParsedCommands("say Prevented totem use because you died via an Iron Golem!"))), List.of(new DamageEntityDamageCondition(DamageEntityDamageCondition.EntitySource.DIRECT, new EntityTypeCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("iron_golem")))))))), EnumSet.allOf(InteractionHand.class), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}