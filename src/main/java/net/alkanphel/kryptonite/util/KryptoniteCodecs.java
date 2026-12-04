package net.alkanphel.kryptonite.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.Documented;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.logic.value.holder.DoubleValueHolder;
import net.threetag.palladium.logic.value.holder.FloatValueHolder;
import net.threetag.palladium.logic.value.holder.IntValueHolder;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;

public class KryptoniteCodecs {

    public static final Codec<InteractionHand> HAND_CODEC = Codec.STRING.xmap(string -> InteractionHand.valueOf(string.toUpperCase()), hand -> hand.name().toLowerCase());
    public static final Codec<ClipContext.Block> CLIP_CONTEXT_BLOCK_CODEC = Codec.STRING.xmap(string -> ClipContext.Block.valueOf(string.toUpperCase()), block -> block.name().toLowerCase());
    public static final Codec<ClipContext.Fluid> CLIP_CONTEXT_FLUID_CODEC = Codec.STRING.xmap(string -> ClipContext.Fluid.valueOf(string.toUpperCase()), fluid -> fluid.name().toLowerCase());
    public static final Codec<EnumSet<Direction.Axis>> DIRECTION_AXIS_CODEC = ExtraCodecs.compactListCodec(Direction.Axis.CODEC).xmap(list -> list.isEmpty() ? EnumSet.allOf(Direction.Axis.class) : EnumSet.copyOf(list), List::copyOf);
    public static final Codec<SlotRange> SLOT_RANGE_CODEC = Codec.STRING.comapFlatMap(name -> SlotRanges.nameToIds(name) != null ? DataResult.success(SlotRanges.nameToIds(name)) : DataResult.error(() -> "Unknown slot range: " + name), SlotRange::getSerializedName);
    public static final Codec<List<SlotRange>> SLOT_RANGES_CODEC = ExtraCodecs.compactListCodec(SLOT_RANGE_CODEC);

    // ------------------------------------------------------------------------------------------------------------------------

    public record Vec3dValue(DoubleValueHolder x, DoubleValueHolder y, DoubleValueHolder z) {
        public static final MapCodec<Vec3dValue> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                DoubleValueHolder.CODEC.optionalFieldOf("x", new DoubleValueHolder(0.0D)).forGetter(Vec3dValue::x),
                DoubleValueHolder.CODEC.optionalFieldOf("y", new DoubleValueHolder(0.0D)).forGetter(Vec3dValue::y),
                DoubleValueHolder.CODEC.optionalFieldOf("z", new DoubleValueHolder(0.0D)).forGetter(Vec3dValue::z)
        ).apply(instance, Vec3dValue::new));

        public static final Codec<Vec3dValue> CODEC = MAP_CODEC.codec();

        public static final StreamCodec<RegistryFriendlyByteBuf, Vec3dValue> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.fromCodecWithRegistries(DoubleValueHolder.CODEC), Vec3dValue::x,
                ByteBufCodecs.fromCodecWithRegistries(DoubleValueHolder.CODEC), Vec3dValue::y,
                ByteBufCodecs.fromCodecWithRegistries(DoubleValueHolder.CODEC), Vec3dValue::z,
                Vec3dValue::new
        );

        public static SettingType documentation() {
            return new CodecDocumentationBuilder<>(MAP_CODEC, null)
                    .addOptional("x", Documented.TYPE_DOUBLE_VALUE, "The value used for the X-axis.", 0.0D)
                    .addOptional("y", Documented.TYPE_DOUBLE_VALUE, "The value used for the Y-axis.", 0.0D)
                    .addOptional("z", Documented.TYPE_DOUBLE_VALUE, "The value used for the Z-axis.", 0.0D)
                    .buildObject("(Dynamic) Vector3d Value");
        }

        public static final Vec3dValue ZERO = new Vec3dValue(new DoubleValueHolder(0.0D), new DoubleValueHolder(0.0D), new DoubleValueHolder(0.0D));

        public Vec3 get(DataContext context) {
            return new Vec3(this.x.get(context), this.y.get(context), this.z.get(context));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public record Vec3iValue(IntValueHolder x, IntValueHolder y, IntValueHolder z) {
        public static final MapCodec<Vec3iValue> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IntValueHolder.CODEC.optionalFieldOf("x", new IntValueHolder(0)).forGetter(Vec3iValue::x),
                IntValueHolder.CODEC.optionalFieldOf("y", new IntValueHolder(0)).forGetter(Vec3iValue::y),
                IntValueHolder.CODEC.optionalFieldOf("z", new IntValueHolder(0)).forGetter(Vec3iValue::z)
        ).apply(instance, Vec3iValue::new));

        public static final Codec<Vec3iValue> CODEC = MAP_CODEC.codec();

        public static final StreamCodec<RegistryFriendlyByteBuf, Vec3iValue> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.fromCodecWithRegistries(IntValueHolder.CODEC), Vec3iValue::x,
                ByteBufCodecs.fromCodecWithRegistries(IntValueHolder.CODEC), Vec3iValue::y,
                ByteBufCodecs.fromCodecWithRegistries(IntValueHolder.CODEC), Vec3iValue::z,
                Vec3iValue::new
        );

        public static SettingType documentation() {
            return new CodecDocumentationBuilder<>(MAP_CODEC, null)
                    .addOptional("x", Documented.TYPE_INT_VALUE, "The value used for the X-axis.", 0)
                    .addOptional("y", Documented.TYPE_INT_VALUE, "The value used for the Y-axis.", 0)
                    .addOptional("z", Documented.TYPE_INT_VALUE, "The value used for the Z-axis.", 0)
                    .buildObject("(Dynamic) Vector3i Value");
        }

        public static final Vec3iValue ZERO = new Vec3iValue(new IntValueHolder(0), new IntValueHolder(0), new IntValueHolder(0));

        public Vec3i get(DataContext context) {
            return new Vec3i(this.x.get(context), this.y.get(context), this.z.get(context));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public record Vec3fValue(FloatValueHolder x, FloatValueHolder y, FloatValueHolder z) {
        public static final MapCodec<Vec3fValue> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                FloatValueHolder.CODEC.optionalFieldOf("x", new FloatValueHolder(0.0F)).forGetter(Vec3fValue::x),
                FloatValueHolder.CODEC.optionalFieldOf("y", new FloatValueHolder(0.0F)).forGetter(Vec3fValue::y),
                FloatValueHolder.CODEC.optionalFieldOf("z", new FloatValueHolder(0.0F)).forGetter(Vec3fValue::z)
        ).apply(instance, Vec3fValue::new));

        public static final Codec<Vec3fValue> CODEC = MAP_CODEC.codec();

        public static final StreamCodec<RegistryFriendlyByteBuf, Vec3fValue> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.fromCodecWithRegistries(FloatValueHolder.CODEC), Vec3fValue::x,
                ByteBufCodecs.fromCodecWithRegistries(FloatValueHolder.CODEC), Vec3fValue::y,
                ByteBufCodecs.fromCodecWithRegistries(FloatValueHolder.CODEC), Vec3fValue::z,
                Vec3fValue::new
        );

        public static SettingType documentation() {
            return new CodecDocumentationBuilder<>(MAP_CODEC, null)
                    .addOptional("x", Documented.TYPE_FLOAT_VALUE, "The value used for the X-axis.", 0.0F)
                    .addOptional("y", Documented.TYPE_FLOAT_VALUE, "The value used for the Y-axis.", 0.0F)
                    .addOptional("z", Documented.TYPE_FLOAT_VALUE, "The value used for the Z-axis.", 0.0F)
                    .buildObject("(Dynamic) Vector3f Value");
        }

        public static final Vec3fValue ZERO = new Vec3fValue(new FloatValueHolder(0.0F), new FloatValueHolder(0.0F), new FloatValueHolder(0.0F));

        public Vector3f get(DataContext context) {
            return new Vector3f(this.x.get(context), this.y.get(context), this.z.get(context));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public record RGBValue(Value red, Value green, Value blue) {
        public static final MapCodec<RGBValue> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Value.NUMBER_CODEC.optionalFieldOf("red", new StaticValue(1.0D)).forGetter(RGBValue::red),
                Value.NUMBER_CODEC.optionalFieldOf("green", new StaticValue(1.0D)).forGetter(RGBValue::green),
                Value.NUMBER_CODEC.optionalFieldOf("blue", new StaticValue(1.0D)).forGetter(RGBValue::blue)
        ).apply(instance, RGBValue::new));

        public static final Codec<RGBValue> CODEC = MAP_CODEC.codec();

        public static final StreamCodec<RegistryFriendlyByteBuf, RGBValue> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.fromCodecWithRegistries(Value.NUMBER_CODEC), RGBValue::red,
                ByteBufCodecs.fromCodecWithRegistries(Value.NUMBER_CODEC), RGBValue::green,
                ByteBufCodecs.fromCodecWithRegistries(Value.NUMBER_CODEC), RGBValue::blue,
                RGBValue::new
        );

        public static SettingType documentation() {
            return new CodecDocumentationBuilder<>(MAP_CODEC, null)
                    .addOptional("red", Documented.TYPE_VALUE, "The value used for the red channel.", 1.0D)
                    .addOptional("green", Documented.TYPE_VALUE, "The value used for the green channel.", 1.0D)
                    .addOptional("blue", Documented.TYPE_VALUE, "The value used for the blue channel.", 1.0D)
                    .buildObject("(Dynamic) RGB Value Modifiers");
        }

        public static final RGBValue WHITE = new RGBValue(new StaticValue(1.0D), new StaticValue(1.0D), new StaticValue(1.0D));
        public static final RGBValue BLACK = new RGBValue(new StaticValue(0.0D), new StaticValue(0.0D), new StaticValue(0.0D));

        public float red(DataContext context) {
            return (float) this.red.getAsDouble(context);
        }

        public float green(DataContext context) {
            return (float) this.green.getAsDouble(context);
        }

        public float blue(DataContext context) {
            return (float) this.blue.getAsDouble(context);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------

    public record RGBAValue(Value red, Value green, Value blue, Value alpha) {
        public static final MapCodec<RGBAValue> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Value.NUMBER_CODEC.optionalFieldOf("red", new StaticValue(1.0D)).forGetter(RGBAValue::red),
                Value.NUMBER_CODEC.optionalFieldOf("green", new StaticValue(1.0D)).forGetter(RGBAValue::green),
                Value.NUMBER_CODEC.optionalFieldOf("blue", new StaticValue(1.0D)).forGetter(RGBAValue::blue),
                Value.NUMBER_CODEC.optionalFieldOf("alpha", new StaticValue(1.0D)).forGetter(RGBAValue::alpha)
        ).apply(instance, RGBAValue::new));

        public static final Codec<RGBAValue> CODEC = MAP_CODEC.codec();

        public static final StreamCodec<RegistryFriendlyByteBuf, RGBAValue> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.fromCodecWithRegistries(Value.NUMBER_CODEC), RGBAValue::red,
                ByteBufCodecs.fromCodecWithRegistries(Value.NUMBER_CODEC), RGBAValue::green,
                ByteBufCodecs.fromCodecWithRegistries(Value.NUMBER_CODEC), RGBAValue::blue,
                ByteBufCodecs.fromCodecWithRegistries(Value.NUMBER_CODEC), RGBAValue::alpha,
                RGBAValue::new
        );

        public static SettingType documentation() {
            return new CodecDocumentationBuilder<>(MAP_CODEC, null)
                    .addOptional("red", Documented.TYPE_VALUE, "The value used for the red channel.", 1.0D)
                    .addOptional("green", Documented.TYPE_VALUE, "The value used for the green channel.", 1.0D)
                    .addOptional("blue", Documented.TYPE_VALUE, "The value used for the blue channel.", 1.0D)
                    .addOptional("alpha", Documented.TYPE_VALUE, "The value used for the alpha channel.", 1.0D)
                    .buildObject("(Dynamic) RGBA Value Modifiers");
        }

        public static final RGBAValue WHITE = new RGBAValue(new StaticValue(1.0D), new StaticValue(1.0D), new StaticValue(1.0D), new StaticValue(1.0D));
        public static final RGBAValue BLACK = new RGBAValue(new StaticValue(0.0D), new StaticValue(0.0D), new StaticValue(0.0D), new StaticValue(1.0D));

        public float red(DataContext context) {
            return (float) this.red.getAsDouble(context);
        }

        public float green(DataContext context) {
            return (float) this.green.getAsDouble(context);
        }

        public float blue(DataContext context) {
            return (float) this.blue.getAsDouble(context);
        }

        public float alpha(DataContext context) {
            return (float) this.alpha.getAsDouble(context);
        }
    }

}