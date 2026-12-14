package net.alkanphel.kryptonite.power.logic.action.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemActionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.alkanphel.kryptonite.util.KryptoniteModifiers;
import net.alkanphel.kryptonite.util.apoli.access.EntityLinkedItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;

import java.util.ArrayList;
import java.util.List;

public class ModifyCooldownsItemAction extends ItemAction {

    public static final MapCodec<ModifyCooldownsItemAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            KryptoniteModifiers.VALUE_MODIFIERS_CODEC.fieldOf("modifiers").forGetter(a -> a.modifiers)
    ).apply(instance, ModifyCooldownsItemAction::new));

    private final List<KryptoniteModifiers.ValueModifier> modifiers;

    public ModifyCooldownsItemAction(List<KryptoniteModifiers.ValueModifier> modifiers) {
        this.modifiers = modifiers;
    }

    @Override
    protected boolean execute(DataContext context) {
        SlotAccess slot = context.get(KryptoniteDataContextKeys.SLOT_ACCESS);
        if (slot == null || !(context.getLevel() instanceof ServerLevel)) return false;

        ItemStack stack = slot.get();
        if (stack.isEmpty()) return false;

        if (!(((EntityLinkedItemStack) (Object) stack).kryptonite$getEntity() instanceof Player player)) {
            return false;
        }

        ItemCooldowns cooldowns = player.getCooldowns();
        DataContext modifierContext = DataContext.forEntity(player);

        for (var entry : new ArrayList<>(cooldowns.cooldowns.entrySet())) {
            ItemCooldowns.CooldownInstance cooldown = entry.getValue();

            int oldDuration = cooldown.endTime() - cooldown.startTime();
            int newDuration = KryptoniteModifiers.applyModifiers(oldDuration, modifiers, modifierContext);

            cooldowns.addCooldown(entry.getKey(), Math.max(0, newDuration));
        }

        return true;
    }

    @Override
    public ItemActionSerializer<?> getSerializer() {
        return ItemActionSerializers.MODIFY_COOLDOWNS.get();
    }

    public static class Serializer extends ItemActionSerializer<ModifyCooldownsItemAction> {

        @Override
        public MapCodec<ModifyCooldownsItemAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<ItemAction, ModifyCooldownsItemAction> builder, HolderLookup.Provider provider) {
            builder.setName("Modify Cooldowns")
                    .setDescription("Modifies the cooldown duration of all item stacks for the player holding this item stack.")
                    .add("modifiers", KryptoniteDocumented.TYPE_VALUE_MODIFIER, "Modifier(s) applied to the cooldown duration of each item stack.")
                    .addExampleObject(new ModifyCooldownsItemAction(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(0), KryptoniteModifiers.Operation.SET_TOTAL))))
                    .addExampleObject(new ModifyCooldownsItemAction(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(60), KryptoniteModifiers.Operation.SET_TOTAL))))
                    .addExampleObject(new ModifyCooldownsItemAction(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(20), KryptoniteModifiers.Operation.ADD_BASE_EARLY))))
                    .addExampleObject(new ModifyCooldownsItemAction(List.of(new KryptoniteModifiers.ValueModifier(new StaticValue(1), KryptoniteModifiers.Operation.MULTIPLY_BASE_ADDITIVE))));
        }
    }

}