package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.action.item.ActionItemAction;
import net.alkanphel.kryptonite.power.logic.action.item.ConsumeItemAction;
import net.alkanphel.kryptonite.power.logic.action.item.DamageItemAction;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.condition.item.ItemItemCondition;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.util.apoli.InventoryUtil;
import net.alkanphel.kryptonite.util.apoli.ability.Prioritized;
import net.alkanphel.kryptonite.util.apoli.ability.PriorityPhase;
import net.alkanphel.kryptonite.util.apoli.StackClickPhase;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.RunCommandAction;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.logic.value.holder.IntValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;
import net.threetag.palladium.util.ParsedCommands;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ItemOnItemAbility extends Ability implements Prioritized {

    public static final MapCodec<ItemOnItemAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Action.LIST_CODEC.optionalFieldOf("player_actions", List.of()).forGetter(a -> a.playerActions),
            ItemAction.LIST_CODEC.optionalFieldOf("using_item_actions", List.of()).forGetter(a -> a.usingItemActions),
            ItemCondition.LIST_CODEC.optionalFieldOf("using_item_conditions", List.of()).forGetter(a -> a.usingItemConditions),
            ItemAction.LIST_CODEC.optionalFieldOf("on_item_actions", List.of()).forGetter(a -> a.onItemActions),
            ItemCondition.LIST_CODEC.optionalFieldOf("on_item_conditions", List.of()).forGetter(a -> a.onItemConditions),
            ClickType.SET_CODEC.optionalFieldOf("click_types", EnumSet.allOf(ClickType.class)).forGetter(a -> a.clickTypes),
            StackClickPhase.SET_CODEC.optionalFieldOf("click_phases", EnumSet.allOf(StackClickPhase.class)).forGetter(a -> a.clickPhases),
            ItemStack.CODEC.optionalFieldOf("result_stack").forGetter(a -> a.resultStack),
            ItemAction.LIST_CODEC.optionalFieldOf("result_item_actions", List.of()).forGetter(a -> a.resultItemActions),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("result_from_on_stack", 0).forGetter(a -> a.resultFromOnStack),
            Codec.INT.optionalFieldOf("priority", 0).forGetter(a -> a.priority),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ItemOnItemAbility::new));

    public final List<Action> playerActions;
    public final List<ItemAction> usingItemActions, onItemActions, resultItemActions;
    public final List<ItemCondition> usingItemConditions, onItemConditions;
    public final EnumSet<ClickType> clickTypes;
    public final EnumSet<StackClickPhase> clickPhases;
    public final Optional<ItemStack> resultStack;
    public final int resultFromOnStack;
    public final int priority;

    public ItemOnItemAbility(List<Action> playerActions, List<ItemAction> usingItemActions, List<ItemCondition> usingItemConditions, List<ItemAction> onItemActions, List<ItemCondition> onItemConditions, EnumSet<ClickType> clickTypes, EnumSet<StackClickPhase> clickPhases, Optional<ItemStack> resultStack, List<ItemAction> resultItemActions, int resultFromOnStack, int priority, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.playerActions = playerActions;
        this.usingItemActions = usingItemActions;
        this.usingItemConditions = usingItemConditions;
        this.onItemActions = onItemActions;
        this.onItemConditions = onItemConditions;
        this.clickTypes = clickTypes;
        this.clickPhases = clickPhases;
        this.resultStack = resultStack;
        this.resultItemActions = resultItemActions;
        this.resultFromOnStack = resultFromOnStack;
        this.priority = priority;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public boolean doesApply(DataContext usingContext, DataContext onContext, ClickAction clickAction, StackClickPhase clickPhase, PriorityPhase priorityPhase) {
        return clickTypes.contains(ClickType.of(clickAction))
                && clickPhases.contains(clickPhase)
                && priorityPhase.test(this.getPriority())
                && ItemCondition.checkConditions(usingItemConditions, usingContext)
                && ItemCondition.checkConditions(onItemConditions, onContext);
    }

    public void runActions(Player player, SlotAccess usingSlotAccess, SlotAccess onSlotAccess, Slot slot) {
        Level level = player.level();

        boolean insertResult = resultStack.isPresent() || resultFromOnStack > 0;

        SlotAccess resultSlotAccess = resultStack.isPresent()
                ? InventoryUtil.createSlotAccess(resultStack.get().copy())
                : resultFromOnStack > 0
                ? InventoryUtil.createSlotAccess(onSlotAccess.get().split(resultFromOnStack))
                : onSlotAccess;

        if (!resultItemActions.isEmpty()) ItemAction.runList(resultItemActions, KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(player, level, resultSlotAccess.get()), resultSlotAccess));

        if (!usingItemActions.isEmpty()) ItemAction.runList(usingItemActions, KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(player, level, usingSlotAccess.get()), usingSlotAccess));
        if (!onItemActions.isEmpty()) ItemAction.runList(onItemActions, KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(player, level, onSlotAccess.get()), onSlotAccess));

        if (insertResult && !resultSlotAccess.get().isEmpty()) {
            if (slot.hasItem()) {
                player.getInventory().placeItemBackInInventory(resultSlotAccess.get());
            } else {
                slot.set(resultSlotAccess.get());
            }
        }

        if (!playerActions.isEmpty()) Action.runList(playerActions, DataContext.forEntity(player));
    }

    public static boolean runActions(Player player, PriorityPhase priorityPhase, StackClickPhase clickPhase, ClickAction clickAction, Slot slot, SlotAccess slotSlotAccess, SlotAccess cursorSlotAccess) {
        DataContext usingContext = KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(player, player.level(), cursorSlotAccess.get()), cursorSlotAccess);
        DataContext onContext = KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(player, player.level(), slotSlotAccess.get()), slotSlotAccess);

        List<ItemOnItemAbility> abilities = Prioritized.collect(player, ItemOnItemAbility.class, ability -> ability.doesApply(usingContext, onContext, clickAction, clickPhase, priorityPhase));
        if (abilities.isEmpty()) return false;

        if (!player.level().isClientSide()) {
            for (ItemOnItemAbility ability : abilities) {
                ability.runActions(player, cursorSlotAccess, slotSlotAccess, slot);
            }
        }

        return true;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.ITEM_ON_ITEM.get();
    }

    public static class Serializer extends AbilitySerializer<ItemOnItemAbility> {

        @Override
        public MapCodec<ItemOnItemAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ItemOnItemAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Performs actions when an item is clicked on top of another item in an inventory slot. The \"USING\" item is the item carried by the cursor & the \"ON\" item is the item in the clicked slot.")
                    .addOptional("player_actions", TYPE_ACTION_LIST, "Action(s) performed on the player when both the \"USING\" & \"ON\" item conditions are met.")
                    .addOptional("using_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the \"USING\" item when its item conditions are met.")
                    .addOptional("using_item_conditions", KryptoniteDocumented.TYPE_ITEM_CONDITION_LIST, "Item condition(s) the \"USING\" item must meet for its item actions to perform.")
                    .addOptional("on_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the \"ON\" item when its item conditions are met.")
                    .addOptional("on_item_conditions", KryptoniteDocumented.TYPE_ITEM_CONDITION_LIST, "Item condition(s) the \"ON\" item must meet for its item actions to perform.")
                    .addOptional("click_types", SettingType.enumList(ClickType.values()), "The mouse button(s) that must be used for the click.", EnumSet.allOf(ClickType.class))
                    .addOptional("click_phases", SettingType.enumList(StackClickPhase.values()), "Whether the click applies to the item carried by the cursor (\"USING\") or the item in the clicked slot (\"ON\").", EnumSet.allOf(StackClickPhase.class))
                    .addOptional("result_stack", TYPE_ITEM_STACK, "The item stack given to the player as the result. If the clicked slot is occupied, the result is added to the player's inventory or dropped.")
                    .addOptional("result_item_actions", KryptoniteDocumented.TYPE_ITEM_ACTION_LIST, "Item action(s) performed on the result. If \"result_stack\" is not set, the \"ON\" item (or the amount specified by \"result_from_on_stack\") is used instead.")
                    .addOptional("result_from_on_stack", TYPE_INT, "Amount of the \"ON\" item used as the result. Any remaining amount stays in the clicked slot. If set to 0, the entire \"ON\" item is used directly. Ignored if \"result_stack\" is set.", 0)
                    .addOptional("priority", TYPE_INT, "The run priority of this ability. Higher priorities run first. Negative priorities run after the vanilla item-on-item behavior (e.g. bundles) instead of before it.", 0)
                    .addExampleObject(new ItemOnItemAbility(List.of(), List.of(new ConsumeItemAction(new IntValueHolder(1))), List.of(new ItemItemCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace("water_bucket"))))))), List.of(), List.of(new ItemItemCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace("iron_chestplate"))))))), EnumSet.of(ClickType.LEFT), EnumSet.allOf(StackClickPhase.class), Optional.empty(), List.of(new ActionItemAction(List.of(new RunCommandAction(new ParsedCommands("say I left-clicked an iron chestplate with a water bucket and now my water bucket is gone!"))))), 0, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ItemOnItemAbility(List.of(), List.of(new ConsumeItemAction(new IntValueHolder(1))), List.of(new ItemItemCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace("water_bucket"))))))), List.of(), List.of(new ItemItemCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace("iron_chestplate"))))))), EnumSet.of(ClickType.RIGHT), EnumSet.allOf(StackClickPhase.class), Optional.empty(), List.of(new DamageItemAction(new IntValueHolder(3), BooleanValueHolder.TRUE), new ActionItemAction(List.of(new RunCommandAction(new ParsedCommands("say I right-clicked an iron chestplate with a water bucket and now it has been damaged!"))))), 0, 0, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

    public enum ClickType implements StringRepresentable {
        LEFT, RIGHT;

        public static final Codec<ClickType> CODEC = StringRepresentable.fromEnum(ClickType::values);
        public static final Codec<EnumSet<ClickType>> SET_CODEC = ExtraCodecs.compactListCodec(CODEC).xmap(list -> list.isEmpty() ? EnumSet.noneOf(ClickType.class) : EnumSet.copyOf(list), List::copyOf);

        public static ClickType of(ClickAction action) {
            return action == ClickAction.PRIMARY ? LEFT : RIGHT;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

}