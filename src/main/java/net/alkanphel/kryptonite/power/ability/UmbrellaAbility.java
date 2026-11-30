package net.alkanphel.kryptonite.power.ability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.power.KryptoniteAbilitySerializers;
import net.alkanphel.kryptonite.power.KryptoniteAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.BooleanValueHolder;
import net.threetag.palladium.power.ability.*;
import net.threetag.palladium.power.energybar.EnergyBarUsage;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = Kryptonite.MOD_ID)
public class UmbrellaAbility extends Ability {

    public static final MapCodec<UmbrellaAbility> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("roof_height", 2).forGetter(a -> a.roofHeight),
            Codec.INT.optionalFieldOf("roof_radius", 1).forGetter(a -> a.roofRadius),
            Codec.DOUBLE.optionalFieldOf("particle_radius", 3.0).forGetter(a -> a.particleRadius),
            BooleanValueHolder.CODEC.optionalFieldOf("prevent_in_rain", BooleanValueHolder.TRUE).forGetter(a -> a.preventInRain),
            BooleanValueHolder.CODEC.optionalFieldOf("prevent_in_water_or_rain", BooleanValueHolder.TRUE).forGetter(a -> a.preventInWaterOrRain),
            propertiesCodec(), stateCodec(), energyBarUsagesCodec()
    ).apply(instance, UmbrellaAbility::new));

    public final int roofHeight;
    public final int roofRadius;
    public final double particleRadius;
    public final BooleanValueHolder preventInRain, preventInWaterOrRain;

    public UmbrellaAbility(int roofHeight, int roofRadius, double particleRadius, BooleanValueHolder preventInRain, BooleanValueHolder preventInWaterOrRain, AbilityProperties properties, AbilityStateManager stateManager, List<EnergyBarUsage> energyBarUsages) {
        super(properties, stateManager, energyBarUsages);
        this.roofHeight = Mth.clamp(roofHeight, 1, 2);
        this.roofRadius = Mth.clamp(roofRadius, 0, 4);
        this.particleRadius = Mth.clamp(particleRadius, 0.0, 5.0);
        this.preventInRain = preventInRain;
        this.preventInWaterOrRain = preventInWaterOrRain;
    }

    public record Data(int roofHeight, int roofRadius, double particleRadius) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Data::roofHeight, ByteBufCodecs.VAR_INT, Data::roofRadius, ByteBufCodecs.DOUBLE, Data::particleRadius, Data::new);
    }

    public static Data getData(LivingEntity entity) {
        return entity.getData(KryptoniteAttachments.UMBRELLA).orElse(null);
    }

    private static Data createData(Player player) {
        boolean enabled = false;
        int roofHeight = 0;
        int roofRadius = 0;
        double particleRadius = 0.0;

        for (AbilityInstance<UmbrellaAbility> instance : AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.UMBRELLA.get())) {
            UmbrellaAbility ability = instance.getAbility();

            enabled = true;
            roofHeight = Math.max(roofHeight, ability.roofHeight);
            roofRadius = Math.max(roofRadius, ability.roofRadius);
            particleRadius = Math.max(particleRadius, ability.particleRadius);
        }

        return enabled ? new Data(roofHeight, roofRadius, particleRadius) : null;
    }

    @SubscribeEvent
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !player.isAlive()) return;

        Optional<Data> current = player.getData(KryptoniteAttachments.UMBRELLA);
        Optional<Data> updated = Optional.ofNullable(createData(player));

        if (!current.equals(updated)) {
            player.setData(KryptoniteAttachments.UMBRELLA, updated);
        }
    }

    public static boolean inRoof(Data data, int x, int z, int entityX, int entityZ) {
        if (data == null) return false;

        int dx = Math.abs(x - entityX);
        int dz = Math.abs(z - entityZ);
        int radius = data.roofRadius();

        return dx <= radius && dz <= radius;
    }

    public static boolean inParticle(Data data, Vec3 particlePos, Vec3 entityPos) {
        if (data == null) return false;

        double dx = particlePos.x - entityPos.x;
        double dy = particlePos.y - entityPos.y;
        double dz = particlePos.z - entityPos.z;
        double radiusSquared = data.particleRadius() * data.particleRadius();

        return dx * dx + dy * dy + dz * dz <= radiusSquared;
    }

    public static boolean shouldModifyIsInRain(LivingEntity livingEntity) {
        for (AbilityInstance<UmbrellaAbility> instance : AbilityUtil.getEnabledInstances(livingEntity, KryptoniteAbilitySerializers.UMBRELLA.get())) {
            if (instance.getAbility().preventInRain.get(DataContext.forAbility(livingEntity, instance))) return true;
        }

        return false;
    }

    public static boolean shouldModifyIsInWaterOrRain(LivingEntity livingEntity) {
        for (AbilityInstance<UmbrellaAbility> instance : AbilityUtil.getEnabledInstances(livingEntity, KryptoniteAbilitySerializers.UMBRELLA.get())) {
            if (instance.getAbility().preventInWaterOrRain.get(DataContext.forAbility(livingEntity, instance))) return true;
        }

        return false;
    }

    @Override
    public AbilitySerializer<?> getSerializer() {
        return KryptoniteAbilitySerializers.UMBRELLA.get();
    }

    public static class Serializer extends AbilitySerializer<UmbrellaAbility> {

        @Override
        public MapCodec<UmbrellaAbility> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Ability, UmbrellaAbility> builder, HolderLookup.Provider provider) {
            builder.setDescription("Prevents rain & snow fall in a radius around the player by creating a fake roof. See also: https://minecraft.wiki/w/Rain")
                    .addOptional("roof_height", SettingType.intRange(1, 2), "Height of the fake roof above the player (in blocks).", 2)
                    .addOptional("roof_radius", SettingType.intRange(0, 4), "Radius of the fake roof from the player (in blocks).", 1)
                    .addOptional("particle_radius", SettingType.doubleRange(0.0, 5.0), "Radius around the player in which rain & snow particles are prevented from being within the roof area.", 3.0)
                    .addOptional("prevent_in_rain", TYPE_BOOLEAN_VALUE, "If true, prevents entities (and some blocks) within the roof area from being considered in rain.", true)
                    .addOptional("prevent_in_water_or_rain", TYPE_BOOLEAN_VALUE, "If true, prevents entities (and some blocks) within the roof area from being considered in water or rain, unless they are actually in water.", true)
                    .addExampleObject(new UmbrellaAbility(2, 1, 3.0, BooleanValueHolder.TRUE, BooleanValueHolder.TRUE, AbilityProperties.BASIC, AbilityStateManager.EMPTY, List.of()));
        }
    }

}