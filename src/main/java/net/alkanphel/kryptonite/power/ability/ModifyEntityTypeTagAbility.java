package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.alkanphel.kryptonite.network.p2c.S2CSyncEntityTypeTagCache;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import org.jetbrains.annotations.ApiStatus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ModifyEntityTypeTagAbility extends Ability {

    private static final Map<Identifier, Collection<Identifier>> ENTITY_TYPE_SUB_TAGS = new ConcurrentHashMap<>();
    private static final String ENTITY_TYPE_TAG_PATH = Registries.tagsDirPath(Registries.ENTITY_TYPE);

    public static final MapCodec<ModifyEntityTypeTagAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TagKey.codec(Registries.ENTITY_TYPE).optionalFieldOf("tag_type").forGetter(a -> a.tag),
            Value.CODEC.optionalFieldOf("entity_type").forGetter(a -> a.entityType),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyEntityTypeTagAbility::new));

    public final Optional<TagKey<EntityType<?>>> tag;
    public final Optional<Value> entityType;

    public ModifyEntityTypeTagAbility(Optional<TagKey<EntityType<?>>> tag, Optional<Value> entityType, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(properties, conditions, energyBarUsages);
        this.tag = tag;
        this.entityType = entityType;
    }

    public boolean doesApply(LivingEntity entity, TagKey<EntityType<?>> typeTag) {
        return this.matchesTag(entity, typeTag) || this.matchesEntityType(entity, typeTag);
    }

    private boolean matchesTag(LivingEntity entity, TagKey<EntityType<?>> typeTag) {
        return this.tag.map(tag -> Objects.equals(typeTag, tag) || ENTITY_TYPE_SUB_TAGS.getOrDefault(typeTag.location(), Set.of())
                .stream()
                .map(id -> TagKey.create(Registries.ENTITY_TYPE, id))
                .anyMatch(subTag -> this.doesApply(entity, subTag))).orElse(false);
    }

    private boolean matchesEntityType(LivingEntity entity, TagKey<EntityType<?>> typeTag) {
        return this.entityType.map(value -> {
            Identifier id = value.getAsIdentifier(DataContext.forEntity(entity), null);
            EntityType<?> entityType = id != null ? BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null) : null;
            return entityType != null && entityType.builtInRegistryHolder().tags().anyMatch(typeTag::equals);
        }).orElse(false);
    }

    public static boolean isInTag(Entity entity, TagKey<EntityType<?>> typeTag) {
        if (!(entity instanceof LivingEntity living)) return false;

        return AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.MODIFY_ENTITY_TYPE_TAG.get())
                .stream()
                .anyMatch(instance -> instance.getAbility().doesApply(living, typeTag));
    }

    @ApiStatus.Internal
    public static void setTagCache(String directory, Map<Identifier, List<TagLoader.EntryWithSource>> builders) {
        if (ENTITY_TYPE_TAG_PATH.equals(directory)) {
            resetTagCache();

            builders.forEach((id, entries) -> entries
                    .stream()
                    .map(TagLoader.EntryWithSource::entry)
                    .filter(TagEntry::isTag)
                    .forEach(entry -> ENTITY_TYPE_SUB_TAGS
                            .computeIfAbsent(id, k -> new ObjectArraySet<>())
                            .add(entry.getId())));
        }
    }

    @ApiStatus.Internal
    public static void resetTagCache() {
        ENTITY_TYPE_SUB_TAGS.clear();
    }

    @ApiStatus.Internal
    public static void receiveTagCache(S2CSyncEntityTypeTagCache packet) {
        ENTITY_TYPE_SUB_TAGS.clear();
        ENTITY_TYPE_SUB_TAGS.putAll(packet.subTags());
    }

    @ApiStatus.Internal
    public static void sendTagCache(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new S2CSyncEntityTypeTagCache(ENTITY_TYPE_SUB_TAGS));
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_ENTITY_TYPE_TAG.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyEntityTypeTagAbility> {

        @Override
        public MapCodec<ModifyEntityTypeTagAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyEntityTypeTagAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Makes the entity be apart of the specified entity type tag (including sub-tags).")
                    .addOptional("tag_type", KryptoniteDocumented.TYPE_ENTITY_TYPE_TAG, "The specified entity type tag.")
                    .addOptional("entity_type", TYPE_DYNAMIC_IDENTIFIER, "The specified entity type whose tags should be inherited.")
                    .addExampleObject(new ModifyEntityTypeTagAbility(Optional.of(TagKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("powder_snow_walkable_mobs"))), Optional.empty(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new ModifyEntityTypeTagAbility(Optional.empty(), Optional.of(StaticValue.of("minecraft:villager")), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}