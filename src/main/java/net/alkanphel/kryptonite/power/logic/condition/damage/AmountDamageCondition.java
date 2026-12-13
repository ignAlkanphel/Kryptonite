package net.alkanphel.kryptonite.power.logic.condition.damage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageCondition;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.FloatValueHolder;
import net.threetag.palladium.util.NumberComparator;

public record AmountDamageCondition(NumberComparator comparator, FloatValueHolder compareTo) implements DamageCondition {

    public static final MapCodec<AmountDamageCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NumberComparator.CODEC.fieldOf("comparator").forGetter(AmountDamageCondition::comparator),
            FloatValueHolder.CODEC.fieldOf("compare_to").forGetter(AmountDamageCondition::compareTo)
    ).apply(instance, AmountDamageCondition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AmountDamageCondition> STREAM_CODEC = StreamCodec.composite(
            NumberComparator.STREAM_CODEC, AmountDamageCondition::comparator,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(FloatValueHolder.CODEC), AmountDamageCondition::compareTo,
            AmountDamageCondition::new
    );

    @Override
    public boolean test(DataContext context) {
        return comparator.compare(context.get(KryptoniteDataContextKeys.DAMAGE_AMOUNT), compareTo.get(context));
    }

    @Override
    public DamageConditionSerializer<AmountDamageCondition> getSerializer() {
        return DamageConditionSerializers.AMOUNT.get();
    }

    public static class Serializer extends DamageConditionSerializer<AmountDamageCondition> {

        @Override
        public MapCodec<AmountDamageCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<DamageCondition, AmountDamageCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Amount")
                    .setDescription("Checks if the damage is of a specified amount.")
                    .add("comparator", TYPE_NUMBER_COMPARATOR, "Comparison operator being used")
                    .add("compare_to", TYPE_FLOAT_VALUE, "Value that is being compared against")
                    .addExampleObject(new AmountDamageCondition(NumberComparator.GREATER_OR_EQUAL, new FloatValueHolder(5)));
        }
    }

}