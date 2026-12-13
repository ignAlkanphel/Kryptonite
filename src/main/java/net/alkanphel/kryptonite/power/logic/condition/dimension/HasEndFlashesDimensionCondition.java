package net.alkanphel.kryptonite.power.logic.condition.dimension;

import com.mojang.serialization.MapCodec;
import net.alkanphel.kryptonite.power.logic.condition.dimension.internal.DimensionCondition;
import net.alkanphel.kryptonite.power.logic.condition.dimension.internal.DimensionConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.dimension.internal.DimensionConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;

public record HasEndFlashesDimensionCondition() implements DimensionCondition {

    public static final MapCodec<HasEndFlashesDimensionCondition> CODEC = MapCodec.unit(HasEndFlashesDimensionCondition::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, HasEndFlashesDimensionCondition> STREAM_CODEC = StreamCodec.unit(new HasEndFlashesDimensionCondition());

    @Override
    public boolean test(DataContext context) {
        return context.get(KryptoniteDataContextKeys.DIMENSION_TYPE).hasEndFlashes();
    }

    @Override
    public DimensionConditionSerializer<HasEndFlashesDimensionCondition> getSerializer() {
        return DimensionConditionSerializers.HAS_END_FLASHES.get();
    }

    public static class Serializer extends DimensionConditionSerializer<HasEndFlashesDimensionCondition> {

        @Override
        public MapCodec<HasEndFlashesDimensionCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<DimensionCondition, HasEndFlashesDimensionCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Has End Flashes")
                    .setDescription("Checks if the dimension has end flashes.")
                    .addExampleObject(new HasEndFlashesDimensionCondition());
        }
    }

}