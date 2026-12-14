package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.Codec;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.logic.value.holder.StringValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;
import net.threetag.palladium.util.PalladiumHolderSet;

import java.util.Comparator;
import java.util.List;

public class PreventSleepingAbility extends Ability {

    private static final String DEFAULT_MESSAGE = "Sleep is being prevented via ability!";

    public static final MapCodec<PreventSleepingAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockCondition.LIST_CODEC.optionalFieldOf("block_conditions", List.of()).forGetter(ab -> ab.blockCondition),
            BooleanValueHolder.CODEC.optionalFieldOf("set_spawn", BooleanValueHolder.FALSE).forGetter(ab -> ab.setSpawn),
            StringValueHolder.CODEC.optionalFieldOf("message", new StringValueHolder(DEFAULT_MESSAGE)).forGetter(ab -> ab.message),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("priority", 0).forGetter(ab -> ab.priority),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, PreventSleepingAbility::new));

    public final List<BlockCondition> blockCondition;
    public final BooleanValueHolder setSpawn;
    public final StringValueHolder message;
    public final int priority;

    public PreventSleepingAbility(List<BlockCondition> blockCondition, BooleanValueHolder setSpawn, StringValueHolder message, int priority, AbilityProperties properties, AbilityStateManager conditions, List<EnergyBarUsage> energyBarUsages) {
        super(properties, conditions, energyBarUsages);
        this.blockCondition = blockCondition;
        this.setSpawn = setSpawn;
        this.message = message;
        this.priority = priority;
    }

    public boolean doesPrevent(DataContext context) {
        return blockCondition.isEmpty() || BlockCondition.checkConditions(blockCondition, context);
    }

    private static DataContext getContext(ServerPlayer player, AbilityInstance<PreventSleepingAbility> instance, BlockPos bedPos) {
        return KryptoniteDataContext.withSavedBlockPosition(DataContext.forAbility(player, instance), player.level(), bedPos);
    }

    private static List<AbilityInstance<PreventSleepingAbility>> getSortedAbilities(ServerPlayer player, BlockPos bedPos) {
        return AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.PREVENT_SLEEPING.get())
                .stream()
                .sorted(Comparator.comparingInt((AbilityInstance<PreventSleepingAbility> instance) -> instance.getAbility().priority).reversed().thenComparing(Comparator.comparingInt((AbilityInstance<PreventSleepingAbility> instance) -> instance.getAbility().setSpawn.get(getContext(player, instance, bedPos)) ? 1 : 0).reversed()))
                .toList();
    }

    public static boolean isSleepPrevented(ServerPlayer player, BlockPos bedPos) {
        return getSortedAbilities(player, bedPos).stream().anyMatch(instance -> instance.getAbility().doesPrevent(getContext(player, instance, bedPos)));
    }

    public static boolean isSpawnPrevented(ServerPlayer player, BlockPos bedPos) {
        return getSortedAbilities(player, bedPos).stream()
                .filter(instance -> instance.getAbility().doesPrevent(getContext(player, instance, bedPos)))
                .findFirst()
                .map(instance -> !instance.getAbility().setSpawn.get(getContext(player, instance, bedPos)))
                .orElse(false);
    }

    public static String getSleepMessage(ServerPlayer player, BlockPos bedPos) {
        return getSortedAbilities(player, bedPos).stream()
                .filter(instance -> instance.getAbility().doesPrevent(getContext(player, instance, bedPos)))
                .findFirst()
                .map(instance -> instance.getAbility().message.get(getContext(player, instance, bedPos)))
                .orElse(DEFAULT_MESSAGE);
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.PREVENT_SLEEPING.get();
    }

    public static class Serializer extends AbilitySerializer<PreventSleepingAbility> {

        @Override
        public MapCodec<PreventSleepingAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, PreventSleepingAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Allows preventing the player from sleeping.")
                    .addOptional("block_conditions", KryptoniteDocumented.TYPE_BLOCK_CONDITION_LIST, "Block condition(s) the block must meet for sleep to be prevented.")
                    .addOptional("set_spawn", TYPE_BOOLEAN_VALUE, "If the spawn point of the player is set upon using a bed while being prevented.", false)
                    .addOptional("message", TYPE_STRING_VALUE, "The message shown upon sleep being prevented.", DEFAULT_MESSAGE)
                    .addOptional("priority", TYPE_INT, "The run priority of this ability. Higher priorities run first, and the first match decides the message & spawn. If tied, \"set_spawn\" true wins.", 0)
                    .addExampleObject(new PreventSleepingAbility(List.of(new BlockBlockCondition(new PalladiumHolderSet.Direct<>(provider.lookupOrThrow(Registries.BLOCK).getOrThrow(BlockTags.BEDS)))), BooleanValueHolder.FALSE, new StringValueHolder("You cannot sleep as an insomniac!"), 5, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}