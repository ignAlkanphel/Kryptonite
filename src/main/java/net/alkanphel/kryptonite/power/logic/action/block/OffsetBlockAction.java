package net.alkanphel.kryptonite.power.logic.action.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializers;
import net.alkanphel.kryptonite.power.logic.context.BlockActionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.value.holder.IntValueHolder;

import java.util.List;

public class OffsetBlockAction extends BlockAction {

    public static final MapCodec<OffsetBlockAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockAction.LIST_CODEC.fieldOf("block_actions").forGetter(a -> a.blockActions),
            IntValueHolder.CODEC.optionalFieldOf("x", new IntValueHolder(0)).forGetter(a -> a.x),
            IntValueHolder.CODEC.optionalFieldOf("y", new IntValueHolder(0)).forGetter(a -> a.y),
            IntValueHolder.CODEC.optionalFieldOf("z", new IntValueHolder(0)).forGetter(a -> a.z)
    ).apply(instance, OffsetBlockAction::new));

    private final List<BlockAction> blockActions;
    private final IntValueHolder x, y, z;

    public OffsetBlockAction(List<BlockAction> blockActions, IntValueHolder x, IntValueHolder y, IntValueHolder z) {
        this.blockActions = blockActions;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public boolean execute(BlockActionContext context) {
        BlockPos offsetPos = context.pos().offset(x.get(null), y.get(null), z.get(null));
        BlockAction.runList(blockActions, context.level(), offsetPos, context.direction());
        return true;
    }

    @Override
    public BlockActionSerializer<?> getSerializer() {
        return BlockActionSerializers.OFFSET.get();
    }

    public static class Serializer extends BlockActionSerializer<OffsetBlockAction> {

        @Override
        public MapCodec<OffsetBlockAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockAction, OffsetBlockAction> builder, HolderLookup.Provider provider) {
            builder.setName("Offset")
                    .setDescription("Performs block actions with an offset position relative to the original block.")
                    .add("block_actions", KryptoniteDocumented.TYPE_BLOCK_ACTION_LIST, "Block action(s) performed at the offset position.")
                    .addOptional("x", TYPE_INT_VALUE, "How much to offset the position on the X axis.", 0)
                    .addOptional("y", TYPE_INT_VALUE, "How much to offset the position on the Y axis.", 0)
                    .addOptional("z", TYPE_INT_VALUE, "How much to offset the position on the Z axis.", 0)
                    .addExampleObject(new OffsetBlockAction(List.of(), new IntValueHolder(0), new IntValueHolder(1), new IntValueHolder(0)));
        }
    }

}