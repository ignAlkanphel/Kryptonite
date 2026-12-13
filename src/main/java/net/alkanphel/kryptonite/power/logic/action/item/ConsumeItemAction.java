package net.alkanphel.kryptonite.power.logic.action.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteSettingType;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemActionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.SlotAccess;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.IntValueHolder;

public class ConsumeItemAction extends ItemAction {

    public static final MapCodec<ConsumeItemAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IntValueHolder.CODEC.optionalFieldOf("amount", new IntValueHolder(1)).forGetter(a -> a.amount)
    ).apply(instance, ConsumeItemAction::new));

    private final IntValueHolder amount;

    public ConsumeItemAction(IntValueHolder amount) {
        this.amount = amount;
    }

    @Override
    protected boolean execute(DataContext context) {
        SlotAccess slot = context.get(KryptoniteDataContextKeys.SLOT_ACCESS);
        if (slot == null || slot.get().isEmpty()) return false;

        slot.get().shrink(Math.max(0, amount.get(context)));
        return true;
    }

    @Override
    public ItemActionSerializer<?> getSerializer() {
        return ItemActionSerializers.CONSUME.get();
    }

    public static class Serializer extends ItemActionSerializer<ConsumeItemAction> {

        @Override
        public MapCodec<ConsumeItemAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<ItemAction, ConsumeItemAction> builder, HolderLookup.Provider provider) {
            builder.setName("Consume")
                    .setDescription("Removes items from the item stack.")
                    .addOptional("amount", KryptoniteSettingType.intValueRange(0, Integer.MAX_VALUE), "Amount of items to remove.", 1)
                    .addExampleObject(new ConsumeItemAction(new IntValueHolder(7)));

        }
    }

}