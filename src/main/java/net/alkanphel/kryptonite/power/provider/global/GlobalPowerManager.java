package net.alkanphel.kryptonite.power.provider.global;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.alkanphel.kryptonite.Kryptonite;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.threetag.palladium.power.Power;
import org.jspecify.annotations.NullMarked;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;

@NullMarked
public class GlobalPowerManager extends SimpleJsonResourceReloadListener<GlobalPowerSet> {

    private static final ResourceKey<Registry<GlobalPowerSet>> KEY = ResourceKey.createRegistryKey(Kryptonite.id("global_powers"));
    private static final FileToIdConverter LISTER = FileToIdConverter.registry(KEY);

    private static volatile Map<Identifier, GlobalPowerSet> SETS = Map.of();

    public GlobalPowerManager() {
        super(GlobalPowerSet.CODEC, LISTER);
    }

    @Override
    protected Map<Identifier, GlobalPowerSet> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<Identifier, GlobalPowerSet> preparedSets = new HashMap<>();
        var ops = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
        var codec = ConditionalOps.createConditionalCodec(GlobalPowerSet.CODEC);

        for (var entry : LISTER.listMatchingResourceStacks(manager).entrySet()) {
            Identifier id = entry.getKey();

            for (Resource resource : entry.getValue()) {
                try (BufferedReader reader = resource.openAsReader()) {
                    var result = codec.parse(ops, JsonParser.parseReader(reader)).resultOrPartial(error -> Kryptonite.LOGGER.error("Couldn't parse Global Power set '{}': {}", id, error));
                    if (result.isEmpty() || result.get().isEmpty()) continue;

                    GlobalPowerSet loadedSet = result.get().get();
                    GlobalPowerSet previousSet = preparedSets.get(id);

                    List<ResourceKey<Power>> powers = new ArrayList<>();
                    if (previousSet != null && !loadedSet.replace()) {
                        powers.addAll(previousSet.powers());
                    }

                    powers.addAll(loadedSet.powers());

                    GlobalPowerSet mergedSet = new GlobalPowerSet(loadedSet.entityTypes(), loadedSet.conditions(), List.copyOf(powers), loadedSet.priority(), loadedSet.replace(), loadedSet.powerPriority());

                    preparedSets.put(id, mergedSet);
                } catch (IOException | JsonParseException | IllegalArgumentException exception) {
                    Kryptonite.LOGGER.error("Couldn't parse Global Power set '{}'", id, exception);
                }
            }
        }

        return preparedSets;
    }

    @Override
    protected void apply(Map<Identifier, GlobalPowerSet> prepared, ResourceManager manager, ProfilerFiller profiler) {
        SETS = Map.copyOf(prepared);
        GlobalPowerProvider.clearMissingPowers();

        Kryptonite.LOGGER.info("Loaded {} Global Power sets: {}", SETS.size(), SETS.keySet());
    }

    public static List<GlobalPowerSet> getApplicableSets(LivingEntity entity) {
        return SETS.entrySet()
                .stream()
                .filter(entry -> entry.getValue().doesApply(entity))
                .sorted(Map.Entry.<Identifier, GlobalPowerSet>comparingByValue().thenComparing(Map.Entry::getKey))
                .map(Map.Entry::getValue)
                .toList();
    }

    public static Map<ResourceKey<Power>, Integer> getApplicablePowers(LivingEntity entity) {
        Map<ResourceKey<Power>, Integer> powers = new LinkedHashMap<>();

        for (GlobalPowerSet set : getApplicableSets(entity)) {
            for (ResourceKey<Power> key : set.powers()) {
                powers.put(key, set.powerPriority());
            }
        }

        return Collections.unmodifiableMap(powers);
    }

    public static boolean isProvided(LivingEntity entity, Holder<Power> power) {
        ResourceKey<Power> key = power.unwrapKey().orElseThrow();
        return getApplicablePowers(entity).containsKey(key);
    }

    public static boolean hasConditionalSets(EntityType<?> type) {
        return SETS.values().stream().anyMatch(set -> set.hasConditions() && set.doesApply(type));
    }

}