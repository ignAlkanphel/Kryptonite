package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.BlockBlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.List;

public class PreventBlockSelectionAbility extends Ability {

    public static final MapCodec<PreventBlockSelectionAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(ab -> ab.blockCondition),
            BooleanValueHolder.CODEC.optionalFieldOf("visual_only", BooleanValueHolder.FALSE).forGetter(a -> a.visualOnly),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, PreventBlockSelectionAbility::new));

    public final List<BlockCondition> blockCondition;
    public final BooleanValueHolder visualOnly;

    public PreventBlockSelectionAbility(List<BlockCondition> blockCondition, BooleanValueHolder visualOnly, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(properties, conditions, energyBarUsages);
        this.blockCondition = blockCondition;
        this.visualOnly = visualOnly;
    }

    public boolean doesPrevent(DataContext context) {
        return blockCondition.isEmpty() || BlockCondition.checkConditions(blockCondition, context);
    }

    private static DataContext getContext(LivingEntity living, AbilityInstance<PreventBlockSelectionAbility> instance, BlockPos pos) {
        return KryptoniteDataContext.withSavedBlockPosition(DataContext.forAbility(living, instance), living.level(), pos);
    }

    public static boolean doesPrevent(LivingEntity living, BlockPos pos) {
        if (living == null) return false;
        return AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.PREVENT_BLOCK_SELECTION.get())
                .stream()
                .anyMatch(instance -> {
                    DataContext context = getContext(living, instance, pos);
                    return !instance.getAbility().visualOnly.get(context) && instance.getAbility().doesPrevent(context);
                });
    }

    public static boolean doesPreventOutline(Player player, BlockPos pos) {
        if (player == null) return false;

        return AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.PREVENT_BLOCK_SELECTION.get())
                .stream()
                .anyMatch(instance -> instance.getAbility().doesPrevent(getContext(player, instance, pos)));
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.PREVENT_BLOCK_SELECTION.get();
    }

    public static class Serializer extends AbilitySerializer<PreventBlockSelectionAbility> {

        @Override
        public MapCodec<PreventBlockSelectionAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, PreventBlockSelectionAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Prevents the selection of blocks. The player won't be able to mine or interact with said blocks; meaning actions will pass through to whatever is behind said blocks.")
                    .addOptional("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) the blocks must meet for selection to be prevented.")
                    .addOptional("visual_only", TYPE_BOOLEAN_VALUE, "If true, the ability will be purely visual.", false)
                    .addExampleObject(new PreventBlockSelectionAbility(List.of(), BooleanValueHolder.FALSE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()))
                    .addExampleObject(new PreventBlockSelectionAbility(List.of(new BlockBlockCondition(PalladiumHolderSet.direct(provider.lookupOrThrow(Registries.BLOCK).getOrThrow(BlockTags.LEAVES)))), BooleanValueHolder.FALSE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}