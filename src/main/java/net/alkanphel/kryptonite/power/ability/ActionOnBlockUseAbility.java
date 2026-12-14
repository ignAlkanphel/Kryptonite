package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.action.block.BreakBlockAction;
import net.alkanphel.kryptonite.power.logic.action.block.ModifyStateBlockAction;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.condition.block.BlockBlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.BlockStateBlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.NbtBlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.alkanphel.kryptonite.util.apoli.BlockUsePhase;
import net.alkanphel.kryptonite.util.apoli.ability.InteractionPrioritizedAbility;
import net.alkanphel.kryptonite.util.apoli.ability.InteractionResultUtil;
import net.alkanphel.kryptonite.util.apoli.ability.PriorityPhase;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.RunCommandAction;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityProperties;
import net.threetag.palladium.power.ability.AbilitySerializer;
import net.threetag.palladium.power.ability.AbilityStateManager;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;
import net.threetag.palladium.util.ParsedCommands;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class ActionOnBlockUseAbility extends InteractionPrioritizedAbility {

    public static final MapCodec<ActionOnBlockUseAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Action.LIST_CODEC.optionalFieldOf("actions", List.of()).forGetter(a -> a.action),
            BlockAction.LIST_CODEC.optionalFieldOf("block_actions", List.of()).forGetter(a -> a.blockAction),
            BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(a -> a.blockCondition),
            BlockUsePhase.CODEC.listOf().xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("use_phases", EnumSet.allOf(BlockUsePhase.class)).forGetter(a -> a.usePhases),
            Direction.CODEC.listOf().xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("directions", EnumSet.allOf(Direction.class)).forGetter(a -> a.directions),
            InteractionPrioritizedFields.CODEC.forGetter(a -> new InteractionPrioritizedFields(new InteractionFields(a.heldItemCondition, a.heldItemAction, a.resultItemAction, a.resultStack, a.hands, a.interactionResult), a.getPriority())),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, (action, blockAction, blockCondition, usePhases, directions, activeFields, properties, state, energyBarUsages) -> {
        InteractionFields interaction = activeFields.interaction();
        return new ActionOnBlockUseAbility(action, blockAction, blockCondition, usePhases, directions, interaction.heldItemAction(), interaction.heldItemCondition(), interaction.resultItemAction(), interaction.resultStack(), interaction.hands(), interaction.interactionResult(), activeFields.priority(), properties, state, energyBarUsages);
    }));

    public final List<Action> action;
    public final List<BlockAction> blockAction;
    public final List<BlockCondition> blockCondition;
    public final EnumSet<BlockUsePhase> usePhases;
    public final EnumSet<Direction> directions;

    public ActionOnBlockUseAbility(List<Action> action, List<BlockAction> blockAction, List<BlockCondition> blockCondition, EnumSet<BlockUsePhase> usePhases, EnumSet<Direction> directions, List<ItemAction> heldItemAction, List<ItemCondition> heldItemCondition, List<ItemAction> resultItemAction, Optional<ItemStack> resultStack, EnumSet<InteractionHand> hands, InteractionResult interactionResult, int priority, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(heldItemCondition, heldItemAction, resultItemAction, resultStack, hands, interactionResult, priority, properties, conditions, energyBarUsages);
        this.action = action;
        this.blockAction = blockAction;
        this.blockCondition = blockCondition;
        this.usePhases = usePhases;
        this.directions = directions;
    }

    public boolean shouldRun(DataContext context, BlockUsePhase usePhase, PriorityPhase priorityPhase, InteractionHand hand, BlockHitResult hitResult) {
        if (!priorityPhase.test(this.getPriority()) || !usePhases.contains(usePhase) || !directions.contains(hitResult.getDirection()) || !super.shouldRun(hand, context)) {
            return false;
        }

        DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(context, context.getLivingEntity().level(), hitResult.getBlockPos());
        return blockCondition.isEmpty() || BlockCondition.checkConditions(blockCondition, blockContext);
    }

    public InteractionResult runActions(DataContext context, BlockHitResult hitResult, InteractionHand hand) {
        LivingEntity entity = context.getLivingEntity();
        Level level = entity.level();

        if (!blockAction.isEmpty()) {
            DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(context, level, hitResult.getBlockPos()).copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.of(hitResult.getDirection()));
            BlockAction.runList(blockAction, blockContext);
        }

        if (!action.isEmpty() && level instanceof ServerLevel) {
            Action.runList(action, DataContext.forEntity(entity));
        }

        if (entity instanceof Player player) {
            performSourceItemStuff(player, hand);
        }

        return getInteractionResult();
    }

    public static InteractionResult interactionResultHelper(List<ActionOnBlockUseAbility> abilities, DataContext context, BlockHitResult hitResult, InteractionHand hand, Player player) {
        for (ActionOnBlockUseAbility ability : abilities) {
            InteractionResult result = ability.runActions(context, hitResult, hand);

            if (result != InteractionResult.PASS) {
                if (result.consumesAction()) player.swing(hand);
                return result;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.ACTION_ON_BLOCK_USE.get();
    }

    public static class Serializer extends AbilitySerializer<ActionOnBlockUseAbility> {

        @Override
        public MapCodec<ActionOnBlockUseAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ActionOnBlockUseAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Performs actions when the player that has this ability 'uses' (right-clicks) a block.")
                    .addOptional("actions", TYPE_ACTION_LIST, "Action(s) performed on the player upon them using a block.")
                    .addOptional("block_actions", KryptoniteDocumented.TYPE_BLOCK_ACTION_LIST, "Block action(s) performed on the block the player used.")
                    .addOptional("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) the blocks must meet to be affected.")
                    .addOptional("use_phases", KryptoniteDocumented.TYPE_BLOCK_USE_PHASE, "At which point the actions should be performed/prevented by just simply interacting with a block or using an item to interact with a block.", EnumSet.allOf(BlockUsePhase.class))
                    .addOptional("directions", KryptoniteDocumented.TYPE_DIRECTION, "If the actions should be performed if the player tried to use a block at the specified sides of a block.", EnumSet.allOf(Direction.class))
                    .addOptional("held_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the item the player has used to use a block.")
                    .addOptional("held_item_conditions", KryptoniteDocumented.TYPE_ITEM_CONDITION_LIST, "Item condition(s) the item the player has used to use a block meets.")
                    .addOptional("result_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the item given to the player upon using a block.")
                    .addOptional("result_stack", TYPE_ITEM_STACK, "The item stack given to the player upon using a block.")
                    .addOptional("hands", KryptoniteDocumented.TYPE_INTERACTION_HAND, "If the actions should be performed if the player used the specified hands when using a block.")
                    .addOptional("interaction_result", KryptoniteDocumented.TYPE_INTERACTION_RESULT, "Used to indicate the result of a certain action.", InteractionResultUtil.InteractionResultType.SUCCESS.name())
                    .addOptional("priority", TYPE_INT, "The run priority of this ability. Higher priorities run first, and the first result other than pass stops the rest.", 0)
                    .addExampleObject(new ActionOnBlockUseAbility(List.of(new RunCommandAction(new ParsedCommands("Action on Block Use!"))), List.of(), List.of(), EnumSet.allOf(BlockUsePhase.class), EnumSet.allOf(Direction.class), List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ActionOnBlockUseAbility(List.of(new RunCommandAction(new ParsedCommands("An Iron Block was used, and therefore destroyed!"))), List.of(new BreakBlockAction(BooleanValueHolder.TRUE, BooleanValueHolder.FALSE)), List.of(new BlockBlockCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("iron_block"))))))), EnumSet.allOf(BlockUsePhase.class), EnumSet.allOf(Direction.class), List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ActionOnBlockUseAbility(List.of(new RunCommandAction(new ParsedCommands("This chest was empty, and therefore destroyed!"))), List.of(new BreakBlockAction(BooleanValueHolder.TRUE, BooleanValueHolder.TRUE)), List.of(new BlockBlockCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("chest")))))), new NbtBlockCondition(NbtBlockCondition.addExampleNbtAlt())), EnumSet.allOf(BlockUsePhase.class), EnumSet.allOf(Direction.class), List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ActionOnBlockUseAbility(List.of(new RunCommandAction(new ParsedCommands("This block was water logged, and therefore dried!"))), List.of(new ModifyStateBlockAction("waterlogged", ModifyStateBlockAction.ResourceOperation.SET, Optional.empty(), Optional.of(false), Optional.empty(), BooleanValueHolder.FALSE)), List.of(new BlockStateBlockCondition(BlockStateProperties.WATERLOGGED.getName(), Optional.empty(), Optional.empty(), Optional.of(true), Optional.empty())), EnumSet.allOf(BlockUsePhase.class), EnumSet.allOf(Direction.class), List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}