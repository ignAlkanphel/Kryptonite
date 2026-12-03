package net.alkanphel.kryptonite.util.apoli.loot;

import com.google.common.collect.BiMap;
import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.mixin.common.LootContextParamSetsAccessor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class KryptoniteLootContextKeys {
    private KryptoniteLootContextKeys() {}

    public static final ContextKeySet ANY = register(
            Identifier.fromNamespaceAndPath(Kryptonite.MOD_ID, "any"),
            new ContextKeySet.Builder()
                    .optional(LootContextParams.THIS_ENTITY)
                    .optional(LootContextParams.LAST_DAMAGE_PLAYER)
                    .optional(LootContextParams.DAMAGE_SOURCE)
                    .optional(LootContextParams.ATTACKING_ENTITY)
                    .optional(LootContextParams.DIRECT_ATTACKING_ENTITY)
                    .optional(LootContextParams.ORIGIN)
                    .optional(LootContextParams.BLOCK_STATE)
                    .optional(LootContextParams.BLOCK_ENTITY)
                    .optional(LootContextParams.TOOL)
                    .optional(LootContextParams.EXPLOSION_RADIUS)
    );

    public static void init() {}

    private static ContextKeySet register(Identifier id, ContextKeySet.Builder builder) {
        ContextKeySet contextKeySet = builder.build();
        BiMap<Identifier, ContextKeySet> registry = LootContextParamSetsAccessor.kryptonite$getRegistry();

        if (registry.containsKey(id)) {
            throw new IllegalStateException("Loot table parameter set \"" + id + "\" is already registered!");
        }

        registry.put(id, contextKeySet);
        return contextKeySet;
    }

}