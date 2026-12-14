package net.alkanphel.kryptonite.util.apoli.ability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.util.KryptoniteCodecs;
import net.alkanphel.kryptonite.util.apoli.InventoryUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityProperties;
import net.threetag.palladium.power.ability.AbilitySerializer;
import net.threetag.palladium.power.ability.AbilityStateManager;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class InteractionAbility extends Ability {

    public record InteractionFields(List<ItemCondition> heldItemCondition, List<ItemAction> heldItemAction, List<ItemAction> resultItemAction, Optional<ItemStack> resultStack, EnumSet<InteractionHand> hands, InteractionResult interactionResult) {
        public static final MapCodec<InteractionFields> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ItemCondition.LIST_CODEC.optionalFieldOf("held_item_conditions", List.of()).forGetter(InteractionFields::heldItemCondition),
                ItemAction.LIST_CODEC.optionalFieldOf("held_item_actions", List.of()).forGetter(InteractionFields::heldItemAction),
                ItemAction.LIST_CODEC.optionalFieldOf("result_item_actions", List.of()).forGetter(InteractionFields::resultItemAction),
                ItemStack.CODEC.optionalFieldOf("result_stack").forGetter(InteractionFields::resultStack),
                Codec.list(KryptoniteCodecs.HAND_CODEC).xmap(EnumSet::copyOf, List::copyOf).optionalFieldOf("hands", EnumSet.allOf(InteractionHand.class)).forGetter(InteractionFields::hands),
                InteractionResultUtil.INTERACTION_RESULT_CODEC.optionalFieldOf("interaction_result", InteractionResult.SUCCESS).forGetter(InteractionFields::interactionResult)
        ).apply(instance, InteractionFields::new));
    }

    public final List<ItemCondition> heldItemCondition;
    public final List<ItemAction> heldItemAction, resultItemAction;
    public final Optional<ItemStack> resultStack;
    public final EnumSet<InteractionHand> hands;
    public final InteractionResult interactionResult;

    public InteractionAbility(List<ItemCondition> heldItemCondition, List<ItemAction> heldItemAction, List<ItemAction> resultItemAction, Optional<ItemStack> resultStack, EnumSet<InteractionHand> hands, InteractionResult interactionResult, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(properties, conditions, energyBarUsages);
        this.heldItemCondition = heldItemCondition;
        this.heldItemAction = heldItemAction;
        this.resultItemAction = resultItemAction;
        this.resultStack = resultStack;
        this.hands = hands;
        this.interactionResult = interactionResult;
    }

    public boolean shouldRun(InteractionHand hand, DataContext context) {
        return doesApplyToHand(hand) && doesApplyToItem(context);
    }

    public boolean doesApplyToHand(InteractionHand hand) {
        return hands.contains(hand);
    }

    public boolean doesApplyToItem(DataContext context) {
        return heldItemCondition.isEmpty() || ItemCondition.checkConditions(heldItemCondition, context);
    }

    public InteractionResult getInteractionResult() {
        return interactionResult;
    }

    // legacy
    @Deprecated(forRemoval = true)
    public boolean shouldRun(InteractionHand hand, ItemStack heldStack) {
        return doesApplyToHand(hand) && doesApplyToItem(heldStack);
    }

    // legacy
    @Deprecated(forRemoval = true)
    public boolean doesApplyToItem(ItemStack heldStack) {
        if (heldItemCondition.isEmpty()) return true;
        return ItemCondition.checkConditions(heldItemCondition, null, heldStack);
    }

    protected void performSourceItemStuff(Player actor, InteractionHand hand) {
        SlotAccess heldStackAccess = getHeldSlotAccess(actor, hand);
        Level level = actor.level();

        DataContext heldItemContext = KryptoniteDataContext.forItemAction(level, heldStackAccess);
        if (!heldItemAction.isEmpty()) ItemAction.runList(heldItemAction, heldItemContext);

        ItemStack resultStack = this.resultStack.map(ItemStack::copy).orElseGet(() -> heldStackAccess.get().copy());
        SlotAccess resultStackAccess = InventoryUtil.createSlotAccess(resultStack);
        boolean modified = this.resultStack.isPresent() || !resultItemAction.isEmpty();

        DataContext resultItemContext = KryptoniteDataContext.forItemAction(level, resultStackAccess);
        if (!resultItemAction.isEmpty()) ItemAction.runList(resultItemAction, resultItemContext);

        if (modified) {
            if (heldStackAccess.get().isEmpty()) {
                actor.setItemInHand(hand, resultStackAccess.get());
            } else {
                actor.getInventory().placeItemBackInInventory(resultStackAccess.get());
            }
        }
    }

    protected static SlotAccess getHeldSlotAccess(Player player, InteractionHand hand) {
        Inventory inventory = player.getInventory();
        int selectedSlot = inventory.getSelectedSlot();

        if (hand == InteractionHand.MAIN_HAND && Inventory.isHotbarSlot(selectedSlot)) {
            return SlotAccess.of(inventory::getSelectedItem, inventory::setSelectedItem);
        }
        else if (hand == InteractionHand.OFF_HAND) {
            return SlotAccess.forEquipmentSlot(player, EquipmentSlot.OFFHAND);
        }
        else {
            return SlotAccess.of(() -> ItemStack.EMPTY, stack -> {});
        }
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return null;
    }

}