package net.alkanphel.kryptonite.power.logic.value;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteValueSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.IntegerValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.logic.value.ValueSerializer;

public class FoodSaturationValue extends IntegerValue {

    public static final MapCodec<FoodSaturationValue> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            modifyFunctionCodec()
    ).apply(instance, FoodSaturationValue::new));

    public FoodSaturationValue(String molang) {
        super(molang);
    }

    @Override
    public int getInteger(DataContext context) {
        ItemStack stack = context.getItem();
        FoodProperties food = stack.get(DataComponents.FOOD);

        return food != null ? food.nutrition() : 0;
    }

    @Override
    public ValueSerializer<?> getSerializer() {
        return KryptoniteValueSerializers.FOOD_SATURATION.get();
    }

    public static class Serializer extends IntSerializer<FoodSaturationValue> {

        @Override
        public MapCodec<FoodSaturationValue> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Value, FoodSaturationValue> builder, HolderLookup.Provider provider) {
            builder.setName("Food Saturation")
                    .setDescription("Returns how much saturation the food item restores, or 0 if the item isn't food.")
                    .addExampleObject(new FoodSaturationValue("this * 2"));
        }
    }

}