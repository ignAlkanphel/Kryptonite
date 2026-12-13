package net.alkanphel.kryptonite.power.logic.condition.damage.internal;

import com.mojang.serialization.Codec;
import net.alkanphel.kryptonite.power.logic.condition.damage.meta.AndDamageCondition;
import net.threetag.palladium.logic.context.DataContext;
import net.minecraft.util.ExtraCodecs;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public interface DamageCondition {

    Codec<DamageCondition> DIRECT_CODEC = DamageConditionSerializers.TYPE_CODEC.<DamageCondition>dispatch(DamageCondition::getSerializer, DamageConditionSerializer::codec).xmap(SidedDamageCondition::wrap, SidedDamageCondition::unwrap);
    Codec<List<DamageCondition>> LIST_CODEC = ExtraCodecs.compactListCodec(DIRECT_CODEC);
    Codec<DamageCondition> CODEC = LIST_CODEC.xmap(AndDamageCondition::new, condition -> condition instanceof AndDamageCondition(List<DamageCondition> conditions) ? conditions : Collections.singletonList(condition));

    boolean test(DataContext context);

    static boolean checkConditions(Collection<DamageCondition> conditions, DataContext context) {
        for (DamageCondition condition : conditions) {
            if (!condition.test(context)) {
                return false;
            }
        }
        return true;
    }

    DamageConditionSerializer<?> getSerializer();

}