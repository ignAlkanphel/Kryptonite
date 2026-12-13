package net.alkanphel.kryptonite.power.logic.action.item.internal;

import com.mojang.serialization.Codec;
import net.alkanphel.kryptonite.power.logic.ItemLogicEnvironment;
import net.alkanphel.kryptonite.power.logic.context.ItemActionContext;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.alkanphel.kryptonite.registry.KryptoniteRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.level.Level;
import net.threetag.palladium.logic.context.DataContext;

import java.util.List;

public abstract class ItemAction {

    public static final Codec<ItemAction> CODEC = KryptoniteRegistries.ITEM_ACTION_SERIALIZER.byNameCodec().dispatch(ItemAction::getSerializer, ItemActionSerializer::codec);
    public static final Codec<List<ItemAction>> LIST_CODEC = ExtraCodecs.compactListCodec(CODEC);

    public final boolean run(DataContext context) {
//        if (!(context.getLevel() instanceof ServerLevel)) return false;
        SlotAccess slotAccess = context.get(KryptoniteDataContextKeys.SLOT_ACCESS);
        if (slotAccess == null || slotAccess.get().isEmpty()) return false;

        return this.getEnvironment().matches(context) && this.execute(context);
    }

    public ItemLogicEnvironment getEnvironment() {
        return this.getSerializer().getEnvironment();
    }

    public static ItemLogicEnvironment getEnvironment(List<ItemAction> actions) {
        ItemLogicEnvironment environment = null;

        for (ItemAction action : actions) {
            var actionEnvironment = action.getEnvironment();

            if (environment == null) {
                environment = actionEnvironment;
            } else if (environment != actionEnvironment) {
                return ItemLogicEnvironment.BOTH;
            }
        }

        return environment != null ? environment : ItemLogicEnvironment.SERVER;
    }

    protected abstract boolean execute(DataContext context);

    public abstract ItemActionSerializer<?> getSerializer();

    public static boolean runList(List<ItemAction> actions, DataContext context) {
        boolean result = false;
        for (ItemAction action : actions) {
            result |= action.run(context);
        }
        return result;
    }

    @Deprecated(forRemoval = true)
    public static boolean runList(List<ItemAction> actions, Level level, SlotAccess slotAccess) {
        if (!(level instanceof ServerLevel serverLevel)) return false;

        ItemActionContext legacyContext = new ItemActionContext(serverLevel, slotAccess);
        if (legacyContext.slotAccess() == null || legacyContext.slotAccess().get().isEmpty()) {
            return false;
        }

        DataContext context = KryptoniteDataContext.forItemAction(legacyContext);
        return runList(actions, context);
    }

}