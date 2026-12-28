package net.alkanphel.kryptonite.power.logic.value;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteValueSerializers;
import net.minecraft.core.HolderLookup;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.IntegerValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.logic.value.ValueSerializer;

public class DifficultyValue extends IntegerValue {

    public static final MapCodec<DifficultyValue> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            modifyFunctionCodec()
    ).apply(instance, DifficultyValue::new));

    public DifficultyValue(String molang) {
        super(molang);
    }

    @Override
    public int getInteger(DataContext context) {
        var level = context.getLevel();
        if (level == null) return 0;

        return level.getLevelData().getDifficulty().getId();
    }

    @Override
    public ValueSerializer<?> getSerializer() {
        return KryptoniteValueSerializers.DIFFICULTY.get();
    }

    public static class Serializer extends IntSerializer<DifficultyValue> {

        @Override
        public MapCodec<DifficultyValue> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Value, DifficultyValue> builder, HolderLookup.Provider provider) {
            builder.setName("Difficulty")
                    .setDescription("Returns the current world difficulty as an integer: 0 for peaceful, 1 for easy, 2 for normal, and 3 for hard.")
                    .addExampleObject(new DifficultyValue("this + 1"));
        }
    }

}