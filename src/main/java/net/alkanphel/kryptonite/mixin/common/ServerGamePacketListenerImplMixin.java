package net.alkanphel.kryptonite.mixin.common;

import net.alkanphel.kryptonite.power.ability.SolidHitboxAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow public ServerPlayer player;

    // Solid Hitbox ability
    @Inject(method = "isEntityCollidingWithAnythingNew", at = @At("RETURN"), cancellable = true)
    private void kryptonite$ignoreSolidHitboxes(LevelReader level, Entity entity, AABB oldAABB, double newX, double newY, double newZ, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;

        AABB newBox = entity.getBoundingBox().move(newX - entity.getX(), newY - entity.getY(), newZ - entity.getZ());

        for (Entity target : player.level().getEntities(entity, newBox)) {
            if (SolidHitboxAbility.isSolidFor(target, entity)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }

}