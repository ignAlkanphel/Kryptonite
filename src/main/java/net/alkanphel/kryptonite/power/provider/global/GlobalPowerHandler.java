package net.alkanphel.kryptonite.power.provider.global;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.KryptoniteConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.threetag.palladium.power.PowerUtil;

@EventBusSubscriber(modid = Kryptonite.MOD_ID)
public class GlobalPowerHandler {

    @SubscribeEvent
    public static void onDatapackReload(AddServerReloadListenersEvent e) {
        e.addListener(Kryptonite.id("global_powers"), new GlobalPowerManager());
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof LivingEntity living)) return;
        PowerUtil.getPowerHandler(living).markDirty();
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post e) {
        if (e.getEntity().level().isClientSide() || !(e.getEntity() instanceof LivingEntity living)) return;

        int tickRate = KryptoniteConfig.Server.GLOBAL_POWERS_TICK_RATE.get();
        if (tickRate > 0 && living.tickCount % tickRate == 0 && GlobalPowerManager.hasConditionalSets(living.getType())) {
            PowerUtil.getPowerHandler(living).markDirty();
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent e) {
        if (e.getPlayer() != null) {
            e.getRelevantPlayers().forEach(player -> PowerUtil.getPowerHandler(player).markDirty());
            return;
        }

        for (ServerLevel level : e.getPlayerList().getServer().getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof LivingEntity living) {
                    PowerUtil.getPowerHandler(living).markDirty();
                }
            }
        }
    }

}