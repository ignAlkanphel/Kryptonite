package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.power.logic.condition.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.threetag.palladium.logic.condition.ConditionSerializer;
import net.threetag.palladium.registry.PalladiumRegistryKeys;

public class KryptoniteConditionSerializers {

    public static final DeferredRegister<ConditionSerializer<?>> CONDITIONS_SERIALIZERS = DeferredRegister.create(PalladiumRegistryKeys.CONDITION_SERIALIZER, Kryptonite.MOD_ID);

    public static final DeferredHolder<ConditionSerializer<?>, AirCondition.Serializer> AIR = CONDITIONS_SERIALIZERS.register("air", AirCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, AttackChargeCondition.Serializer> ATTACK_CHARGE = CONDITIONS_SERIALIZERS.register("attack_charge", AttackChargeCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, BlockBreakingCondition.Serializer> BLOCK_BREAKING = CONDITIONS_SERIALIZERS.register("block_breaking", BlockBreakingCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, BlockCollisionCondition.Serializer> BLOCK_COLLISION = CONDITIONS_SERIALIZERS.register("block_collision", BlockCollisionCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, BlockCollisionHorizontalCondition.Serializer> BLOCK_COLLISION_HORIZONTAL = CONDITIONS_SERIALIZERS.register("block_collision_horizontal", BlockCollisionHorizontalCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, BlockInAnywhereCondition.Serializer> BLOCK_IN_ANYWHERE = CONDITIONS_SERIALIZERS.register("block_in_anywhere", BlockInAnywhereCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, BlockInCondition.Serializer> BLOCK_IN = CONDITIONS_SERIALIZERS.register("block_in", BlockInCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, BlockOnCondition.Serializer> BLOCK_ON = CONDITIONS_SERIALIZERS.register("block_on", BlockOnCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, CalendarCondition.Serializer> CALENDAR = CONDITIONS_SERIALIZERS.register("calendar", CalendarCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, DamageImmunityCondition.Serializer> DAMAGE_IMMUNITY = CONDITIONS_SERIALIZERS.register("damage_immunity", DamageImmunityCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, DimensionWrapperCondition.Serializer> DIMENSION = CONDITIONS_SERIALIZERS.register("dimension", DimensionWrapperCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, DistanceFromCoordinatesCondition.Serializer> DISTANCE_FROM_COORDINATES = CONDITIONS_SERIALIZERS.register("distance_from_coordinates", DistanceFromCoordinatesCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, DistanceFromEntityCondition.Serializer> DISTANCE_FROM_ENTITY = CONDITIONS_SERIALIZERS.register("distance_from_entity", DistanceFromEntityCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, KeyBindCondition.Serializer> KEY_BIND = CONDITIONS_SERIALIZERS.register("key_bind", KeyBindCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EntityAttackedLastCondition.Serializer> ENTITY_ATTACKED_LAST = CONDITIONS_SERIALIZERS.register("entity_attacked_last", EntityAttackedLastCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EntityAttackTargetCondition.Serializer> ENTITY_ATTACK_TARGET = CONDITIONS_SERIALIZERS.register("entity_attack_target", EntityAttackTargetCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EntityCollisionCondition.Serializer> ENTITY_COLLISION = CONDITIONS_SERIALIZERS.register("entity_collision", EntityCollisionCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EntityInRadiusCondition.Serializer> ENTITY_IN_RADIUS = CONDITIONS_SERIALIZERS.register("entity_in_radius", EntityInRadiusCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EntityInSightCondition.Serializer> ENTITY_IN_SIGHT = CONDITIONS_SERIALIZERS.register("entity_in_sight", EntityInSightCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EntityInstanceofCondition.Serializer> ENTITY_INSTANCEOF = CONDITIONS_SERIALIZERS.register("entity_instanceof", EntityInstanceofCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EntityRotationCondition.Serializer> ENTITY_ROTATION = CONDITIONS_SERIALIZERS.register("entity_rotation", EntityRotationCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, EquipmentCondition.Serializer> EQUIPMENT = CONDITIONS_SERIALIZERS.register("equipment", EquipmentCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, FluidHeightCondition.Serializer> FLUID_HEIGHT = CONDITIONS_SERIALIZERS.register("fluid_height", FluidHeightCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, GlowingCondition.Serializer> GLOWING = CONDITIONS_SERIALIZERS.register("glowing", GlowingCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, HasEffectCondition.Serializer> HAS_EFFECT = CONDITIONS_SERIALIZERS.register("has_effect", HasEffectCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, HasEffectPossibleCondition.Serializer> HAS_EFFECT_POSSIBLE = CONDITIONS_SERIALIZERS.register("has_effect_possible", HasEffectPossibleCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, HasRespawnCondition.Serializer> HAS_RESPAWN = CONDITIONS_SERIALIZERS.register("has_respawn", HasRespawnCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, InventoryCondition.Serializer> INVENTORY = CONDITIONS_SERIALIZERS.register("inventory", InventoryCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, NbtCondition.Serializer> NBT = CONDITIONS_SERIALIZERS.register("nbt", NbtCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, PredicateCondition.Serializer> PREDICATE = CONDITIONS_SERIALIZERS.register("predicate", PredicateCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, UsingCorrectToolCondition.Serializer> USING_CORRECT_TOOL = CONDITIONS_SERIALIZERS.register("using_correct_tool", UsingCorrectToolCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, UsingItemCondition.Serializer> USING_ITEM = CONDITIONS_SERIALIZERS.register("using_item", UsingItemCondition.Serializer::new);
    public static final DeferredHolder<ConditionSerializer<?>, UUIDCondition.Serializer> UUID = CONDITIONS_SERIALIZERS.register("uuid", UUIDCondition.Serializer::new);

}