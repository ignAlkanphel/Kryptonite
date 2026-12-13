package net.alkanphel.kryptonite.power.logic.action.block;

import com.mojang.serialization.MapCodec;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;

import java.util.Optional;

public class BoneMealBlockAction extends BlockAction {

    public static final MapCodec<BoneMealBlockAction> CODEC = MapCodec.unit(new BoneMealBlockAction(BooleanValueHolder.TRUE));

    private final BooleanValueHolder showEffects;

    public BoneMealBlockAction(BooleanValueHolder showEffects) {
        this.showEffects = showEffects;
    }

    @Override
    protected boolean execute(DataContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return false;

        BlockPos pos = context.getBlockPos();
        if (pos == null) return false;

        Optional<Direction> directionOpt = context.getOrDefault(KryptoniteDataContextKeys.DIRECTION, Optional.empty());
        ItemStack stack = ItemStack.EMPTY;

        if (BoneMealItem.applyBonemeal(stack, level, pos, null)) {
            boneMealEvent(level, pos, context);
            return true;
        }

        if (directionOpt.isPresent()) {
            Direction direction = directionOpt.get();

            BlockState state = level.getBlockState(pos);
            BlockPos offsetPos = pos.relative(direction);

            if (state.isFaceSturdy(level, pos, direction) && BoneMealItem.growWaterPlant(stack, level, offsetPos, direction)) {
                boneMealEvent(level, offsetPos, context);
                return true;
            }
        }

        return false;
    }

    private void boneMealEvent(ServerLevel level, BlockPos pos, DataContext context) {
        if (showEffects.get(context) && !level.isClientSide()) {
            level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 0);
        }
    }

    @Override
    public BlockActionSerializer<?> getSerializer() {
        return BlockActionSerializers.BONE_MEAL.get();
    }

    public static class Serializer extends BlockActionSerializer<BoneMealBlockAction> {

        @Override
        public MapCodec<BoneMealBlockAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockAction, BoneMealBlockAction> builder, HolderLookup.Provider provider) {
            builder.setName("Bone Meal")
                    .setDescription("Applies item \"minecraft:bone_meal\" to the block.")
                    .addOptional("show_effects", TYPE_BOOLEAN_VALUE, "If true, its visual effects will show.", true)
                    .addExampleObject(new BoneMealBlockAction(BooleanValueHolder.TRUE));
        }
    }

}