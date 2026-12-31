package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.power.ability.*;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.alkanphel.kryptonite.util.apoli.BlockUsePhase;
import net.alkanphel.kryptonite.util.apoli.ability.Prioritized;
import net.alkanphel.kryptonite.util.apoli.ability.PriorityPhase;
import net.alkanphel.kryptonite.util.apoli.StackClickPhase;
import net.alkanphel.kryptonite.util.apoli.access.ArmorOverrideHolder;
import net.alkanphel.kryptonite.util.apoli.access.BlockBreakDirectionHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.power.ability.AbilityUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = Kryptonite.MOD_ID)
public class KryptoniteAbilityEventHandler {

    @SubscribeEvent // Modify Entity Type Tag ability
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(ModifyEntityTypeTagAbility::sendTagCache);
    }

    @SubscribeEvent // Item On Item ability
    public static void onItemStackedOnOther(ItemStackedOnOtherEvent e) {
        Player player = e.getPlayer();
        Slot slot = e.getSlot();

        ClickAction clickAction = e.getClickAction();

        SlotAccess slotSlotAccess = SlotAccess.of(slot::getItem, slot::set);
        SlotAccess cursorSlotAccess = e.getCarriedSlotAccess();

        boolean handled = ItemOnItemAbility.runActions(player, PriorityPhase.BEFORE, StackClickPhase.CURSOR, clickAction, slot, slotSlotAccess, cursorSlotAccess)
                || cursorSlotAccess.get().overrideStackedOnOther(slot, clickAction, player)
                || ItemOnItemAbility.runActions(player, PriorityPhase.AFTER, StackClickPhase.CURSOR, clickAction, slot, slotSlotAccess, cursorSlotAccess)
                || ItemOnItemAbility.runActions(player, PriorityPhase.BEFORE, StackClickPhase.SLOT, clickAction, slot, slotSlotAccess, cursorSlotAccess)
                || slotSlotAccess.get().overrideOtherStackedOnMe(cursorSlotAccess.get(), slot, clickAction, player, cursorSlotAccess)
                || ItemOnItemAbility.runActions(player, PriorityPhase.AFTER, StackClickPhase.SLOT, clickAction, slot, slotSlotAccess, cursorSlotAccess);

        if (handled) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent // Modify Knockback ability (capture)
    public static void onCaptureIncomingDamageKnockback(LivingIncomingDamageEvent e) {
        LivingEntity target = e.getEntity();
        Entity attacker = e.getSource().getEntity();

        List<KryptoniteAttachments.PendingKnockbackModifier> pending = new ArrayList<>();

        if (attacker instanceof LivingEntity livingAttacker) {
            for (AbilityInstance<ModifyKnockbackAbility> instance : AbilityUtil.getEnabledInstances(livingAttacker, KryptoniteAbilitySerializers.MODIFY_KNOCKBACK.get())) {
                DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, livingAttacker, instance), e.getSource(), e.getAmount());
                if (!instance.getAbility().doesApplyToTarget(context)) continue;

                pending.add(new KryptoniteAttachments.PendingKnockbackModifier(livingAttacker, instance, e.getSource(), e.getAmount()));
            }
        }

        target.setData(KryptoniteAttachments.PENDING_KNOCKBACK_MODIFIER.get(), pending);
    }

    @SubscribeEvent // Modify Knockback ability
    public static void onLivingKnockback(LivingKnockBackEvent e) {
        LivingEntity entity = e.getEntity();

        float strength = e.getStrength();
        double ratioX = e.getRatioX();
        double ratioZ = e.getRatioZ();

        // SELF
        for (AbilityInstance<ModifyKnockbackAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_KNOCKBACK.get())) {
            if (!instance.getAbility().doesApplyToSelf()) continue;
            strength = instance.getAbility().applyStrength(strength, entity, instance);
            ratioX = instance.getAbility().applyRatioX(ratioX, entity, instance);
            ratioZ = instance.getAbility().applyRatioZ(ratioZ, entity, instance);
        }

        // OTHER
        List<KryptoniteAttachments.PendingKnockbackModifier> pending = entity.getData(KryptoniteAttachments.PENDING_KNOCKBACK_MODIFIER.get());
        for (KryptoniteAttachments.PendingKnockbackModifier mod : pending) {
            strength = mod.instance().getAbility().applyStrength(strength, mod.attacker(), mod.instance());
            ratioX = mod.instance().getAbility().applyRatioX(ratioX, mod.attacker(), mod.instance());
            ratioZ = mod.instance().getAbility().applyRatioZ(ratioZ, mod.attacker(), mod.instance());
        }

        e.setStrength(strength);
        e.setRatioX(ratioX);
        e.setRatioZ(ratioZ);

        entity.setData(KryptoniteAttachments.PENDING_KNOCKBACK_MODIFIER.get(), new ArrayList<>());
        if (e.isCanceled()) return;

        // SELF
        for (AbilityInstance<ModifyKnockbackAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_KNOCKBACK.get())) {
            if (instance.getAbility().doesApplyToSelf()) {
                instance.getAbility().runTargetActions(DataContext.forAbility(entity, instance));
            }
        }

        // OTHER
        for (KryptoniteAttachments.PendingKnockbackModifier mod : pending) {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(entity, mod.attacker(), mod.instance()), mod.damageSource(), mod.damageAmount());
            mod.instance().getAbility().runTargetActions(context);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH) // Modify Damage Dealt ability
    public static void onLivingIncomingDamageDealt(LivingIncomingDamageEvent e) {
        DamageSource damageSource = e.getSource();
        if (!(damageSource.getEntity() instanceof LivingEntity attacker)) return;

        LivingEntity target = e.getEntity();
        float damage = e.getAmount();

        var instances = AbilityUtil.getEnabledInstances(attacker, KryptoniteAbilitySerializers.MODIFY_DAMAGE_DEALT.get()).stream().filter(instance -> {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, attacker, instance), damageSource, damage);
            return instance.getAbility().doesApply(context);
        }).toList();

        if (instances.isEmpty()) return;

        float newDamage = damage;

        for (AbilityInstance<ModifyDamageDealtAbility> instance : instances) {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, attacker, instance), damageSource, damage);
            DataContext modifierContext = KryptoniteDataContext.withDamage(DataContext.forAbility(attacker, instance), damageSource, damage);

            newDamage = instance.getAbility().applyModifiers(newDamage, modifierContext);
            instance.getAbility().runActions(context);
        }

        e.setAmount(newDamage);
    }

    @SubscribeEvent
    public static void onLivingIncomingDamageTaken(LivingIncomingDamageEvent e) {
        LivingEntity target = e.getEntity();
        DamageSource damageSource = e.getSource();
        float damageAmount = e.getAmount();
        Entity source = damageSource.getEntity();

        // Modify Damage Taken ability (reset ArmorOverrides)
        ((ArmorOverrideHolder) target).kryptonite$setArmorOverrides(Optional.empty(), Optional.empty());

        // Prevent Damage ability
        for (AbilityInstance<PreventDamageAbility> instance : AbilityUtil.getEnabledInstances(target, KryptoniteAbilitySerializers.PREVENT_DAMAGE.get())) {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAbility(target, instance), damageSource, damageAmount);
            if (PreventDamageAbility.isImmuneAgainst(instance, context)) {
                e.setAmount(0);
                e.setCanceled(true);
                return; // return to prevent 'Modify Damage Taken'
            }
        }

        // Modify Damage Taken ability
        var modifyDamageTakenInstances = AbilityUtil.getEnabledInstances(target, KryptoniteAbilitySerializers.MODIFY_DAMAGE_TAKEN.get()).stream().filter(instance -> {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, source, instance), damageSource, damageAmount);
            return instance.getAbility().doesApply(context, source != null);
        }).toList();

        if (modifyDamageTakenInstances.isEmpty()) return;

        float newDamage = damageAmount;

        for (AbilityInstance<ModifyDamageTakenAbility> instance : modifyDamageTakenInstances) {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, source, instance), damageSource, damageAmount);
            DataContext modifierContext = KryptoniteDataContext.withDamage(DataContext.forAbility(target, instance), damageSource, damageAmount);

            newDamage = instance.getAbility().applyModifiers(newDamage, modifierContext);
            instance.getAbility().runActions(context);
        }

        e.setAmount(newDamage);

        // Modify Damage Taken ability (armor part)
        long reduces = modifyDamageTakenInstances
                .stream()
                .filter(instance -> instance.getAbility().modifiesArmorReduction() && instance.getAbility().shouldArmorReduceDamage(target))
                .count();
        long doesNotReduce = modifyDamageTakenInstances
                .stream()
                .filter(instance -> instance.getAbility().modifiesArmorReduction() && !instance.getAbility().shouldArmorReduceDamage(target))
                .count();
        Optional<Boolean> shouldApplyArmor = reduces == doesNotReduce ? Optional.empty() : Optional.of(reduces > doesNotReduce);

        long losesDurability = modifyDamageTakenInstances
                .stream()
                .filter(instance -> instance.getAbility().modifiesArmorDurability() && instance.getAbility().shouldArmorLoseDurability(target))
                .count();
        long keepsDurability = modifyDamageTakenInstances
                .stream()
                .filter(instance -> instance.getAbility().modifiesArmorDurability() && !instance.getAbility().shouldArmorLoseDurability(target))
                .count();
        Optional<Boolean> shouldDamageArmor = losesDurability == keepsDurability ? Optional.empty() : Optional.of(losesDurability > keepsDurability);

        // Modify Damage Taken ability (set ArmorOverrides)
        ((ArmorOverrideHolder) target).kryptonite$setArmorOverrides(shouldApplyArmor, shouldDamageArmor);
    }

    @SubscribeEvent // Modify Damage Taken ability (armor part)
    public static void onArmorHurt(ArmorHurtEvent e) {
        LivingEntity target = e.getEntity();

        var instances = AbilityUtil.getEnabledInstances(target, KryptoniteAbilitySerializers.MODIFY_DAMAGE_TAKEN.get()).stream().filter(instance -> instance.getAbility().modifiesArmorDurability()).toList();
        if (instances.isEmpty()) return;

        long losesDurability = instances
                .stream()
                .filter(instance -> instance.getAbility().shouldArmorLoseDurability(target))
                .count();
        long keepsDurability = instances
                .stream()
                .filter(instance -> !instance.getAbility().shouldArmorLoseDurability(target))
                .count();
        if (losesDurability == keepsDurability) return;

        if (keepsDurability > losesDurability) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDeath(LivingDeathEvent e) {
        LivingEntity target = e.getEntity();
        DamageSource damageSource = e.getSource();
        Entity attacker = damageSource.getEntity();
        float damageAmount = target.getMaxHealth();

        // Prevent Death ability
        if (PreventDeathAbility.tryPreventDeath(target, damageSource, damageAmount)) {
            target.setHealth(1.0F);
            e.setCanceled(true);
            return; // stops actions running for 'Action On Death'
        }

        // Action On Death ability
        for (AbilityInstance<ActionOnDeathAbility> instance : AbilityUtil.getEnabledInstances(target, KryptoniteAbilitySerializers.ACTION_ON_DEATH.get())) {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, attacker, instance), damageSource, damageAmount);
            if (!instance.getAbility().doesApply(context)) continue;

            instance.getAbility().runActions(context);
        }

        // Action On Kill ability
        if (attacker instanceof LivingEntity source) {
            for (AbilityInstance<ActionOnKillAbility> instance : AbilityUtil.getEnabledInstances(source, KryptoniteAbilitySerializers.ACTION_ON_KILL.get())) {
                DataContext conditionContext = KryptoniteDataContext.withDamage(DataContext.forAffected(source, target, instance), damageSource, damageAmount);
                if (!instance.getAbility().doesApply(conditionContext)) continue;

                DataContext actionContext = KryptoniteDataContext.withDamage(DataContext.forAffected(target, source, instance), damageSource, damageAmount);
                instance.getAbility().runActions(actionContext);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post e) {
        LivingEntity target = e.getEntity();
        Entity attacker = e.getSource().getEntity();
        DamageSource damageSource = e.getSource();
        float amount = e.getInflictedDamage();

        // Action On Hit ability
        if (attacker instanceof LivingEntity livingAttacker) {
            for (AbilityInstance<ActionOnHitAbility> instance : AbilityUtil.getEnabledInstances(livingAttacker, KryptoniteAbilitySerializers.ACTION_ON_HIT.get())) {
                DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, livingAttacker, instance), damageSource, amount);
                if (!instance.getAbility().doesApply(context)) continue;

                instance.getAbility().runActions(context);
            }
        }

        // Action On Hurt ability
        for (AbilityInstance<ActionOnHurtAbility> instance : AbilityUtil.getEnabledInstances(target, KryptoniteAbilitySerializers.ACTION_ON_HURT.get())) {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, attacker, instance), damageSource, amount);
            if (!instance.getAbility().doesApply(context)) continue;

            instance.getAbility().runActions(context);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onCriticalHit(CriticalHitEvent e) {
        Player player = e.getEntity();
        Entity target = e.getTarget();

        // Prevent Critical Hit
        if (PreventCriticalHitAbility.shouldPreventCrit(player, target)) {
            e.setCriticalHit(false);
            e.setDamageMultiplier(1.0F);
            return; // stops actions running for 'Action On Critical Hit'
        }

        // Action On Critical Hit & Critical Hit trigger
        if (!(player instanceof ServerPlayer serverPlayer) || !e.isCriticalHit()) return;

        KryptoniteCriteriaTriggers.CRITICAL_HIT.get().trigger(serverPlayer, target);

        for (AbilityInstance<ActionOnCriticalHitAbility> instance : AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.ACTION_ON_CRITICAL_HIT.get())) {
            if (instance.getAbility().doesApply(serverPlayer, target, instance)) {
                instance.getAbility().runActions(serverPlayer, target, instance);
            }
        }
    }

    @SubscribeEvent // Modify Invulnerability Ticks ability
    public static void onLivingIncomingDamageHurtTicks(LivingIncomingDamageEvent e) {
        LivingEntity target = e.getEntity();
        Entity attacker = e.getSource().getEntity();
        DamageSource damageSource = e.getSource();
        float amount = e.getAmount();

        // Modify Invulnerability Ticks ability (SELF)
        for (AbilityInstance<ModifyInvulnerabilityTicksAbility> instance : AbilityUtil.getEnabledInstances(target, KryptoniteAbilitySerializers.MODIFY_INVULNERABILITY_TICKS.get())) {
            DataContext context = KryptoniteDataContext.withDamage(DataContext.forAbility(target, instance), damageSource, amount);
            if (!instance.getAbility().doesApplyToSelf(context)) continue;

            instance.getAbility().applyModifiers(e, context);
            instance.getAbility().runActions(context);
        }

        // Modify Invulnerability Ticks ability (OTHER)
        if (attacker instanceof LivingEntity livingAttacker) {
            for (AbilityInstance<ModifyInvulnerabilityTicksAbility> instance : AbilityUtil.getEnabledInstances(livingAttacker, KryptoniteAbilitySerializers.MODIFY_INVULNERABILITY_TICKS.get())) {
                DataContext context = KryptoniteDataContext.withDamage(DataContext.forAffected(target, livingAttacker, instance), damageSource, amount);
                if (!instance.getAbility().doesApplyToTarget(context)) continue;

                instance.getAbility().applyModifiers(e, context);
                instance.getAbility().runActions(context);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingUseTotem(LivingUseTotemEvent e) {
        LivingEntity entity = e.getEntity();
        DamageSource source = e.getSource();
        float damage = entity.getMaxHealth();
        InteractionHand hand = e.getHandHolding();

        DataContext context = KryptoniteDataContext.forDamage(entity, source, damage);

        // Prevent Totem Use ability
        if (PreventTotemUseAbility.doesPrevent(entity, context, hand)) {
            e.setCanceled(true);
            return; // stops actions running for 'Action On Totem Use'
        }

        // Action On Totem Use ability
        for (AbilityInstance<ActionOnTotemUseAbility> instance : AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.ACTION_ON_TOTEM_USE.get())) {
            if (instance.getAbility().doesApply(context, hand)) {
                instance.getAbility().runActions(context);
            }
        }

        // Totem Used trigger
        if (entity instanceof ServerPlayer serverPlayer) {
            KryptoniteCriteriaTriggers.TOTEM_USED.get().trigger(serverPlayer, context, hand);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW) // Modify Healing ability
    public static void onLivingHealModify(LivingHealEvent e) {
        LivingEntity entity = e.getEntity();
        float amount = e.getAmount();

        var instances = AbilityUtil.getEnabledInstances(entity, KryptoniteAbilitySerializers.MODIFY_HEALING.get());
        if (instances.isEmpty()) return;

        float newAmount = amount;

        for (AbilityInstance<ModifyHealingAbility> instance : instances) {
            newAmount = instance.getAbility().applyModifiers(newAmount, instance, entity);
        }

        e.setAmount(Math.max(0F, newAmount));
    }


    // ------------------------------------------------------------------------------------------------------------------------


    @SubscribeEvent // Action On Item Drop ability
    public static void onItemToss(ItemTossEvent e) {
        LivingEntity living = e.getPlayer();
        if (living.level().isClientSide()) return;

        ItemStack stack = e.getEntity().getItem();
        SlotAccess slotAccess = SlotAccess.of(() -> stack, s -> e.getEntity().setItem(s));
        DataContext context = KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(living, living.level(), stack), slotAccess);

        for (AbilityInstance<ActionOnItemDropAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.ACTION_ON_ITEM_DROP.get())) {
            if (!instance.getAbility().doesApply(context)) continue;

            instance.getAbility().runActions(context);
        }

        // Item Dropped trigger
        if (living instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.ITEM_DROPPED.get().trigger(player, context);
        }
    }

    @SubscribeEvent // Action On Item Swap ability
    public static void onItemSwap(LivingSwapItemsEvent.Hands e) {
        LivingEntity holder = e.getEntity();
        if (holder.level().isClientSide()) return;

        ItemStack mainStack = e.getItemSwappedToMainHand();
        ItemStack offStack = e.getItemSwappedToOffHand();

        SlotAccess mainReference = SlotAccess.of(e::getItemSwappedToMainHand, e::setItemSwappedToMainHand);
        SlotAccess offReference = SlotAccess.of(e::getItemSwappedToOffHand, e::setItemSwappedToOffHand);

        DataContext mainContext = KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(holder, holder.level(), mainStack), mainReference);
        DataContext offContext = KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(holder, holder.level(), offStack), offReference);

        for (AbilityInstance<ActionOnItemSwapAbility> instance : AbilityUtil.getEnabledInstances(holder, KryptoniteAbilitySerializers.ACTION_ON_ITEM_SWAP.get())) {
            if (!instance.getAbility().doesApply(mainContext, offContext)) continue;

            instance.getAbility().runActions(mainContext, offContext);
        }

        // Item Swapped trigger
        if (holder instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.ITEM_SWAPPED.get().trigger(player, mainContext, offContext);
        }
    }

    @SubscribeEvent // Action On Item Fished ability
    public static void onItemFished(ItemFishedEvent e) {
        Player player = e.getEntity();
        NonNullList<@NotNull ItemStack> drops = e.getDrops();

        for (int i = 0; i < drops.size(); i++) {
            ItemStack stack = drops.get(i);
            SlotAccess slotAccess = SlotAccess.forListElement(drops, i);
            DataContext context = KryptoniteDataContext.withSlotAccess(KryptoniteDataContext.forItem(player, player.level(), stack), slotAccess);

            for (AbilityInstance<ActionOnItemFishedAbility> instance : AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.ACTION_ON_ITEM_FISHED.get())) {
                if (!instance.getAbility().doesApply(context)) continue;

                instance.getAbility().runActions(context);
            }

            // Item Fished trigger
            if (player instanceof ServerPlayer serverPlayer) {
                KryptoniteCriteriaTriggers.ITEM_FISHED.get().trigger(serverPlayer, context);
            }
        }
    }

    @SubscribeEvent // Action On Item Use ability & Item Used trigger (instant trigger)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem e) {
        Player holder = e.getEntity();
        ItemStack stack = e.getItemStack();

        if (stack.getUseDuration(holder) == 0) {
            ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.INSTANT), PriorityPhase.BEFORE);

            if (holder instanceof ServerPlayer player) {
                KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.INSTANT), PriorityPhase.BEFORE);
            }
        }
    }

    @SubscribeEvent // Action On Item Use ability & Item Used trigger (start trigger)
    public static void onUseItemStart(LivingEntityUseItemEvent.Start e) {
        LivingEntity holder = e.getEntity();
        ItemStack stack = e.getItem();

        ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.START), PriorityPhase.BEFORE);

        if (holder instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.START), PriorityPhase.BEFORE);
        }

        if (!e.isCanceled() && e.getDuration() > 0) {
            ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.START), PriorityPhase.AFTER);

            if (holder instanceof ServerPlayer player) {
                KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.START), PriorityPhase.AFTER);
            }
        }
    }

    @SubscribeEvent // Action On Item Use ability & Item Used trigger (tick trigger)
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick e) {
        LivingEntity holder = e.getEntity();
        ItemStack stack = e.getItem();

        ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.TICK), PriorityPhase.BEFORE);

        if (holder instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.TICK), PriorityPhase.BEFORE);
        }

        if (!e.isCanceled() && e.getDuration() > 0) {
            ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.TICK), PriorityPhase.AFTER);

            if (holder instanceof ServerPlayer player) {
                KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.TICK), PriorityPhase.AFTER);
            }
        }
    }

    @SubscribeEvent // Action On Item Use ability & Item Used trigger (stop trigger)
    public static void onUseItemStop(LivingEntityUseItemEvent.Stop e) {
        LivingEntity holder = e.getEntity();
        ItemStack stack = e.getItem();

        ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.STOP), PriorityPhase.BEFORE);

        if (holder instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.STOP), PriorityPhase.BEFORE);
        }

        if (!e.isCanceled()) {
            ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.STOP), PriorityPhase.AFTER);

            if (holder instanceof ServerPlayer player) {
                KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.STOP), PriorityPhase.AFTER);
            }
        }
    }

    @SubscribeEvent // Action On Item Use ability & Item Used trigger (finish trigger)
    public static void onUseItemFinish(LivingEntityUseItemEvent.Finish e) {
        LivingEntity holder = e.getEntity();
        ItemStack stack = e.getItem();

        ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.FINISH), PriorityPhase.BEFORE);

        if (holder instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.FINISH), PriorityPhase.BEFORE);
        }

        ActionOnItemUseAbility.apply(holder, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.FINISH), PriorityPhase.AFTER);

        if (holder instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.ITEM_USED.get().trigger(player, stack, EnumSet.of(ActionOnItemUseAbility.PhaseType.FINISH), PriorityPhase.AFTER);
        }
    }


    // ------------------------------------------------------------------------------------------------------------------------


    @SubscribeEvent // Modify Block Harvest ability
    public static void onPlayerHarvestCheck(PlayerEvent.HarvestCheck e) {
        LivingEntity living = e.getEntity();
        Level level = living.level();
        BlockPos blockPos = e.getPos();

        DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(DataContext.forEntity(living), level, blockPos, e.getTargetBlock(), level.getBlockEntity(blockPos));
        ModifyBlockHarvestAbility.resolve(living, blockContext).ifPresent(e::setCanHarvest);
    }

    @SubscribeEvent // Prevent Block Use ability
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock e) {
        Player player = e.getEntity();
        InteractionHand hand = e.getHand();
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hitResult = e.getHitVec();

        DataContext context = KryptoniteDataContext.forItem(player, player.level(), stack);
        BlockUsePhase phase = (e.getUseBlock() == TriState.FALSE) ? BlockUsePhase.ITEM : BlockUsePhase.BLOCK;

        List<PreventBlockUseAbility> abilities = Prioritized.collect(player, PreventBlockUseAbility.class, a -> a.doesPrevent(context, phase, hitResult, hand));
        if (abilities.isEmpty()) return;

        abilities.getFirst().runActions(context, hitResult, hand);

        e.setUseBlock(TriState.FALSE);
        e.setUseItem(TriState.FALSE);
        e.setCancellationResult(InteractionResult.FAIL);
        e.setCanceled(true);
    }

    @SubscribeEvent // Action On Block Use ability
    public static void onBlockRightClick(PlayerInteractEvent.RightClickBlock e) {
        Player player = e.getEntity();
        InteractionHand hand = e.getHand();
        ItemStack heldStack = player.getItemInHand(hand);
        BlockHitResult hitResult = e.getHitVec();

        DataContext context = KryptoniteDataContext.forItem(player, player.level(), heldStack);
        BlockUsePhase usePhase = (e.getUseBlock() != TriState.FALSE) ? BlockUsePhase.BLOCK : BlockUsePhase.ITEM;

        // before phase
        List<ActionOnBlockUseAbility> beforeAbilities = Prioritized.collect(player, ActionOnBlockUseAbility.class, a -> a.shouldRun(context, usePhase, PriorityPhase.BEFORE, hand, hitResult));
        InteractionResult beforeResult = ActionOnBlockUseAbility.interactionResultHelper(beforeAbilities, context, hitResult, hand, player);

        if (beforeResult != InteractionResult.PASS) {
            e.setCancellationResult(beforeResult);
            e.setCanceled(true);
            return;
        }

        // after phase
        if (e.getUseBlock() == TriState.DEFAULT && e.getUseItem() == TriState.DEFAULT) {
            List<ActionOnBlockUseAbility> afterAbilities = Prioritized.collect(player, ActionOnBlockUseAbility.class, a -> a.shouldRun(context, usePhase, PriorityPhase.AFTER, hand, hitResult));
            InteractionResult afterResult = ActionOnBlockUseAbility.interactionResultHelper(afterAbilities, context, hitResult, hand, player);

            if (afterResult != InteractionResult.PASS) {
                e.setCancellationResult(afterResult);
                e.setCanceled(true);
            }
        }
    }

    @SubscribeEvent // Action On Block Break ability
    public static void onBreak(BreakBlockEvent e) {
        Player player = e.getPlayer();
        if (!(e.getLevel() instanceof Level level)) return;

        BlockPos pos = e.getPos();
        BlockState state = e.getState();

        boolean harvested = state.canHarvestBlock(level, pos, player);
        Direction direction = Direction.UP; // fallback

        if (player instanceof ServerPlayer serverPlayer && serverPlayer.gameMode instanceof BlockBreakDirectionHolder holder) {
            Direction captured = holder.kryptonite$getDirection();
            if (captured != null) direction = captured;
        }

        for (AbilityInstance<ActionOnBlockBreakAbility> instance : AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.ACTION_ON_BLOCK_BREAK.get())) {
            DataContext blockContext = KryptoniteDataContext
                    .withSavedBlockPosition(DataContext.forAbility(player, instance), level, pos, state, level.getBlockEntity(pos))
                    .copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.of(direction));

            if (!instance.getAbility().doesApply(blockContext, harvested)) continue;

            instance.getAbility().runActions(blockContext);
        }

        // Block Broken trigger
        if (player instanceof ServerPlayer serverPlayer) {
            DataContext blockContext = KryptoniteDataContext
                    .withSavedBlockPosition(DataContext.forEntity(player), level, pos, state, level.getBlockEntity(pos))
                    .copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.of(direction));

            KryptoniteCriteriaTriggers.BLOCK_BROKEN.get().trigger(serverPlayer, blockContext, harvested);
        }
    }

    @SubscribeEvent
    public static void onBlockFarmlandTrample(BlockEvent.FarmlandTrampleEvent e) {
        if (!(e.getEntity() instanceof LivingEntity living)) return;
        if (!(e.getLevel() instanceof Level level)) return;

        DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(DataContext.forEntity(living), level, e.getPos());

        // Prevent Farmland Trample ability
        for (AbilityInstance<PreventFarmlandTrampleAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.PREVENT_FARMLAND_TRAMPLE.get())) {
            if (instance.getAbility().doesPrevent(blockContext)) {
                instance.getAbility().runActions(blockContext);
                e.setCanceled(true);
                return; // stops actions running for 'Action On Farmland Trample'
            }
        }

        // Action On Farmland Trample ability
        for (AbilityInstance<ActionOnFarmlandTrampleAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.ACTION_ON_FARMLAND_TRAMPLE.get())) {
            if (instance.getAbility().doesApply(blockContext)) {
                instance.getAbility().runActions(blockContext);
            }
        }

        // Farmland Trampled trigger
        if (living instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.FARMLAND_TRAMPLED.get().trigger(player, blockContext);
        }
    }

    @SubscribeEvent // Action On Bone Meal ability
    public static void onBlockBoneMeal(BonemealEvent e) {
        if (!(e.getPlayer() instanceof LivingEntity living) || !e.isValidBonemealTarget()) return;

        Level level = e.getLevel();
        if (level.isClientSide()) return;

        for (AbilityInstance<ActionOnBoneMealAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.ACTION_ON_BONE_MEAL.get())) {
            DataContext blockContext = KryptoniteDataContext
                    .withSavedBlockPosition(DataContext.forAbility(living, instance), level, e.getPos())
                    .copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.empty());

            if (instance.getAbility().doesApply(blockContext)) {
                instance.getAbility().runActions(living, blockContext);
            }
        }

        // Bone Mealed trigger
        if (living instanceof ServerPlayer player) {
            DataContext blockContext = KryptoniteDataContext
                    .withSavedBlockPosition(DataContext.forEntity(living), level, e.getPos())
                    .copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.empty());

            KryptoniteCriteriaTriggers.BONE_MEALED.get().trigger(player, blockContext);
        }
    }


    // ------------------------------------------------------------------------------------------------------------------------


    @SubscribeEvent // Projectile Impact ability
    public static void onProjectileImpact(ProjectileImpactEvent e) {
        if (!(e.getRayTraceResult() instanceof EntityHitResult result)) return;
        if (!(result.getEntity() instanceof LivingEntity holder)) return;

        Projectile projectile = e.getProjectile();

        var instances = AbilityUtil.getEnabledInstances(holder, KryptoniteAbilitySerializers.PROJECTILE_IMPACT.get()).stream().filter(instance -> instance.getAbility().doesApply(holder, projectile, instance)).toList();
        if (instances.isEmpty()) return;

        for (AbilityInstance<ProjectileImpactAbility> instance : instances) {
            instance.getAbility().runActions(holder, projectile, instance);

            switch (instance.getAbility().impactResult) {
                case IGNORE -> e.setCanceled(true);
                case DISCARD -> {
                    e.setCanceled(true);
                    projectile.discard();
                }
                case DEFAULT -> {}
            }
        }
    }

    @SubscribeEvent // Projectile Accuracy ability
    public static void onEntityJoinLevel(EntityJoinLevelEvent e) {
        if (!(e.getEntity() instanceof Projectile projectile)) return;
        if (!(projectile.getOwner() instanceof ServerPlayer player)) return;

        var instances = AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.PROJECTILE_ACCURACY.get()).stream().filter(instance -> instance.getAbility().doesApply(player, projectile, instance)).toList();
        if (instances.isEmpty()) return;

        Vec3 delta = projectile.getDeltaMovement();
        if (delta.lengthSqr() <= 0) return;

        double speed = delta.length();
        Vec3 look = player.getLookAngle().normalize().scale(speed);
        projectile.setDeltaMovement(look);
    }

    @SubscribeEvent // Prevent Mob Aggro ability
    public static void onLivingChangeTarget(LivingChangeTargetEvent e) {
        LivingEntity target = e.getNewAboutToBeSetTarget();
        if (target == null || !(e.getEntity() instanceof Mob source)) return;

        if (PreventMobAggroAbility.shouldIgnore(source, target)) {
            e.setCanceled(true);
        }

        if (source.getTarget() != null && PreventMobAggroAbility.shouldAggroReset(source, target)) {
            source.setTarget(null);
            source.setLastHurtByMob(null);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW) // Prevent Mob Aggro ability
    public static void onCanPlayerSleep(CanPlayerSleepEvent e) {
        if (e.getProblem() != Player.BedSleepingProblem.NOT_SAFE) return;

        ServerPlayer player = e.getEntity();
        Vec3 center = Vec3.atBottomCenterOf(e.getPos());
        double horzRange = 8.0;
        double vertRange = 5.0;

        AABB area = new AABB(center.x - horzRange, center.y - vertRange, center.z - horzRange, center.x + horzRange, center.y + vertRange, center.z + horzRange);
        List<Monster> preventing = player.level().getEntitiesOfClass(Monster.class, area, monster -> monster.isPreventingPlayerRest(player.level(), player) && !PreventMobAggroAbility.shouldAllowRest(monster, player));

        if (preventing.isEmpty()) {
            e.setProblem(null);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH) // Prevent Teleport ability (dimension travel)
    public static void onEntityTravelToDimension(EntityTravelToDimensionEvent e) {
        if (!(e.getEntity() instanceof LivingEntity living)) return;

        if (PreventTeleportAbility.shouldPreventDimensionTravel(living, e.getDimension())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH) // Prevent Teleport ability
    public static void onTeleport(EntityTeleportEvent e) {
        if (!(e.getEntity() instanceof LivingEntity living)) return;
        PreventTeleportAbility.Source source;

        switch (e) {
            case EntityTeleportEvent.TeleportCommand _ -> source = PreventTeleportAbility.Source.COMMAND_TELEPORT;
            case EntityTeleportEvent.SpreadPlayersCommand _ -> source = PreventTeleportAbility.Source.COMMAND_SPREAD_PLAYERS;
            case EntityTeleportEvent.EnderPearl _ -> source = PreventTeleportAbility.Source.ENDER_PEARL;
            case EntityTeleportEvent.EnderEntity _ -> source = PreventTeleportAbility.Source.ENDER_ENTITY;
            case EntityTeleportEvent.ItemConsumption _ -> source = PreventTeleportAbility.Source.ITEM_CONSUMPTION;
            default -> {
                return;
            }
        }

        for (AbilityInstance<PreventTeleportAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.PREVENT_TELEPORT.get())) {
            if (instance.getAbility().source != source) continue;
            if (!instance.getAbility().doesApply(living, instance, e.getTargetLevel(), e.getTarget())) continue;

            instance.getAbility().runActions(KryptoniteDataContext.forDimension(living.level().dimensionType(), living.level(), living));
            e.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) // Prevent Game Event ability
    public static void onVanillaGameEvent(VanillaGameEvent e) {
        if (!(e.getCause() instanceof LivingEntity living)) return;

        for (AbilityInstance<PreventGameEventAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.PREVENT_GAME_EVENT.get())) {
            if (instance.getAbility().doesPrevent(living, e.getVanillaEvent())) {
                instance.getAbility().runActions(living);
                e.setCanceled(true);
                return; // stops actions running for 'Action On Game Event'
            }
        }

        // Action On Game Event ability
        for (AbilityInstance<ActionOnGameEventAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.ACTION_ON_GAME_EVENT.get())) {
            if (instance.getAbility().doesApply(living, e.getVanillaEvent())) {
                instance.getAbility().runActions(living);
            }
        }

        // Game Event Emitted trigger
        if (living instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.GAME_EVENT_EMITTED.get().trigger(player, DataContext.forEntity(living), e.getVanillaEvent());
        }
    }

    @SubscribeEvent // Game Event Listener ability
    public static void onVanillaGameEventListener(VanillaGameEvent e) {
        if (e.isCanceled() || !(e.getLevel() instanceof ServerLevel serverLevel)) return;

        int notificationRadius = e.getVanillaEvent().value().notificationRadius();
        AABB aabb = new AABB(e.getEventPosition().x - notificationRadius, e.getEventPosition().y - notificationRadius, e.getEventPosition().z - notificationRadius, e.getEventPosition().x + notificationRadius, e.getEventPosition().y + notificationRadius, e.getEventPosition().z + notificationRadius);

        for (LivingEntity listener : serverLevel.getEntitiesOfClass(LivingEntity.class, aabb)) {
            for (AbilityInstance<GameEventListenerAbility> instance : AbilityUtil.getEnabledInstances(listener, KryptoniteAbilitySerializers.GAME_EVENT_LISTENER.get())) {
                if (instance.getAbility().doesApply(listener, instance, e)) {
                    instance.getAbility().apply(listener, e, instance);
                }
            }
        }
    }

    @SubscribeEvent // Prevent Sleeping ability
    public static void onCanSleep(CanPlayerSleepEvent e) {
        ServerPlayer player = e.getEntity();
        BlockPos bedPos = e.getPos();

        if (PreventSleepingAbility.isSleepPrevented(player, bedPos)) {
            String message = PreventSleepingAbility.getSleepMessage(player, bedPos);
            player.sendOverlayMessage(Component.literal(message));
            e.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        }
    }

    @SubscribeEvent // Prevent Sleeping ability (spawnpoint)
    public static void onSetSpawn(PlayerSetSpawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        BlockPos bedPos = e.getNewSpawn() != null ? e.getNewSpawn() : player.blockPosition();

        if (PreventSleepingAbility.isSpawnPrevented(player, bedPos)) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent // Action On Jump ability & Player Jumped trigger
    public static void onLivingJump(LivingEvent.LivingJumpEvent e) {
        LivingEntity living = e.getEntity();

        if (living instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.PLAYER_JUMPED.get().trigger(player);
        }

        for (AbilityInstance<ActionOnJumpAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.ACTION_ON_JUMP.get())) {
            instance.getAbility().runActions(living);
        }
    }

    @SubscribeEvent // Action On Login ability
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) {
            ActionOnLoginAbility.flag(player);
        }
    }

    @SubscribeEvent // Action On Logout ability
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) {
            ActionOnLogoutAbility.runActions(player);
        }
    }

    @SubscribeEvent // Action On Respawn ability & Player Respawned trigger
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.PLAYER_RESPAWNED.get().trigger(player);
            ActionOnRespawnAbility.flag(player);
        }
    }

    @SubscribeEvent // Action On Mount ability
    public static void onEntityMount(EntityMountEvent e) {
        if (!(e.getEntityMounting() instanceof LivingEntity rider)) return;

        Entity vehicle = e.getEntityBeingMounted();

        for (AbilityInstance<ActionOnMountAbility> instance : AbilityUtil.getEnabledInstances(rider, KryptoniteAbilitySerializers.ACTION_ON_MOUNT.get())) {
            DataContext context = DataContext.forAbility(rider, instance);

            if (instance.getAbility().switchToDismount.get(context) != e.isDismounting()) continue;
            if (!instance.getAbility().doesApply(rider, vehicle, instance)) continue;

            instance.getAbility().runActions(rider, vehicle, instance);
        }
    }

    @SubscribeEvent // Action On Tame ability
    public static void onAnimalTame(AnimalTameEvent e) {
        Player tamer = e.getTamer();
        Animal animal = e.getAnimal();

        for (AbilityInstance<ActionOnTameAbility> instance : AbilityUtil.getEnabledInstances(tamer, KryptoniteAbilitySerializers.ACTION_ON_TAME.get())) {
            if (instance.getAbility().doesApply(tamer, animal, instance)) {
                instance.getAbility().runActions(tamer, animal, instance);
            }
        }

        // Animal Tamed trigger
        if (tamer instanceof ServerPlayer serverPlayer) {
            KryptoniteCriteriaTriggers.ANIMAL_TAMED.get().trigger(serverPlayer, animal);
        }
    }

    @SubscribeEvent // Action On Wake Up ability
    public static void onPlayerWakeUp(PlayerWakeUpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        if (!(e.wakeImmediately() || e.updateLevel())) return;

        Optional<BlockPos> sleepingPos = player.getSleepingPos();
        if (sleepingPos.isEmpty()) return;

        for (AbilityInstance<ActionOnWakeUpAbility> instance : AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.ACTION_ON_WAKE_UP.get())) {
            DataContext blockContext = KryptoniteDataContext
                    .withSavedBlockPosition(DataContext.forAbility(player, instance), player.level(), sleepingPos.get())
                    .copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.of(Direction.DOWN));

            if (!instance.getAbility().doesApply(blockContext)) continue;

            instance.getAbility().runActions(blockContext);
        }

        // Player Woke Up trigger
        DataContext blockContext = KryptoniteDataContext
                .withSavedBlockPosition(DataContext.forEntity(player), player.level(), sleepingPos.get())
                .copy().with(KryptoniteDataContextKeys.DIRECTION, Optional.of(Direction.DOWN));

        KryptoniteCriteriaTriggers.PLAYER_WOKE_UP.get().trigger(player, blockContext);
    }

    @SubscribeEvent(priority = EventPriority.HIGH) // Allow Enderman Stare ability
    public static void onEnderManAnger(EnderManAngerEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer player)) return;

        for (AbilityInstance<AllowEndermanStareAbility> instance : AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.ALLOW_ENDERMAN_STARE.get())) {
            if (instance.getAbility().appliesTo(player, e.getEntity(), instance)) {
                e.setCanceled(true);
                return;
            }
        }
    }

}