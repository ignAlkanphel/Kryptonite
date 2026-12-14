package net.alkanphel.kryptonite.power.logic.condition.block.internal;

import com.mojang.serialization.Codec;
import net.alkanphel.kryptonite.power.logic.condition.block.meta.AndBlockCondition;
import net.alkanphel.kryptonite.power.logic.context.BlockConditionContext;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.threetag.palladium.logic.context.DataContext;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public interface BlockCondition {

    Codec<BlockCondition> DIRECT_CODEC = BlockConditionSerializers.TYPE_CODEC.<BlockCondition>dispatch(BlockCondition::getSerializer, BlockConditionSerializer::codec).xmap(SidedBlockCondition::wrap, SidedBlockCondition::unwrap);
    Codec<List<BlockCondition>> LIST_CODEC = ExtraCodecs.compactListCodec(DIRECT_CODEC);
    Codec<BlockCondition> CODEC = LIST_CODEC.xmap(AndBlockCondition::new, condition -> condition instanceof AndBlockCondition(List<BlockCondition> conditions) ? conditions : Collections.singletonList(condition));

    boolean test(DataContext context);

    static boolean checkConditions(Collection<BlockCondition> conditions, DataContext context) {
        for (BlockCondition condition : conditions) {
            if (!condition.test(context)) {
                return false;
            }
        }

        return true;
    }

    // legacy

    @Deprecated(forRemoval = true)
    static boolean checkConditions(Collection<BlockCondition> conditions, Level level, BlockPos pos) {
        return checkConditions(conditions, KryptoniteDataContext.forSavedBlockPosition(level, pos));
    }

    @Deprecated(forRemoval = true)
    static boolean checkConditions(Collection<BlockCondition> conditions, BlockConditionContext context) {
        return checkConditions(conditions, KryptoniteDataContext.forSavedBlockPosition(context.level(), context.pos()));
    }

    BlockConditionSerializer<?> getSerializer();

}