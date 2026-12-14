package net.alkanphel.kryptonite.power.provider.global;

import net.alkanphel.kryptonite.Kryptonite;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.power.EntityPowerHandler;
import net.threetag.palladium.power.Power;
import net.threetag.palladium.power.PowerCollector;
import net.threetag.palladium.power.PowerValidator;
import net.threetag.palladium.power.provider.PowerProvider;
import net.threetag.palladium.registry.PalladiumRegistryKeys;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class GlobalPowerProvider extends PowerProvider {

    private static final Set<ResourceKey<Power>> MISSING_POWERS = ConcurrentHashMap.newKeySet();

    @Override
    public void providePowers(LivingEntity entity, EntityPowerHandler handler, PowerCollector collector) {
        var powers = GlobalPowerManager.getApplicablePowers(entity);
        var lookup = entity.registryAccess().lookupOrThrow(PalladiumRegistryKeys.POWER);

        for (var entry : powers.entrySet()) {
            ResourceKey<Power> key = entry.getKey();
            var power = lookup.get(key);

            if (power.isPresent()) {
                collector.addPower(power.get(), entry.getValue(), Validator::new);
            } else if (MISSING_POWERS.add(key)) {
                Kryptonite.LOGGER.warn("Global Power {} could not be found in the power registry", key.identifier());
            }
        }
    }

    public record Validator() implements PowerValidator {

        @Override
        public boolean stillValid(LivingEntity entity, Holder<Power> power) {
            return GlobalPowerManager.isProvided(entity, power);
        }
    }

    public static void clearMissingPowers() {
        MISSING_POWERS.clear();
    }

}