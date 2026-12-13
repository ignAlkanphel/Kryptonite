package net.alkanphel.kryptonite.power.logic.action.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;

public class BreakBlockAction extends BlockAction {

    public static final MapCodec<BreakBlockAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BooleanValueHolder.CODEC.optionalFieldOf("drop_loot", BooleanValueHolder.TRUE).forGetter(a -> a.dropLoot),
            BooleanValueHolder.CODEC.optionalFieldOf("particles", BooleanValueHolder.TRUE).forGetter(a -> a.particles)
    ).apply(instance, BreakBlockAction::new));

    private final BooleanValueHolder dropLoot, particles;

    public BreakBlockAction(BooleanValueHolder dropLoot, BooleanValueHolder particles) {
        this.dropLoot = dropLoot;
        this.particles = particles;
    }

    @Override
    protected boolean execute(DataContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return false;

        BlockPos pos = context.getBlockPos();
        if (pos == null) return false;

        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return false;

        if (this.particles.get(context)) {
            return level.destroyBlock(pos, this.dropLoot.get(context));
        }

        if (this.dropLoot.get(context)) {
            BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
            Block.dropResources(state, level, pos, blockEntity);
        }

        FluidState fluid = level.getFluidState(pos);
        if (level.setBlock(pos, fluid.createLegacyBlock(), Block.UPDATE_ALL)) {
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            return true;
        }

        return false;
    }

    @Override
    public BlockActionSerializer<?> getSerializer() {
        return BlockActionSerializers.BREAK.get();
    }

    public static class Serializer extends BlockActionSerializer<BreakBlockAction> {

        @Override
        public MapCodec<BreakBlockAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockAction, BreakBlockAction> builder, HolderLookup.Provider provider) {
            builder.setName("Break")
                    .setDescription("Breaks the block at the action position.")
                    .addOptional("drop_loot", TYPE_BOOLEAN_VALUE, "If the block drops its loot.", true)
                    .addOptional("particles", TYPE_BOOLEAN_VALUE, "If the break particles & sound emit.", true)
                    .addExampleObject(new BreakBlockAction(BooleanValueHolder.TRUE, BooleanValueHolder.TRUE));
        }
    }

}