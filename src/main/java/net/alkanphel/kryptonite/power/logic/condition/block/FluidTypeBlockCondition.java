package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.holdersets.OrHolderSet;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.List;

public record FluidTypeBlockCondition(PalladiumHolderSet<Fluid> fluid) implements BlockCondition {

    public static final MapCodec<FluidTypeBlockCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            PalladiumHolderSet.codec(Registries.FLUID).fieldOf("fluid_type").forGetter(FluidTypeBlockCondition::fluid)
    ).apply(instance, FluidTypeBlockCondition::new));

    @Override
    public boolean test(DataContext context) {
        Holder<Fluid> fluidHolder = context.get(KryptoniteDataContextKeys.BLOCK_STATE).getFluidState().typeHolder();
        return fluid.contains(fluidHolder);
    }

    @Override
    public BlockConditionSerializer<FluidTypeBlockCondition> getSerializer() {
        return BlockConditionSerializers.FLUID_TYPE.get();
    }

    public static class Serializer extends BlockConditionSerializer<FluidTypeBlockCondition> {

        @Override
        public MapCodec<FluidTypeBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, FluidTypeBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Fluid Type")
                    .setDescription("Checks if the fluid type is at the block position.")
                    .add("fluid_type", KryptoniteDocumented.TYPE_FLUID_TYPE_HOLDER_SET, "Fluid IDs or tags of the required fluid type.")
                    .addExampleObject(new FluidTypeBlockCondition(PalladiumHolderSet.direct(HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.FLUID, Identifier.withDefaultNamespace("water")))))))
                    .addExampleObject(new FluidTypeBlockCondition(PalladiumHolderSet.direct(new OrHolderSet<>(List.of(provider.lookupOrThrow(Registries.FLUID).getOrThrow(FluidTags.WATER), HolderSet.direct(provider.holderOrThrow(ResourceKey.create(Registries.FLUID, Identifier.withDefaultNamespace("lava")))))))));
        }
    }

}