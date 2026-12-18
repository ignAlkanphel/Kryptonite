package net.alkanphel.kryptonite.mixin.common;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("noJumpDelay")
    int kryptonite$getNoJumpDelay();

    @Accessor("noJumpDelay")
    void kryptonite$setNoJumpDelay(int value);
}