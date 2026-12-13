package net.alkanphel.kryptonite.power.logic.action.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockAction;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializer;
import net.alkanphel.kryptonite.power.logic.action.block.internal.BlockActionSerializers;
import net.alkanphel.kryptonite.util.apoli.MiscUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.RunCommandAction;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.util.ParsedCommands;

import java.util.List;
import java.util.Optional;

public class SummonBlockAction extends BlockAction {

    public static final MapCodec<SummonBlockAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entity_types").forGetter(a -> a.entityType),
            Action.LIST_CODEC.optionalFieldOf("entity_actions", List.of()).forGetter(a -> a.entityActions),
            CompoundTag.CODEC.optionalFieldOf("entity_nbt", new CompoundTag()).forGetter(a -> a.tag)
    ).apply(instance, SummonBlockAction::new));

    private final HolderSet<EntityType<?>> entityType;
    private final List<Action> entityActions;
    private final CompoundTag tag;

    public SummonBlockAction(HolderSet<EntityType<?>> entityType, List<Action> entityActions, CompoundTag tag) {
        this.entityType = entityType;
        this.entityActions = entityActions;
        this.tag = tag;
    }

    @Override
    protected boolean execute(DataContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return false;

        BlockPos pos = context.getBlockPos();
        if (pos == null) return false;

        for (var holder : entityType) {
            MiscUtil.getEntityWithPassengers(level, holder.value(), tag, pos.getBottomCenter(), Optional.empty(), Optional.empty()).ifPresent(entity -> {
                level.addFreshEntityWithPassengers(entity);
                if (!entityActions.isEmpty()) Action.runList(entityActions, DataContext.forEntity(entity));
            });
        }

        return true;
    }

    @Override
    public BlockActionSerializer<?> getSerializer() {
        return BlockActionSerializers.SUMMON.get();
    }

    public static class Serializer extends BlockActionSerializer<SummonBlockAction> {

        @Override
        public MapCodec<SummonBlockAction> codec() {
            return CODEC;
        }

        public static CompoundTag addExampleNbt() {
            CompoundTag tag = new CompoundTag();
            tag.putString(Entity.TAG_CUSTOM_NAME, "Aw, Man");
            tag.putInt(LivingEntity.TAG_HEALTH, 20);
            return tag;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockAction, SummonBlockAction> builder, HolderLookup.Provider provider) {
            builder.setName("Summon")
                    .setDescription("Summons an entity at the block's position.")
                    .add("entity_types", TYPE_ENTITY_TYPE_HOLDER_SET, "The entity to spawn of the specified Entity IDs or tags.")
                    .addOptional("entity_actions", TYPE_ACTION_LIST, "Action(s) performed on the spawned entity.")
                    .addOptional("entity_nbt", TYPE_NBT, "The NBT data the spawned entity will have.")
                    .addExampleObject(new SummonBlockAction(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("creeper")))), List.of(new RunCommandAction(new ParsedCommands("effect give @s glowing 4 0 true"))), addExampleNbt()));
        }
    }

}