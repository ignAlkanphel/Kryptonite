package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.power.logic.value.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.threetag.palladium.logic.value.ValueSerializer;
import net.threetag.palladium.registry.PalladiumRegistryKeys;

public class KryptoniteValueSerializers {
    public static final DeferredRegister<ValueSerializer<?>> VALUE_SERIALIZERS = DeferredRegister.create(PalladiumRegistryKeys.VALUE_SERIALIZER, Kryptonite.MOD_ID);

    public static final DeferredHolder<ValueSerializer<?>, AttackChargeValue.Serializer> ATTACK_CHARGE = VALUE_SERIALIZERS.register("attack_charge", AttackChargeValue.Serializer::new);
    public static final DeferredHolder<ValueSerializer<?>, DifficultyValue.Serializer> DIFFICULTY = VALUE_SERIALIZERS.register("difficulty", DifficultyValue.Serializer::new);
    public static final DeferredHolder<ValueSerializer<?>, EntityTypeValue.Serializer> ENTITY_TYPE = VALUE_SERIALIZERS.register("entity_type", EntityTypeValue.Serializer::new);
    public static final DeferredHolder<ValueSerializer<?>, FoodNutritionValue.Serializer> FOOD_NUTRITION = VALUE_SERIALIZERS.register("food_nutrition", FoodNutritionValue.Serializer::new);
    public static final DeferredHolder<ValueSerializer<?>, FoodSaturationValue.Serializer> FOOD_SATURATION = VALUE_SERIALIZERS.register("food_saturation", FoodSaturationValue.Serializer::new);

}