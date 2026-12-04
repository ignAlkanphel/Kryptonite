package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.BlockConditionContext;
import net.alkanphel.kryptonite.util.KryptoniteCodecs;
import net.alkanphel.kryptonite.util.apoli.Shape;
import net.alkanphel.kryptonite.util.apoli.ability.DistanceFromCoordinates;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.logic.value.holder.DoubleValueHolder;
import net.threetag.palladium.util.NumberComparator;

import java.util.Optional;

public record DistanceFromCoordinatesBlockCondition(Reference reference, Shape shape, Optional<Integer> roundToDigit, Optional<KryptoniteCodecs.Vec3dValue> offset, NumberComparator comparator, DoubleValueHolder compareTo, BooleanValueHolder scaleReferenceToDimension, BooleanValueHolder scaleDistanceToDimension, BooleanValueHolder ignoreX, BooleanValueHolder ignoreY, BooleanValueHolder ignoreZ)
        implements BlockCondition, DistanceFromCoordinates {

    public static final MapCodec<DistanceFromCoordinatesBlockCondition> CODEC = DistanceFromCoordinates.mapCodec(DistanceFromCoordinatesBlockCondition::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, DistanceFromCoordinatesBlockCondition> STREAM_CODEC = DistanceFromCoordinates.streamCodec(DistanceFromCoordinatesBlockCondition::new);

    @Override
    public boolean test(BlockConditionContext context) {
        return testCondition(Either.left(context));
    }

    @Override
    public BlockConditionSerializer<DistanceFromCoordinatesBlockCondition> getSerializer() {
        return BlockConditionSerializers.DISTANCE_FROM_COORDINATES.get();
    }

    public static class Serializer extends BlockConditionSerializer<DistanceFromCoordinatesBlockCondition> {

        @Override
        public MapCodec<DistanceFromCoordinatesBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, DistanceFromCoordinatesBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Distance From Coordinates")
                    .setDescription("Checks and compares the distance of the block's current position to the specified coordinates.")
                    .addOptional("reference", SettingType.enumList(Reference.values()), "The point to compare the distance to.", Reference.WORLD_ORIGIN)
                    .addOptional("shape", KryptoniteDocumented.TYPE_SHAPE, "Determines the shape of the check.", Shape.CUBE)
                    .addOptional("round_to_digit", TYPE_INT, "Rounds the result to the closest number with the specified amount of digits after the comma. Negative numbers also work (e.g: -2 rounds to multiples of 100).")
                    .addOptional("offset", KryptoniteDocumented.TYPE_VECTOR3d_VALUE, "Determines how much the reference point should be offset.")
                    .add("comparator", TYPE_NUMBER_COMPARATOR, "Determines how the calculated distance (in blocks) should be compared to the specified value.")
                    .add("compare_to", TYPE_DOUBLE_VALUE, "The value at which the calculated distance (in blocks) will be compared to.")
                    .addOptional("scale_reference_to_dimension", TYPE_BOOLEAN_VALUE, "Whether to scale the reference coordinates to the current dimension.", true)
                    .addOptional("scale_distance_to_dimension", TYPE_BOOLEAN_VALUE, "Whether to scale the calculated distance to the current dimension.", false)
                    .addOptional("ignore_x", TYPE_BOOLEAN_VALUE, "If to consider the X-axis to be 0.", false)
                    .addOptional("ignore_y", TYPE_BOOLEAN_VALUE, "If to consider the Y-axis to be 0.", false)
                    .addOptional("ignore_z", TYPE_BOOLEAN_VALUE, "If to consider the Z-axis to be 0.", false)
                    .addExampleObject(new DistanceFromCoordinatesBlockCondition(Reference.WORLD_ORIGIN, Shape.CUBE, Optional.empty(), Optional.of(new KryptoniteCodecs.Vec3dValue(new DoubleValueHolder(1024.0D), new DoubleValueHolder(0.0D), new DoubleValueHolder(512.0D))), NumberComparator.LESS_THAN, new DoubleValueHolder(8.0D), BooleanValueHolder.FALSE, BooleanValueHolder.FALSE, BooleanValueHolder.FALSE, BooleanValueHolder.TRUE, BooleanValueHolder.FALSE));
        }
    }

}