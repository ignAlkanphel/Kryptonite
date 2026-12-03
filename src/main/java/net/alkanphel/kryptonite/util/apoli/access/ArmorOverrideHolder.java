package net.alkanphel.kryptonite.util.apoli.access;

import java.util.Optional;

public interface ArmorOverrideHolder {
    void kryptonite$setArmorOverrides(Optional<Boolean> shouldApplyArmor, Optional<Boolean> shouldDamageArmor);
}