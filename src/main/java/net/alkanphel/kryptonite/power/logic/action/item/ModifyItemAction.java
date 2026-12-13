package net.alkanphel.kryptonite.power.logic.action.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemAction;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.item.internal.ItemActionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.alkanphel.kryptonite.util.apoli.access.EntityLinkedItemStack;
import net.alkanphel.kryptonite.util.apoli.loot.KryptoniteLootContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;

import java.util.Optional;

public class ModifyItemAction extends ItemAction {

    public static final MapCodec<ModifyItemAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceKey.codec(Registries.ITEM_MODIFIER).fieldOf("modifier").forGetter(a -> a.modifier)
    ).apply(instance, ModifyItemAction::new));

    private final ResourceKey<LootItemFunction> modifier;

    public ModifyItemAction(ResourceKey<LootItemFunction> modifier) {
        this.modifier = modifier;
    }

    @Override
    protected boolean execute(DataContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return false;

        SlotAccess slotAccess = context.get(KryptoniteDataContextKeys.SLOT_ACCESS);
        if (slotAccess == null) return false;

        ItemStack oldStack = slotAccess.get();
        if (oldStack.isEmpty()) return false;

        LootItemFunction itemModifier = level.getServer().reloadableRegistries().lookup()
                .lookupOrThrow(Registries.ITEM_MODIFIER)
                .getOrThrow(modifier)
                .value();

        LootParams lootParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(level.getRespawnData().pos()))
                .withParameter(LootContextParams.TOOL, oldStack)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, ((EntityLinkedItemStack) (Object) oldStack).kryptonite$getEntity())
                .create(KryptoniteLootContextKeys.ANY);

        ItemStack newStack = itemModifier.apply(oldStack, new LootContext.Builder(lootParams).create(Optional.empty()));
        slotAccess.set(newStack);
        return true;
    }

    @Override
    public ItemActionSerializer<?> getSerializer() {
        return ItemActionSerializers.MODIFY.get();
    }

    public static class Serializer extends ItemActionSerializer<ModifyItemAction> {

        @Override
        public MapCodec<ModifyItemAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<ItemAction, ModifyItemAction> builder, HolderLookup.Provider provider) {
            builder.setName("Modify")
                    .setDescription("Modifies the item stack using an item modifier. See also: https://minecraft.wiki/w/Item_modifier")
                    .add("modifier", TYPE_IDENTIFIER, "The id of the item modifier to apply to the item stack.")
                    .addExampleObject(new ModifyItemAction(ResourceKey.create(Registries.ITEM_MODIFIER, Identifier.fromNamespaceAndPath("example", "stuff"))));
        }
    }

}