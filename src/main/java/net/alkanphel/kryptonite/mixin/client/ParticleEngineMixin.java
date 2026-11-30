package net.alkanphel.kryptonite.mixin.client;

import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.ability.UmbrellaAbility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.power.ability.AbilityUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {

    @Inject(method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void kryptonite$umbrellaParticleRadius(ParticleOptions options, double x, double y, double z, double xa, double ya, double za, CallbackInfoReturnable<Particle> cir) {
        if (options.getType() != ParticleTypes.RAIN && options.getType() != ParticleTypes.SPLASH && options.getType() != ParticleTypes.SNOWFLAKE) return;

        var level = Minecraft.getInstance().level;
        if (level == null) return;

        Vec3 particlePos = new Vec3(x, y, z);

        for (Player player : level.players()) {
            if (!AbilityUtil.isTypeEnabled(player, KryptoniteAbilitySerializers.UMBRELLA.get())) continue;

            UmbrellaAbility.Data data = UmbrellaAbility.getData(player);
            if (data == null) continue;

            if (UmbrellaAbility.inParticle(data, particlePos, player.position())) {
                cir.cancel();
                return;
            }
        }
    }

}