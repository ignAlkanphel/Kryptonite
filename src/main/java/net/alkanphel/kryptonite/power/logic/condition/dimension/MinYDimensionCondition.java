package net.alkanphel.kryptonite.power.logic.condition.dimension;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteSettingType;
import net.alkanphel.kryptonite.power.logic.condition.dimension.internal.DimensionCondition;
import net.alkanphel.kryptonite.power.logic.condition.dimension.internal.DimensionConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.dimension.internal.DimensionConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.dimension.DimensionType;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.IntValueHolder;
import net.threetag.palladium.util.NumberComparator;

public record MinYDimensionCondition(NumberComparator comparator, IntValueHolder compareTo) implements DimensionCondition {

    public static final MapCodec<MinYDimensionCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NumberComparator.CODEC.fieldOf("comparator").forGetter(MinYDimensionCondition::comparator),
            IntValueHolder.CODEC.fieldOf("compare_to").forGetter(MinYDimensionCondition::compareTo)
    ).apply(instance, MinYDimensionCondition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MinYDimensionCondition> STREAM_CODEC = StreamCodec.composite(
            NumberComparator.STREAM_CODEC, MinYDimensionCondition::comparator,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(IntValueHolder.CODEC), MinYDimensionCondition::compareTo,
            MinYDimensionCondition::new
    );

    @Override
    public boolean test(DataContext context) {
        if (context.getLevel() == null) return false;
        return comparator.compare(context.get(KryptoniteDataContextKeys.DIMENSION_TYPE).minY(), compareTo.get(context));
    }

    @Override
    public DimensionConditionSerializer<MinYDimensionCondition> getSerializer() {
        return DimensionConditionSerializers.MIN_Y.get();
    }

    public static class Serializer extends DimensionConditionSerializer<MinYDimensionCondition> {

        @Override
        public MapCodec<MinYDimensionCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<DimensionCondition, MinYDimensionCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Min Y")
                    .setDescription("Checks and compares the min Y of the dimension. This is the minimum height in which blocks can exist within the dimension.")
                    .addOptional("comparator", TYPE_NUMBER_COMPARATOR, "Comparison operator being used")
                    .addOptional("compare_to", KryptoniteSettingType.intValueRange(DimensionType.MIN_Y, DimensionType.MAX_Y), "Value that is being compared against")
                    .addExampleObject(new MinYDimensionCondition(NumberComparator.LESS_OR_EQUAL, new IntValueHolder(-64)));
        }
    }

}