package net.alkanphel.kryptonite.mixin.common;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.alkanphel.kryptonite.power.ability.ActionOnItemPickupAbility;
import net.alkanphel.kryptonite.power.ability.PreventItemPickupAbility;
import net.alkanphel.kryptonite.util.apoli.InventoryUtil;
import net.alkanphel.kryptonite.util.apoli.MiscUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.threetag.palladium.logic.context.DataContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {

    protected MobMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    // Prevent Item Pickup ability
    @WrapWithCondition(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"))
    private boolean kryptonite$preventItemPickup(Mob mobEntity, ServerLevel level, ItemEntity itemEntity) {
        return !PreventItemPickupAbility.doesPrevent(itemEntity, this);
    }

    // Action On Item Pickup ability
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"))
    private void kryptonite$actionOnItemPickup(Mob mobEntity, ServerLevel level, ItemEntity itemEntity, Operation<Void> original) {
        SlotAccess slotAccess = InventoryUtil.createSlotAccess(itemEntity.getItem());

        EntityReference<Entity> throwerReference = ((ItemEntityAccessor) itemEntity).kryptonite$getThrowerUuid();

        Entity throwerEntity = null;
        if (throwerReference != null) throwerEntity = MiscUtil.getEntityByUuid(throwerReference.getUUID(), this.level().getServer());

        List<ActionOnItemPickupAbility> abilities = ActionOnItemPickupAbility.runItemActions(throwerEntity, slotAccess, this);
        itemEntity.setItem(slotAccess.get());

        original.call(mobEntity, level, itemEntity);

        DataContext targetContext = DataContext.forAffected(this, throwerEntity, null);
        ActionOnItemPickupAbility.runActions(abilities, targetContext);
    }

}