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

public class GlobalPowerProvider extends PowerProvider {

    @Override
    public void providePowers(LivingEntity entity, EntityPowerHandler handler, PowerCollector collector) {
        var powers = GlobalPowerManager.getApplicablePowers(entity);
        var lookup = entity.registryAccess().lookupOrThrow(PalladiumRegistryKeys.POWER);

        for (var entry : powers.entrySet()) {
            ResourceKey<Power> key = entry.getKey();
            lookup.get(key).ifPresentOrElse(power -> collector.addPower(power, entry.getValue(), Validator::new), () -> Kryptonite.LOGGER.warn("Global Power {} could not be found in the power registry", key.identifier()));
        }
    }

    public record Validator() implements PowerValidator {

        @Override
        public boolean stillValid(LivingEntity entity, Holder<Power> power) {
            return GlobalPowerManager.isProvided(entity, power);
        }
    }

}