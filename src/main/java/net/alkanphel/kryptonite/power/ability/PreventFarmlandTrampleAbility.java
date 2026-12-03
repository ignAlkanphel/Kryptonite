package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteDocumented;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.List;

public class PreventFarmlandTrampleAbility extends Ability {

    public static final MapCodec<PreventFarmlandTrampleAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Action.LIST_CODEC.optionalFieldOf("actions", List.of()).forGetter(ab -> ab.action),
            BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(ab -> ab.blockCondition),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, PreventFarmlandTrampleAbility::new));

    public final List<Action> action;
    public final List<BlockCondition> blockCondition;

    public PreventFarmlandTrampleAbility(List<Action> action, List<BlockCondition> blockCondition, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(properties, conditions, energyBarUsages);
        this.action = action;
        this.blockCondition = blockCondition;
    }

    public boolean doesPrevent(Level level, BlockPos pos) {
        return blockCondition.isEmpty() || BlockCondition.checkConditions(blockCondition, level, pos);
    }

    public void runActions(LivingEntity entity) {
        if (!action.isEmpty()) Action.runList(action, DataContext.forEntity(entity));
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.PREVENT_FARMLAND_TRAMPLE.get();
    }

    public static class Serializer extends AbilitySerializer<PreventFarmlandTrampleAbility> {

        @Override
        public MapCodec<PreventFarmlandTrampleAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, PreventFarmlandTrampleAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Prevents the trampling of farmland blocks.")
                    .addOptional("actions", TYPE_ACTION_LIST, "Action(s) performed when preventing the trampling of farmland blocks.")
                    .addOptional("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) the farmland blocks must meet to prevent trampling.")
                    .addExampleObject(new PreventFarmlandTrampleAbility(List.of(), List.of(), AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}