package net.alkanphel.kryptonite.power.logic.value;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteValueSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StringValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.logic.value.ValueSerializer;

public class EntityTypeValue extends StringValue {

    public static final MapCodec<EntityTypeValue> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            modifyFunctionCodec()
    ).apply(instance, EntityTypeValue::new));

    public EntityTypeValue(String molang) {
        super(molang);
    }

    @Override
    public String getString(DataContext context) {
        Entity entity = context.getEntity();
        return entity != null ? EntityType.getKey(entity.getType()).toString() : "";
    }

    @Override
    public ValueSerializer<?> getSerializer() {
        return KryptoniteValueSerializers.ENTITY_TYPE.get();
    }

    public static class Serializer extends StringSerializer<EntityTypeValue> {

        @Override
        public MapCodec<EntityTypeValue> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Value, EntityTypeValue> builder, HolderLookup.Provider provider) {
            builder.setName("Entity Type")
                    .setDescription("Returns the entity type identifier of the entity as a string, or empty if no entity found in the current context.")
                    .addExampleObject(new EntityTypeValue(""));
        }
    }

}