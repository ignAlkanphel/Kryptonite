package net.alkanphel.kryptonite.power.logic.context;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.threetag.palladium.logic.context.DataContext;

@Deprecated(forRemoval = true)
public record ItemConditionContext(Level level, ItemStack stack) {

    public DataContext toDataContext() {
        return KryptoniteDataContext.forItem(level, stack);
    }

}