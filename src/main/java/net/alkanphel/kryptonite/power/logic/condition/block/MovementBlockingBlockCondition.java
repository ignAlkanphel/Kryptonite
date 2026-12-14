package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.serialization.MapCodec;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;

public record MovementBlockingBlockCondition() implements BlockCondition {

    public static final MapCodec<MovementBlockingBlockCondition> CODEC = MapCodec.unit(MovementBlockingBlockCondition::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, MovementBlockingBlockCondition> STREAM_CODEC = StreamCodec.unit(new MovementBlockingBlockCondition());

    @Override
    public boolean test(DataContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getBlockPos();
        if (level == null || pos == null) return false;

        BlockState state = context.get(KryptoniteDataContextKeys.BLOCK_STATE);
        return state.blocksMotion() && !state.getCollisionShape(level, pos).isEmpty();
    }

    @Override
    public BlockConditionSerializer<MovementBlockingBlockCondition> getSerializer() {
        return BlockConditionSerializers.MOVEMENT_BLOCKING.get();
    }

    public static class Serializer extends BlockConditionSerializer<MovementBlockingBlockCondition> {

        @Override
        public MapCodec<MovementBlockingBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, MovementBlockingBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Movement Blocking")
                    .setDescription("Checks if the block blocks movement and has a non-empty collision shape.")
                    .addExampleObject(new MovementBlockingBlockCondition());
        }
    }

}