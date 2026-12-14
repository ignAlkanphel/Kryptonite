package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.util.NumberComparator;
import net.threetag.palladium.util.PalladiumHolderSet;

public record AdjacentBlockCondition(BlockCondition blockCondition, NumberComparator comparator, Value compareTo) implements BlockCondition {

    public static final MapCodec<AdjacentBlockCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockCondition.CODEC.fieldOf("block_conditions").forGetter(AdjacentBlockCondition::blockCondition),
            NumberComparator.CODEC.fieldOf("comparator").forGetter(AdjacentBlockCondition::comparator),
            Value.NUMBER_CODEC.fieldOf("compare_to").forGetter(AdjacentBlockCondition::compareTo)
    ).apply(instance, AdjacentBlockCondition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AdjacentBlockCondition> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodecWithRegistriesTrusted(BlockCondition.CODEC), AdjacentBlockCondition::blockCondition,
            NumberComparator.STREAM_CODEC, AdjacentBlockCondition::comparator,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(Value.NUMBER_CODEC), AdjacentBlockCondition::compareTo,
            AdjacentBlockCondition::new
    );

    @Override
    public boolean test(DataContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getBlockPos();
        if (pos == null) return false;

        int matches = 0;
        for (Direction direction : Direction.values()) {
            BlockPos offsetPos = pos.relative(direction);
            if (level.hasChunkAt(offsetPos) && blockCondition.test(KryptoniteDataContext.withSavedBlockPosition(context, level, offsetPos))) {
                matches++;
            }
        }

        return comparator.compare(matches, compareTo.getAsFloat(context));
    }

    @Override
    public BlockConditionSerializer<AdjacentBlockCondition> getSerializer() {
        return BlockConditionSerializers.ADJACENT.get();
    }

    public static class Serializer extends BlockConditionSerializer<AdjacentBlockCondition> {

        @Override
        public MapCodec<AdjacentBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, AdjacentBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Adjacent")
                    .setDescription("Checks and compares if the number of adjacent blocks meet the specified block conditions.")
                    .add("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) that the adjacent blocks must meet.")
                    .add("comparator", TYPE_NUMBER_COMPARATOR, "Comparison operator being used")
                    .add("compare_to", TYPE_FLOAT_VALUE, "Value that is being compared against")
                    .addExampleObject(new AdjacentBlockCondition(new BlockBlockCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("iron_ore")))))), NumberComparator.GREATER_OR_EQUAL, new StaticValue(4)));
        }
    }

}