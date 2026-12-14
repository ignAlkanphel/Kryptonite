package net.alkanphel.kryptonite.power.logic.action.block.internal;

import com.mojang.serialization.Codec;
import net.alkanphel.kryptonite.power.logic.BlockLogicEnvironment;
import net.alkanphel.kryptonite.registry.KryptoniteRegistries;
import net.minecraft.util.ExtraCodecs;
import net.threetag.palladium.logic.context.DataContext;

import java.util.List;

public abstract class BlockAction {

    public static final Codec<BlockAction> CODEC = KryptoniteRegistries.BLOCK_ACTION_SERIALIZER.byNameCodec().dispatch(BlockAction::getSerializer, BlockActionSerializer::codec);
    public static final Codec<List<BlockAction>> LIST_CODEC = ExtraCodecs.compactListCodec(CODEC);

    public final boolean run(DataContext context) {
        if (context.getBlockPos() == null) return false;

        return this.getEnvironment().matches(context) && this.execute(context);
    }

    public BlockLogicEnvironment getEnvironment() {
        return this.getSerializer().getEnvironment();
    }

    public static BlockLogicEnvironment getEnvironment(List<BlockAction> actions) {
        BlockLogicEnvironment environment = null;

        for (BlockAction action : actions) {
            var actionEnvironment = action.getEnvironment();

            if (environment == null) {
                environment = actionEnvironment;
            } else if (environment != actionEnvironment) {
                return BlockLogicEnvironment.BOTH;
            }
        }

        return environment != null ? environment : BlockLogicEnvironment.SERVER;
    }

    protected abstract boolean execute(DataContext context);

    public abstract BlockActionSerializer<?> getSerializer();

    public static boolean runList(List<BlockAction> actions, DataContext context) {
        boolean result = false;
        for (BlockAction action : actions) {
            result |= action.run(context);
        }
        return result;
    }

}