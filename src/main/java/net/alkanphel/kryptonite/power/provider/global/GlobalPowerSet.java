package net.alkanphel.kryptonite.power.provider.global;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.condition.TrueCondition;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.power.Power;
import net.threetag.palladium.power.PowerReferences;

import java.util.List;
import java.util.Optional;

public record GlobalPowerSet(Optional<HolderSet<EntityType<?>>> entityTypes, Condition conditions, List<ResourceKey<Power>> powers, int priority, boolean replace, int powerPriority) implements Comparable<GlobalPowerSet> {

    public static final Codec<GlobalPowerSet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).optionalFieldOf("entity_types").forGetter(GlobalPowerSet::entityTypes),
            Condition.CODEC.optionalFieldOf("conditions", TrueCondition.INSTANCE).forGetter(GlobalPowerSet::conditions),
            PowerReferences.KEY_CODEC.listOf().fieldOf("powers").forGetter(GlobalPowerSet::powers),
            Codec.INT.optionalFieldOf("priority", 0).forGetter(GlobalPowerSet::priority),
            Codec.BOOL.optionalFieldOf("replace", false).forGetter(GlobalPowerSet::replace),
            Codec.INT.optionalFieldOf("power_priority", 0).forGetter(GlobalPowerSet::powerPriority)
    ).apply(instance, GlobalPowerSet::new));

    public boolean doesApply(EntityType<?> type) {
        return entityTypes.map(set -> set.contains(type.builtInRegistryHolder())).orElse(true);
    }

    public boolean doesApply(LivingEntity entity) {
        return doesApply(entity.getType()) && conditions.test(DataContext.forEntity(entity));
    }

    public boolean hasConditions() {
        return !(conditions instanceof TrueCondition);
    }

    @Override
    public int compareTo(GlobalPowerSet that) {
        return Integer.compare(this.priority, that.priority);
    }

}