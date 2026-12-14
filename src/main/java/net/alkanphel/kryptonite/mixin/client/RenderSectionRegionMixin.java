package net.alkanphel.kryptonite.mixin.client;

import net.alkanphel.kryptonite.power.ability.ModifyBlockRenderAbility;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.threetag.palladium.logic.context.DataContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderSectionRegion.class)
public class RenderSectionRegionMixin {

    @Inject(method = "getBlockState", at = @At("RETURN"), cancellable = true)
    private void kryptonite$modifyBlockRender(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        RenderSectionRegion region = (RenderSectionRegion) (Object) this;
        DataContext blockContext = KryptoniteDataContext.withSavedBlockPosition(DataContext.forEntity(mc.player), mc.level, pos, cir.getReturnValue(), region.getBlockEntity(pos));

        for (ModifyBlockRenderAbility ability : ModifyBlockRenderAbility.Cache.get()) {
            if (ability.doesApply(blockContext)) {
                cir.setReturnValue(ability.getBlockState());
                return;
            }
        }
    }

}