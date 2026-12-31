package net.alkanphel.kryptonite.mixin.common;

import net.alkanphel.kryptonite.power.logic.trigger.AutomationTriggerActions;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.threetag.palladium.logic.automation.AutomationManager;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.context.DataContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(AutomationManager.class)
public abstract class AutomationManagerMixin {

    private static final ThreadLocal<Runnable> KRYPTONITE_PENDING_ACTIONS = new ThreadLocal<>();

    @Inject(method = "run", at = @At("HEAD"))
    private void kryptonite$clearPendingActions(ServerPlayer player, SimpleCriterionTrigger<?> criterion, Predicate<?> matcher, CallbackInfo ci) {
        KRYPTONITE_PENDING_ACTIONS.remove();
    }

    @SuppressWarnings("unchecked")
    @Redirect(method = "run", at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z"))
    private boolean kryptonite$testTrigger(Predicate<?> matcher, Object triggerInstance) {
        boolean matches = ((Predicate<Object>) matcher).test(triggerInstance);

        if (matches && matcher instanceof AutomationTriggerActions actions) {
            KRYPTONITE_PENDING_ACTIONS.set(() -> actions.runAutomationActions(triggerInstance));
        } else {
            KRYPTONITE_PENDING_ACTIONS.remove();
        }

        return matches;
    }

    @Redirect(method = "run", at = @At(value = "INVOKE", target = "Lnet/threetag/palladium/logic/condition/Condition;test(Lnet/threetag/palladium/logic/context/DataContext;)Z"))
    private boolean kryptonite$testAutomationCondition(Condition condition, DataContext context) {
        boolean matches = condition.test(context);

        Runnable actions = KRYPTONITE_PENDING_ACTIONS.get();
        KRYPTONITE_PENDING_ACTIONS.remove();

        if (matches && actions != null) {
            actions.run();
        }

        return matches;
    }

    @Inject(method = "run", at = @At("RETURN"))
    private void kryptonite$clearPendingActionsAfterRun(ServerPlayer player, SimpleCriterionTrigger<?> criterion, Predicate<?> matcher, CallbackInfo ci) {
        KRYPTONITE_PENDING_ACTIONS.remove();
    }

}