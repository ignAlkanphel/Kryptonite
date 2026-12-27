package net.alkanphel.kryptonite.mixin.common;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteCriteriaTriggers;
import net.alkanphel.kryptonite.power.ability.*;
import net.alkanphel.kryptonite.util.apoli.access.EntityLinkedType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.power.ability.AbilityUtil;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @ModifyReturnValue(method = "getType", at = @At("RETURN"))
    private EntityType<?> kryptonite$modifyTypeTag(EntityType<?> original) {
        if (original instanceof EntityLinkedType linkedType) {
            linkedType.kryptonite$setEntity((Entity) (Object) this);
        }

        return original;
    }

    // Action On Land ability & Player Landed trigger
    @Inject(method = "checkFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;D)V"))
    private void kryptonite$actionOnLand(double ya, boolean onGround, BlockState onState, BlockPos pos, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            KryptoniteCriteriaTriggers.PLAYER_LANDED.get().trigger(player);
        }

        if ((Object) this instanceof LivingEntity living) {
            AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.ACTION_ON_LAND.get()).forEach(instance -> instance.getAbility().runActions(living));
        }
    }

    // Modify Velocity ability
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, name = "delta")
    private Vec3 kryptonite$modifyMovementVelocity(Vec3 delta, MoverType moverType) {
        if (moverType != MoverType.SELF || !((Entity) (Object) this instanceof LivingEntity living)) {
            return delta;
        }

        return new Vec3(
                ModifyVelocityAbility.modifyVelocity(living, Direction.Axis.X, delta.x),
                ModifyVelocityAbility.modifyVelocity(living, Direction.Axis.Y, delta.y),
                ModifyVelocityAbility.modifyVelocity(living, Direction.Axis.Z, delta.z)
        );
    }

    // Prevent Damage ability (prevent fire)
    @ModifyReturnValue(method = "fireImmune", at = @At("RETURN"))
    private boolean kryptonite$preventDamagePreventFire(boolean original) {
        Entity self = (Entity) (Object) this;

        return original || self instanceof LivingEntity living && PreventDamageAbility.preventsFire(living);
    }

    // Prevent Slowdown (water) ability
    @Inject(method = "isInWater", at = @At("HEAD"), cancellable = true)
    private void kryptonite$preventSlowdownWaterIgnoreIsInWater(CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof LivingEntity living)) return;
        if (PreventSlowdownAbility.preventsMode(living, PreventSlowdownAbility.Mode.WATER)) {
            cir.setReturnValue(false);
        }
    }

    // Intangibility ability
    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;containing(DDD)Lnet/minecraft/core/BlockPos;"), method = "moveTowardsClosestSpace", cancellable = true)
    protected void kryptonite$pushOutOfBlocks(double x, double y, double z, CallbackInfo ci) {
        if ((Object) this instanceof LivingEntity living) {
            for (AbilityInstance<IntangibilityAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.INTANGIBILITY.get())) {
                if (instance.getAbility().doesApply(living, instance, BlockPos.containing(x, y, z))) {
                    ci.cancel();
                    return;
                }
            }
        }
    }

    // Prevent Particles (Sprinting) ability
    @ModifyReturnValue(method = "canSpawnSprintParticle", at = @At("TAIL"))
    private boolean kryptonite$preventParticlesSprinting(boolean original) {
        if (!((Object) this instanceof LivingEntity living)) return original;

        return original && !PreventParticlesAbility.prevents(living, PreventParticlesAbility.EventParticle.SPRINTING);
    }

    // Umbrella ability
    @Inject(method = "isInRain", at = @At("HEAD"), cancellable = true)
    private void kryptonite$umbrellaModifyIsInRain(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Player player) || !UmbrellaAbility.shouldModifyIsInRain(player)) return;

        cir.setReturnValue(false);
    }

    @Inject(method = "isInWaterOrRain", at = @At("HEAD"), cancellable = true)
    private void kryptonite$umbrellaModifyIsInWaterOrRain(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Player player) || !UmbrellaAbility.shouldModifyIsInWaterOrRain(player)) return;

        cir.setReturnValue(player.isInWater());
    }

    // Solid Hitbox ability
    @Inject(method = "canBeCollidedWith", at = @At("HEAD"), cancellable = true)
    private void kryptonite$canBeCollidedWith(@Nullable Entity source, CallbackInfoReturnable<Boolean> cir) {
        Entity target = (Entity) (Object) this;
        if (SolidHitboxAbility.isSolidFor(target, source)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canCollideWith", at = @At("HEAD"), cancellable = true)
    private void kryptonite$canCollideWith(Entity target, CallbackInfoReturnable<Boolean> cir) {
        Entity source = (Entity) (Object) this;
        if (SolidHitboxAbility.isSolidFor(target, source)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private void kryptonite$isPushable(CallbackInfoReturnable<Boolean> cir) {
        Entity target = (Entity) (Object) this;
        if (!SolidHitboxAbility.isPushable(target)) {
            cir.setReturnValue(false);
        }
    }

}