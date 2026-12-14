package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemCondition;
import net.alkanphel.kryptonite.util.apoli.ability.InteractionPrioritizedAbility;
import net.alkanphel.kryptonite.util.apoli.ability.InteractionResultUtil;
import net.alkanphel.kryptonite.util.apoli.ability.PriorityPhase;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.RunCommandAction;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.condition.TrueCondition;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityProperties;
import net.threetag.palladium.power.ability.AbilitySerializer;
import net.threetag.palladium.power.ability.AbilityStateManager;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.ParsedCommands;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ActionOnEntityUseAbility extends InteractionPrioritizedAbility {

    public static final MapCodec<ActionOnEntityUseAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TargetUsed.CODEC.optionalFieldOf("target_used", TargetUsed.SOURCE).forGetter(a -> a.targetUsed),
            Action.LIST_CODEC.optionalFieldOf("target_actions", List.of()).forGetter(a -> a.targetAction),
            Condition.CODEC.optionalFieldOf("target_conditions", TrueCondition.INSTANCE).forGetter(a -> a.targetCondition),
            InteractionPrioritizedFields.CODEC.forGetter(a -> new InteractionPrioritizedFields(new InteractionFields(a.heldItemCondition, a.heldItemAction, a.resultItemAction, a.resultStack, a.hands, a.interactionResult), a.getPriority())),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, (targetUsed, targetAction, targetCondition, activeFields, properties, state, energyBarUsages) -> {
        InteractionFields interaction = activeFields.interaction();
        return new ActionOnEntityUseAbility(targetUsed, targetAction, targetCondition, interaction.heldItemCondition(), interaction.heldItemAction(), interaction.resultItemAction(), interaction.resultStack(), interaction.hands(), interaction.interactionResult(), activeFields.priority(), properties, state, energyBarUsages);
    }));

    public final TargetUsed targetUsed;
    public final List<Action> targetAction;
    public final Condition targetCondition;

    public ActionOnEntityUseAbility(TargetUsed targetUsed, List<Action> targetAction, Condition targetCondition, List<ItemCondition> heldItemCondition, List<ItemAction> heldItemAction, List<ItemAction> resultItemAction, Optional<ItemStack> resultStack, EnumSet<InteractionHand> hands, InteractionResult interactionResult, int priority, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(heldItemCondition, heldItemAction, resultItemAction, resultStack, hands, interactionResult, priority, properties, conditions, energyBarUsages);
        this.targetUsed = targetUsed;
        this.targetAction = targetAction;
        this.targetCondition = targetCondition;
    }

    public boolean shouldRun(TargetUsed role, Player source, Entity target, InteractionHand hand, DataContext itemContext, PriorityPhase priorityPhase) {
        if (this.targetUsed != role || !priorityPhase.test(this.getPriority()) || !super.shouldRun(hand, itemContext)) {
            return false;
        }

        return targetCondition.test(DataContext.forAffected(target, source, null));
    }

    public InteractionResult runActions(Player source, Entity target, InteractionHand hand) {
        if (!targetAction.isEmpty()) {
            Action.runList(targetAction, DataContext.forAffected(source, target, null));
        }

        performSourceItemStuff(source, hand);

        return this.getInteractionResult();
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.ACTION_ON_ENTITY_USE.get();
    }

    public static class Serializer extends AbilitySerializer<ActionOnEntityUseAbility> {

        @Override
        public MapCodec<ActionOnEntityUseAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ActionOnEntityUseAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Performs actions when a player \"uses\" (right-clicks) an entity. For this ability, the \"source\" is the player performing the interaction & the \"target\" is the entity being interacted with. Which one of them needs to have this ability is determined by \"target_used\".")
                    .addOptional("target_used", SettingType.enumList(TargetUsed.values()), "Determines which entity needs to have this ability. If \"source\", the actions perform when the entity with this ability uses another entity. If \"target\", the actions perform when the entity with this ability is used by a player.", TargetUsed.SOURCE)
                    .addOptional("target_actions", TYPE_ACTION_LIST, "Action(s) performed on the source when an entity is used.")
                    .addOptional("target_conditions", TYPE_CONDITION_LIST, "Condition(s) the target must meet for the actions to perform.")
                    .addOptional("held_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the item used by the source to interact with the target.")
                    .addOptional("held_item_conditions", KryptoniteDocumented.TYPE_ITEM_CONDITION_LIST, "Item condition(s) the item used by the source must meet for the item actions to perform.")
                    .addOptional("result_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the item given to the source.")
                    .addOptional("result_stack", TYPE_ITEM_STACK, "IThe item stack given to the source.")
                    .addOptional("hands", KryptoniteDocumented.TYPE_INTERACTION_HAND, "Determines if this ability should activate if the source used the specified hands.", EnumSet.allOf(InteractionHand.class))
                    .addOptional("interaction_result", KryptoniteDocumented.TYPE_INTERACTION_RESULT, "Used to indicate the result of a certain action.", InteractionResultUtil.InteractionResultType.SUCCESS.name())
                    .addOptional("priority", TYPE_INT, "The run priority of this ability. Higher priorities of this ability run first.", 0)
                    .addExampleObject(new ActionOnEntityUseAbility(TargetUsed.SOURCE, List.of(), TrueCondition.INSTANCE, List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ActionOnEntityUseAbility(TargetUsed.TARGET, List.of(new RunCommandAction(new ParsedCommands("title @s actionbar {\"text\": \"Action on source when interacting with entity!\", \"color\": \"red\"}"))), TrueCondition.INSTANCE, List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

    public enum TargetUsed implements StringRepresentable {
        SOURCE, // action on entity use
        TARGET; // action on being used

        public static final Codec<TargetUsed> CODEC = StringRepresentable.fromEnum(TargetUsed::values);

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

}