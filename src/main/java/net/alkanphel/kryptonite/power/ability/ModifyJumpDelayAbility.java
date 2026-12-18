package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.mixin.common.LivingEntityAccessor;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteSettingType;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.IntValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.List;

public class ModifyJumpDelayAbility extends Ability {

    public static final MapCodec<ModifyJumpDelayAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IntValueHolder.codec(ExtraCodecs.NON_NEGATIVE_INT, 0, Integer.MAX_VALUE).optionalFieldOf("delay", new IntValueHolder(10)).forGetter(a -> a.delay),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, ModifyJumpDelayAbility::new));

    public final IntValueHolder delay;

    public ModifyJumpDelayAbility(IntValueHolder delay, AbilityProperties properties, AbilityStateManager state, List<EnergyBarUsage> energyBarUsages) {
        super(properties, state, energyBarUsages);
        this.delay = delay;
    }

    @Override
    public boolean tick(LivingEntity entity, AbilityInstance<?> abilityInstance, boolean enabled) {
        if (enabled) {
            int delay = this.delay.get(DataContext.forAbility(entity, abilityInstance));
            LivingEntityAccessor accessor = (LivingEntityAccessor) entity;

            if (accessor.kryptonite$getNoJumpDelay() > delay) {
                accessor.kryptonite$setNoJumpDelay(delay);
            }
        }

        return super.tick(entity, abilityInstance, enabled);
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.MODIFY_JUMP_DELAY.get();
    }

    public static class Serializer extends AbilitySerializer<ModifyJumpDelayAbility> {

        @Override
        public MapCodec<ModifyJumpDelayAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, ModifyJumpDelayAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Modifies the delay in ticks between jumps while holding the jump key.")
                    .addOptional("delay", KryptoniteSettingType.intValueRange(0, Integer.MAX_VALUE), "Ticks between jumps.", 10)
                    .addExampleObject(new ModifyJumpDelayAbility(IntValueHolder.ZERO, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}