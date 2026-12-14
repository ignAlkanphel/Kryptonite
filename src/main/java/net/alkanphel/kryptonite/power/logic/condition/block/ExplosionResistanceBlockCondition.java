package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.util.NumberComparator;

public record ExplosionResistanceBlockCondition(NumberComparator comparator, Value compareTo) implements BlockCondition {

    public static final MapCodec<ExplosionResistanceBlockCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NumberComparator.CODEC.fieldOf("comparator").forGetter(ExplosionResistanceBlockCondition::comparator),
            Value.NUMBER_CODEC.fieldOf("compare_to").forGetter(ExplosionResistanceBlockCondition::compareTo)
    ).apply(instance, ExplosionResistanceBlockCondition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExplosionResistanceBlockCondition> STREAM_CODEC = StreamCodec.composite(
            NumberComparator.STREAM_CODEC, ExplosionResistanceBlockCondition::comparator,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(Value.NUMBER_CODEC), ExplosionResistanceBlockCondition::compareTo,
            ExplosionResistanceBlockCondition::new
    );

    @Override
    public boolean test(DataContext context) {
        float resistance = context.get(KryptoniteDataContextKeys.BLOCK_STATE).getBlock().getExplosionResistance();
        float comparedValue = compareTo.getAsFloat(context);

        return comparator.compare(resistance, comparedValue);
    }

    @Override
    public BlockConditionSerializer<ExplosionResistanceBlockCondition> getSerializer() {
        return BlockConditionSerializers.EXPLOSION_RESISTANCE.get();
    }

    public static class Serializer extends BlockConditionSerializer<ExplosionResistanceBlockCondition> {

        @Override
        public MapCodec<ExplosionResistanceBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, ExplosionResistanceBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Explosion Resistance")
                    .setDescription("Checks and compares the explosion resistance of the block.")
                    .add("comparator", TYPE_NUMBER_COMPARATOR, "Comparison operator being used")
                    .add("compare_to", TYPE_FLOAT_VALUE, "Value that is being compared against")
                    .addExampleObject(new ExplosionResistanceBlockCondition(NumberComparator.GREATER_OR_EQUAL, new StaticValue(1200)));
        }
    }

}