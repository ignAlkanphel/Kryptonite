package net.alkanphel.kryptonite.power.provider;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.power.provider.global.GlobalPowerProvider;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.threetag.palladium.power.provider.PowerProvider;
import net.threetag.palladium.registry.PalladiumRegistryKeys;

public class KryptonitePowerProvider {

    public static final DeferredRegister<PowerProvider> PROVIDERS = DeferredRegister.create(PalladiumRegistryKeys.POWER_PROVIDER, Kryptonite.MOD_ID);

    public static final DeferredHolder<PowerProvider, GlobalPowerProvider> GLOBAL = PROVIDERS.register("global", GlobalPowerProvider::new);

}