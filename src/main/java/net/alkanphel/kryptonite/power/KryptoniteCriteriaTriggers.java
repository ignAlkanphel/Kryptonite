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

    public static final DeferredHolder<CriterionTrigger<?>, AnimalTamedTrigger> ANIMAL_TAMED = CRITERIA_TRIGGERS.register("animal_tamed", AnimalTamedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BlockBrokenTrigger> BLOCK_BROKEN = CRITERIA_TRIGGERS.register("block_broken", BlockBrokenTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BoneMealedTrigger> BONE_MEALED = CRITERIA_TRIGGERS.register("bone_mealed", BoneMealedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, CriticalHitTrigger> CRITICAL_HIT = CRITERIA_TRIGGERS.register("critical_hit", CriticalHitTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, FarmlandTrampledTrigger> FARMLAND_TRAMPLED = CRITERIA_TRIGGERS.register("farmland_trampled", FarmlandTrampledTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, GameEventEmittedTrigger> GAME_EVENT_EMITTED = CRITERIA_TRIGGERS.register("game_event_emitted", GameEventEmittedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, ItemDroppedTrigger> ITEM_DROPPED = CRITERIA_TRIGGERS.register("item_dropped", ItemDroppedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, ItemFishedTrigger> ITEM_FISHED = CRITERIA_TRIGGERS.register("item_fished", ItemFishedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, ItemSwappedTrigger> ITEM_SWAPPED = CRITERIA_TRIGGERS.register("item_swapped", ItemSwappedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, ItemUsedTrigger> ITEM_USED = CRITERIA_TRIGGERS.register("item_used", ItemUsedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PLAYER_JUMPED = CRITERIA_TRIGGERS.register("player_jumped", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PLAYER_LANDED = CRITERIA_TRIGGERS.register("player_landed", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PLAYER_RESPAWNED = CRITERIA_TRIGGERS.register("player_respawned", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerWokeUpTrigger> PLAYER_WOKE_UP = CRITERIA_TRIGGERS.register("player_woke_up", PlayerWokeUpTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, TotemUsedTrigger> TOTEM_USED = CRITERIA_TRIGGERS.register("totem_used", TotemUsedTrigger::new);

}