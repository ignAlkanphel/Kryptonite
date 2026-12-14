package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.condition.block.BlockBlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.NbtBlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.alkanphel.kryptonite.util.apoli.BlockUsePhase;
import net.alkanphel.kryptonite.util.apoli.ability.InteractionPrioritizedAbility;
import net.alkanphel.kryptonite.util.apoli.ability.InteractionResultUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.RunCommandAction;
import net.threetag.palladium.logic.context.DataContext;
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

public class PreventBlockUseAbility extends InteractionPrioritizedAbility {

    public static final MapCodec<PreventBlockUseAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Action.LIST_CODEC.optionalFieldOf("actions", List.of()).forGetter(a -> a.action),
            BlockAction.LIST_CODEC.optionalFieldOf("block_actions", List.of()).forGetter(a -> a.blockAction),
            BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(a -> a.blockCondition),
            BlockUsePhase.CODEC.listOf().xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("use_phases", EnumSet.allOf(BlockUsePhase.class)).forGetter(a -> a.usePhases),
            Direction.CODEC.listOf().xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("directions", EnumSet.allOf(Direction.class)).forGetter(a -> a.directions),
            InteractionPrioritizedFields.CODEC.forGetter(a -> new InteractionPrioritizedFields(new InteractionFields(a.heldItemCondition, a.heldItemAction, a.resultItemAction, a.resultStack, a.hands, a.interactionResult), a.getPriority())),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, (action, blockAction, blockCondition, usePhases, directions, activeFields, properties, state, energyBarUsages) -> {
        InteractionFields interaction = activeFields.interaction();
        return new PreventBlockUseAbility(action, blockAction, blockCondition, usePhases, directions, interaction.heldItemCondition(), interaction.heldItemAction(), interaction.resultItemAction(), interaction.resultStack(), interaction.hands(), interaction.interactionResult(), activeFields.priority(), properties, state, energyBarUsages);
    }));

    public final List<Action> action;
    public final List<BlockAction> blockAction;
    public final List<BlockCondition> blockCondition;
    public final EnumSet<BlockUsePhase> usePhases;
    public final EnumSet<Direction> directions;

    public PreventBlockUseAbility(List<Action> action, List<BlockAction> blockAction, List<BlockCondition> blockCondition, EnumSet<BlockUsePhase> usePhases, EnumSet<Direction> directions, List<ItemCondition> heldItemCondition, List<ItemAction> heldItemAction, List<ItemAction> resultItemAction, Optional<ItemStack> resultStack, EnumSet<InteractionHand> hands, InteractionResult interactionResult, int priority, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(heldItemCondition, heldItemAction, resultItemAction, resultStack, hands, interactionResult, priority, properties, conditions, energyBarUsages);
        this.action = action;
        this.blockAction = blockAction;
        this.blockCondition = blockCondition;
        this.usePhases = usePhases;
        this.directions = directions;
    }

    public void runActions(DataContext context, BlockHitResult hitResult, InteractionHand hand) {
        LivingEntity holder = context.getLivingEntity();
        Level level = holder.level();

        if (!blockAction.isEmpty()) {
            DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(context, level, hitResult.getBlockPos()).copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.of(hitResult.getDirection()));
            BlockAction.runList(blockAction, blockContext);
        }

        if (!action.isEmpty()) {
            Action.runList(action, DataContext.forEntity(holder));
        }

        if (holder instanceof Player player) {
            performSourceItemStuff(player, hand);
        }
    }

    public boolean doesPrevent(DataContext context, BlockUsePhase usePhase, BlockHitResult hitResult, InteractionHand hand) {
        if (!usePhases.contains(usePhase) || !directions.contains(hitResult.getDirection()) || !super.shouldRun(hand, context)) {
            return false;
        }

        DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(context, context.getLivingEntity().level(), hitResult.getBlockPos());
        return blockCondition.isEmpty() || BlockCondition.checkConditions(blockCondition, blockContext);
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.PREVENT_BLOCK_USE.get();
    }

    public static class Serializer extends AbilitySerializer<PreventBlockUseAbility> {

        @Override
        public MapCodec<PreventBlockUseAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, PreventBlockUseAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Prevents the player from using blocks. Preventing the 'usage' of a block means that the player won't be able to interact (right-click) with said block.")
                    .addOptional("actions", TYPE_ACTION_LIST, "Action(s) performed on the player upon being prevented from using a block.")
                    .addOptional("block_actions", KryptoniteDocumented.TYPE_BLOCK_ACTION_LIST, "Block action(s) performed on the block the player tried to use.")
                    .addOptional("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) the block at the position of the block the player tried to use must meet for the actions to perform.")
                    .addOptional("use_phases", KryptoniteDocumented.TYPE_BLOCK_USE_PHASE, "At which point the actions should be performed/prevented by just simply interacting with a block or using an item to interact with a block.", EnumSet.allOf(BlockUsePhase.class))
                    .addOptional("directions", KryptoniteDocumented.TYPE_DIRECTION, "If the actions should be performed if the player tried to use a block at the specified sides of a block.", EnumSet.allOf(Direction.class))
                    .addOptional("held_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the item the player has used to try and use a block.")
                    .addOptional("held_item_conditions", KryptoniteDocumented.TYPE_ITEM_CONDITION_LIST, "Item condition(s) the item the player has used to try and use a block must meet for the item actions to perform.")
                    .addOptional("result_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the item given to the player upon trying to use a block.")
                    .addOptional("result_stack", TYPE_ITEM_STACK, "The item stack given to the player upon trying to use a block.")
                    .addOptional("hands", KryptoniteDocumented.TYPE_INTERACTION_HAND, "If the actions should be performed if the player used the specified hands while trying to use a block.")
                    .addOptional("interaction_result", KryptoniteDocumented.TYPE_INTERACTION_RESULT, "Unused by this ability.", InteractionResultUtil.InteractionResultType.SUCCESS.name())
                    .addOptional("priority", TYPE_INT, "The run priority of this ability. Higher priorities run first, and only the first match is used.", 0)
                    .addExampleObject(new PreventBlockUseAbility(List.of(), List.of(), List.of(), EnumSet.allOf(BlockUsePhase.class), EnumSet.allOf(Direction.class), List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new PreventBlockUseAbility(List.of(new RunCommandAction(new ParsedCommands("tellraw @s {\"text\": \"Cannot use Crafting Table!\", \"color\": \"red\"}"))), List.of(), List.of(new BlockBlockCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("crafting_table"))))))), EnumSet.allOf(BlockUsePhase.class), EnumSet.allOf(Direction.class), List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new PreventBlockUseAbility(List.of(new RunCommandAction(new ParsedCommands("tellraw @s {\"text\": \"Cannot use block with this custom NBT!\", \"color\": \"red\"}"))), List.of(), List.of(new NbtBlockCondition(NbtBlockCondition.addExampleNbt())), EnumSet.allOf(BlockUsePhase.class), EnumSet.allOf(Direction.class), List.of(), List.of(), List.of(), Optional.empty(), EnumSet.allOf(InteractionHand.class), InteractionResult.SUCCESS, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}