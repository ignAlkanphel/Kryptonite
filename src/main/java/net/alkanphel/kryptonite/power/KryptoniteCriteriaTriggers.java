package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.power.logic.trigger.*;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class KryptoniteCriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> CRITERIA_TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, Kryptonite.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, CriticalHitTrigger> CRITICAL_HIT = CRITERIA_TRIGGERS.register("critical_hit", CriticalHitTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, FarmlandTrampleTrigger> FARMLAND_TRAMPLED = CRITERIA_TRIGGERS.register("farmland_trampled", FarmlandTrampleTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, ItemDroppedTrigger> ITEM_DROPPED = CRITERIA_TRIGGERS.register("item_dropped", ItemDroppedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PLAYER_JUMPED = CRITERIA_TRIGGERS.register("player_jumped", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PLAYER_LANDED = CRITERIA_TRIGGERS.register("player_landed", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PLAYER_RESPAWNED = CRITERIA_TRIGGERS.register("player_respawned", PlayerTrigger::new);

}