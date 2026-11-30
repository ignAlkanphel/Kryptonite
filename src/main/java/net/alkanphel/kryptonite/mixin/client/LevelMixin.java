package net.alkanphel.kryptonite.mixin.client;

import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.ability.UmbrellaAbility;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.threetag.palladium.power.ability.AbilityUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {

    @Inject(method = "getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I", at = @At("HEAD"), cancellable = true)
    private void kryptonite$umbrellaRoofRadius(Heightmap.Types type, int x, int z, CallbackInfoReturnable<Integer> cir) {
        if (type != Heightmap.Types.MOTION_BLOCKING) return;

        var level = Minecraft.getInstance().level;
        if (level == null) return;

        for (Player player : level.players()) {
            if (!AbilityUtil.isTypeEnabled(player, KryptoniteAbilitySerializers.UMBRELLA.get())) continue;

            UmbrellaAbility.Data data = UmbrellaAbility.getData(player);
            if (data == null) continue;

            if (UmbrellaAbility.inRoof(data, x, z, player.getBlockX(), player.getBlockZ())) {
                cir.setReturnValue(player.getBlockY() + data.roofHeight());
                return;
            }
        }
    }

}