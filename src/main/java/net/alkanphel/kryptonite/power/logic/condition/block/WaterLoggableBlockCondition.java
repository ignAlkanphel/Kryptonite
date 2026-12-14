package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.serialization.MapCodec;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;

public record WaterLoggableBlockCondition() implements BlockCondition {

    public static final MapCodec<WaterLoggableBlockCondition> CODEC = MapCodec.unit(WaterLoggableBlockCondition::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, WaterLoggableBlockCondition> STREAM_CODEC = StreamCodec.unit(new WaterLoggableBlockCondition());

    @Override
    public boolean test(DataContext context) {
        return context.get(KryptoniteDataContextKeys.BLOCK_STATE).getBlock() instanceof SimpleWaterloggedBlock;
    }

    @Override
    public BlockConditionSerializer<WaterLoggableBlockCondition> getSerializer() {
        return BlockConditionSerializers.WATER_LOGGABLE.get();
    }

    public static class Serializer extends BlockConditionSerializer<WaterLoggableBlockCondition> {

        @Override
        public MapCodec<WaterLoggableBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, WaterLoggableBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Water Loggable")
                    .setDescription("Checks if the block can be waterlogged.")
                    .addExampleObject(new WaterLoggableBlockCondition());
        }
    }

}