package net.alkanphel.kryptonite.power.logic.action.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;

import java.util.Optional;

public class PlaceBlockAction extends BlockAction {

    public static final MapCodec<PlaceBlockAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("block").forGetter(a -> a.blockState)
    ).apply(instance, PlaceBlockAction::new));

    private final BlockState blockState;

    public PlaceBlockAction(BlockState blockState) {
        this.blockState = blockState;
    }

    @Override
    protected boolean execute(DataContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return false;

        Optional<Direction> direction = context.getOrDefault(KryptoniteDataContextKeys.DIRECTION, Optional.empty());

        BlockPos pos = context.getBlockPos();
        if (pos == null) return false;

        return direction.map(dir -> {
            level.setBlockAndUpdate(pos.relative(dir), blockState);
            return true;
        }).orElse(false);
    }

    @Override
    public BlockActionSerializer<?> getSerializer() {
        return BlockActionSerializers.PLACE.get();
    }

    public static class Serializer extends BlockActionSerializer<PlaceBlockAction> {

        @Override
        public MapCodec<PlaceBlockAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockAction, PlaceBlockAction> builder, HolderLookup.Provider provider) {
            builder.setName("Place")
                    .setDescription("Places a block at the action position.")
                    .add("block", TYPE_BLOCK_STATE, "The block state to place.")
                    .addExampleObject(new PlaceBlockAction(Blocks.STONE.defaultBlockState()));
        }
    }

}