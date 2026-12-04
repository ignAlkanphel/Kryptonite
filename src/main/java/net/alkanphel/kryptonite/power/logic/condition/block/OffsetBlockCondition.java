package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.BlockConditionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.value.holder.IntValueHolder;

public record OffsetBlockCondition(BlockCondition blockCondition, IntValueHolder x, IntValueHolder y, IntValueHolder z) implements BlockCondition {

    public static final MapCodec<OffsetBlockCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockCondition.CODEC.fieldOf("block_conditions").forGetter(OffsetBlockCondition::blockCondition),
            IntValueHolder.CODEC.optionalFieldOf("x", new IntValueHolder(0)).forGetter(OffsetBlockCondition::x),
            IntValueHolder.CODEC.optionalFieldOf("y", new IntValueHolder(0)).forGetter(OffsetBlockCondition::y),
            IntValueHolder.CODEC.optionalFieldOf("z", new IntValueHolder(0)).forGetter(OffsetBlockCondition::z)
    ).apply(instance, OffsetBlockCondition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, OffsetBlockCondition> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodecWithRegistriesTrusted(BlockCondition.CODEC), OffsetBlockCondition::blockCondition,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(IntValueHolder.CODEC), OffsetBlockCondition::x,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(IntValueHolder.CODEC), OffsetBlockCondition::y,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(IntValueHolder.CODEC), OffsetBlockCondition::z,
            OffsetBlockCondition::new
    );

    @Override
    public boolean test(BlockConditionContext context) {
        Level level = context.level();
        BlockPos offsetBlockPos = context.pos().offset(x.get(null), y.get(null), z.get(null));

        return level.hasChunkAt(offsetBlockPos) && blockCondition.test(level, offsetBlockPos);
    }

    @Override
    public BlockConditionSerializer<OffsetBlockCondition> getSerializer() {
        return BlockConditionSerializers.OFFSET.get();
    }

    public static class Serializer extends BlockConditionSerializer<OffsetBlockCondition> {

        @Override
        public MapCodec<OffsetBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, OffsetBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Offset")
                    .setDescription("Checks block conditions at an offset position.")
                    .add("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) that must be met at the offset position.")
                    .addOptional("x", TYPE_INT_VALUE, "How much to offset the position on the X-axis.", 0)
                    .addOptional("y", TYPE_INT_VALUE, "How much to offset the position on the Y-axis.", 0)
                    .addOptional("z", TYPE_INT_VALUE, "How much to offset the position on the Z-axis.", 0);
        }
    }

}