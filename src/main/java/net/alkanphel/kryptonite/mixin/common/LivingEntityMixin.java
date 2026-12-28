package net.alkanphel.kryptonite.mixin.common;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.alkanphel.kryptonite.network.p2c.S2CSyncAttacker;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.ability.*;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.util.apoli.InventoryUtil;
import net.alkanphel.kryptonite.util.apoli.access.ArmorOverrideHolder;
import net.alkanphel.kryptonite.util.apoli.access.EntityLinkedItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.network.PacketDistributor;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.power.ability.AbilityUtil;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements ArmorOverrideHolder {

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow @Nullable private LivingEntity lastHurtMob;

    // EntityLinkedItemStack tick
    @Inject(method = "travelInAir", at = @At("TAIL"))
    private void kryptonite$updateItemStackHolder(CallbackInfo ci) {
        InventoryUtil.forEachStack(this, stack -> ((EntityLinkedItemStack) (Object) stack).kryptonite$setEntity(this));
    }

    // S2C Sync Attacker packet
    @Inject(method = "setLastHurtByMob", at = @At("TAIL"))
    private void kryptonite$syncAttacker(LivingEntity hurtBy, CallbackInfo ci) {
        if (this.level().isClientSide()) return;

        Optional<Integer> attackerId = Optional.ofNullable(this.lastHurtMob).map(Entity::getId);
        S2CSyncAttacker packet = new S2CSyncAttacker(this.getId(), attackerId);

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(this, packet);
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    // Modify Damage Taken ability (armor part)

    @Unique
    private Optional<Boolean> kryptonite$shouldApplyArmor = Optional.empty();
    @Unique
    private Optional<Boolean> kryptonite$shouldDamageArmor = Optional.empty();

    @Shadow
    protected abstract void hurtArmor(DamageSource source, float amount);

    @Override
    public void kryptonite$setArmorOverrides(Optional<Boolean> shouldApplyArmor, Optional<Boolean> shouldDamageArmor) {
        this.kryptonite$shouldApplyArmor = shouldApplyArmor;
        this.kryptonite$shouldDamageArmor = shouldDamageArmor;
    }

    @ModifyExpressionValue(method = "getDamageAfterArmorAbsorb", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean kryptonite$allowApplyingOrDamagingArmor(boolean original, DamageSource source, float amount) {
        if (kryptonite$shouldApplyArmor.isEmpty() && (original && kryptonite$shouldDamageArmor.orElse(false))) {
            this.hurtArmor(source, amount);
        }

        return kryptonite$shouldApplyArmor
                .map(result -> !result)
                .orElse(original);
    }

    @WrapWithCondition(method = "getDamageAfterArmorAbsorb", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtArmor(Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private boolean kryptonite$allowDamagingArmor(LivingEntity instance, DamageSource source, float amount) {
        return kryptonite$shouldDamageArmor.orElse(true);
    }

    @ModifyExpressionValue(method = "getDamageAfterArmorAbsorb", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterAbsorb(Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/damagesource/DamageSource;FF)F"))
    private float kryptonite$allowApplyingArmor(float modified, DamageSource source, float original) {
        return kryptonite$shouldApplyArmor.orElse(true)
                ? modified
                : original;
    }

    // -------------------------------------------------------------------------------------------------------------------------------

    // Modify Air Speed ability
    @ModifyReturnValue(method = "getFlyingSpeed", at = @At("RETURN"))
    private float kryptonite$modifyAirSpeed(float original) {
        LivingEntity living = (LivingEntity) (Object) this;
        return ModifyAirSpeedAbility.modifyAirSpeed(living, original);
    }

    // Modify Friction ability
    @Redirect(method = "travelInAir", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    private float kryptonite$modifyFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
        float original = state.getFriction(level, pos, entity);
        if (!(entity instanceof LivingEntity living)) return original;

        DataContext context = KryptoniteDataContext.withSavedBlockPosition(DataContext.forEntity(living), level, pos, state, level.getBlockEntity(pos));
        return ModifyFrictionAbility.modifyFriction(living, context, original);
    }

    // Modify Effects ability
    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), argsOnly = true, name = "newEffect")
    private MobEffectInstance kryptonite$modifyEffects(MobEffectInstance newEffect) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) return newEffect;

        return ModifyEffectsAbility.modifyEffect(newEffect, self);
    }

    // Prevent Damage ability (prevent freeze)
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void kryptonite$preventDamagePreventFreeze(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity living = (LivingEntity) (Object) this;

        if (PreventDamageAbility.preventsFreeze(living)) {
            cir.setReturnValue(false);
        }
    }

    // Prevent Slowdown (water) ability
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/fluids/FluidType;isAir()Z", ordinal = 1))
    private boolean kryptonite$preventSlowdownWaterAllowJumping(boolean isAir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (self.getMaxHeightFluidType() == NeoForgeMod.WATER_TYPE.value() && PreventSlowdownAbility.preventsMode(self, PreventSlowdownAbility.Mode.WATER)) {
            return true;
        }

        return isAir;
    }

    // Prevent Slowdown (water) ability
    @Inject(method = "shouldTravelInFluid", at = @At("HEAD"), cancellable = true)
    private void kryptonite$preventSlowdownWaterIgnoreFluidCheck(FluidState fluidState, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (PreventSlowdownAbility.preventsMode(self, PreventSlowdownAbility.Mode.WATER)) {
            if (fluidState.getFluidType() == NeoForgeMod.WATER_TYPE.value()) {
                cir.setReturnValue(false);
            }
        }
    }

    // Freeze ability
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void kryptonite$applyFreeze(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (self.level().isClientSide()) return;

        if (AbilityUtil.isTypeEnabled(self, KryptoniteAbilitySerializers.FREEZE.get())) {
            self.setIsInPowderSnow(true);
            if (self.canFreeze()) {
                self.setTicksFrozen(Math.min(self.getTicksRequiredToFreeze(), self.getTicksFrozen() + 1));
            }
        }
    }

    // Prevent Particles (Landing) ability
    @Redirect(method = "checkFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"))
    private <T extends ParticleOptions> int kryptonite$preventParticlesLanding(ServerLevel level, T particle, double x, double y, double z, int count, double xDist, double yDist, double zDist, double speed) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (PreventParticlesAbility.prevents(self, PreventParticlesAbility.EventParticle.LANDING)) {
            return 0;
        }

        return level.sendParticles(particle, x, y, z, count, xDist, yDist, zDist, speed);
    }

    // Prevent Particles (Death) ability
    @Inject(method = "makePoofParticles", at = @At("HEAD"), cancellable = true)
    private void kryptonite$preventParticlesDeath(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (PreventParticlesAbility.prevents(self, PreventParticlesAbility.EventParticle.DEATH)) {
            ci.cancel();
        }
    }

    // Prevent Particles (Drowning) ability
    @Inject(method = "makeDrownParticles", at = @At("HEAD"), cancellable = true)
    private void kryptonite$preventParticlesDrowning(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (PreventParticlesAbility.prevents(self, PreventParticlesAbility.EventParticle.DROWNING)) {
            ci.cancel();
        }
    }

    // Fluid Striding ability
    @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
    private void kryptonite$standOnFluid(FluidState fluid, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (FluidStridingAbility.canWalkOn(self, fluid)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getLiquidCollisionShape", at = @At("HEAD"), cancellable = true)
    private void kryptonite$getLiquidCollisionShape(CallbackInfoReturnable<VoxelShape> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        FluidState fluid = self.level().getFluidState(self.blockPosition());

        if (FluidStridingAbility.canWalkOn(self, fluid)) {
            cir.setReturnValue(FluidStridingAbility.getLiquidCollisionShape(self, fluid));
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void kryptonite$floatOnFluid(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!FluidStridingAbility.isFloating(self)) return;

        FluidState fluid = self.level().getFluidState(self.blockPosition());
        VoxelShape shape = FluidStridingAbility.getLiquidCollisionShape(self, fluid);
        CollisionContext context = CollisionContext.of(self);

        if (context.isAbove(shape, self.blockPosition(), true) && !FluidStridingAbility.isFluidAt(self, self.blockPosition().above())) {
            self.setOnGround(true);
        } else {
            float speed = FluidStridingAbility.getFloatSpeed(self);
            float strength = FluidStridingAbility.getFloatStrength(self);
            self.setDeltaMovement(self.getDeltaMovement().scale(speed).add(0.0, strength, 0.0));
        }
    }

}