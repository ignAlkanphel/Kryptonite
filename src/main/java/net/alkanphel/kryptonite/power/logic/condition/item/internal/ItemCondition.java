package net.alkanphel.kryptonite.power.logic.condition.item.internal;

import com.mojang.serialization.Codec;
import net.alkanphel.kryptonite.power.logic.condition.item.meta.AndItemCondition;
import net.minecraft.util.ExtraCodecs;
import net.threetag.palladium.logic.context.DataContext;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public interface ItemCondition {

    Codec<ItemCondition> DIRECT_CODEC = ItemConditionSerializers.TYPE_CODEC.<ItemCondition>dispatch(ItemCondition::getSerializer, ItemConditionSerializer::codec).xmap(SidedItemCondition::wrap, SidedItemCondition::unwrap);
    Codec<List<ItemCondition>> LIST_CODEC = ExtraCodecs.compactListCodec(DIRECT_CODEC);
    Codec<ItemCondition> CODEC = LIST_CODEC.xmap(AndItemCondition::new, condition -> condition instanceof AndItemCondition(List<ItemCondition> conditions) ? conditions : Collections.singletonList(condition));

    boolean test(DataContext context);

    static boolean checkConditions(Collection<ItemCondition> conditions, DataContext context) {
        for (ItemCondition condition : conditions) {
            if (!condition.test(context)) {
                return false;
            }
        }
        return true;
    }

    ItemConditionSerializer<?> getSerializer();
}