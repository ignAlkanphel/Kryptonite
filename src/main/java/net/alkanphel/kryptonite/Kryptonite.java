package net.alkanphel.kryptonite;

import com.mojang.logging.LogUtils;
import net.alkanphel.kryptonite.network.KryptoniteNetwork;
import net.alkanphel.kryptonite.power.*;
import net.alkanphel.kryptonite.power.compat.curios.KryptoniteCuriosCompatImpl;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializers;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemActionSerializers;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageConditionSerializers;
import net.alkanphel.kryptonite.power.logic.condition.dimension.internal.DimensionConditionSerializers;
import net.alkanphel.kryptonite.power.logic.condition.item.internal.ItemConditionSerializers;
import net.alkanphel.kryptonite.power.provider.KryptonitePowerProvider;
import net.alkanphel.kryptonite.proxy.KryptoniteProxy;
import net.alkanphel.kryptonite.power.KryptoniteAttachments;
import net.alkanphel.kryptonite.util.apoli.loot.KryptoniteLootContextKeys;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(Kryptonite.MOD_ID)
@EventBusSubscriber(modid = Kryptonite.MOD_ID)
public class Kryptonite {

    public static final String MOD_ID = "kryptonite";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static KryptoniteProxy PROXY = new KryptoniteProxy();

    public Kryptonite(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, KryptoniteConfig.Client.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, KryptoniteConfig.Server.SPEC);

        KryptoniteAttachments.ATTACHMENT_TYPES.register(modEventBus);
        KryptoniteCriteriaTriggers.CRITERIA_TRIGGERS.register(modEventBus);
        KryptoniteActionSerializers.ACTION_SERIALIZERS.register(modEventBus);
        KryptoniteAbilitySerializers.ABILITIES_SERIALIZERS.register(modEventBus);
        KryptoniteConditionSerializers.CONDITIONS_SERIALIZERS.register(modEventBus);
        BlockActionSerializers.BLOCK_ACTION_SERIALIZERS.register(modEventBus);
        ItemActionSerializers.ITEM_ACTION_SERIALIZERS.register(modEventBus);
        BlockConditionSerializers.BLOCK_CONDITION_SERIALIZERS.register(modEventBus);
        ItemConditionSerializers.ITEM_CONDITION_SERIALIZERS.register(modEventBus);
        DimensionConditionSerializers.DIMENSION_CONDITION_SERIALIZERS.register(modEventBus);
        DamageConditionSerializers.DAMAGE_CONDITION_SERIALIZERS.register(modEventBus);
        KryptoniteValueSerializers.VALUE_SERIALIZERS.register(modEventBus);
        KryptonitePowerProvider.PROVIDERS.register(modEventBus);

        KryptoniteLootContextKeys.init();
        KryptoniteNetwork.init();

        if (ModList.get().isLoaded("curios")) {
            KryptoniteCuriosCompatImpl.register();
        }
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}