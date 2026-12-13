package net.alkanphel.kryptonite.power.logic.condition.damage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageCondition;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.damage.internal.DamageConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.documentation.SettingType;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.condition.TrueCondition;
import net.threetag.palladium.logic.context.DataContext;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public record DamageEntityDamageCondition(EntitySource source, Condition condition) implements DamageCondition {

    public static final MapCodec<DamageEntityDamageCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EntitySource.CODEC.optionalFieldOf("source", EntitySource.DIRECT).forGetter(DamageEntityDamageCondition::source),
            Condition.CODEC.optionalFieldOf("conditions", TrueCondition.INSTANCE).forGetter(DamageEntityDamageCondition::condition)
    ).apply(instance, DamageEntityDamageCondition::new));

    @Override
    public boolean test(DataContext context) {
        DamageSource damageSource = context.get(KryptoniteDataContextKeys.DAMAGE_SOURCE);

        Entity entity = switch (source) {
            case DIRECT -> damageSource.getDirectEntity();
            case CAUSING -> damageSource.getEntity();
        };

        return entity != null && condition.test(context.asEntity(entity));
    }

    @Override
    public DamageConditionSerializer<DamageEntityDamageCondition> getSerializer() {
        return DamageConditionSerializers.DAMAGE_ENTITY.get();
    }

    public static class Serializer extends DamageConditionSerializer<DamageEntityDamageCondition> {

        @Override
        public MapCodec<DamageEntityDamageCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<DamageCondition, DamageEntityDamageCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Damage Entity")
                    .setDescription("Checks the entity associated with the damage source.")
                    .addOptional("source", SettingType.enumList(EntitySource.values()), "Whether to check the direct entity (e.g. the projectile) or the causing entity (e.g. the shooter).", EntitySource.DIRECT)
                    .addOptional("conditions", TYPE_CONDITION_LIST, "Condition(s) the entity must meet.")
                    .addExampleObject(new DamageEntityDamageCondition(EntitySource.DIRECT, TrueCondition.INSTANCE));
        }
    }

    public enum EntitySource implements StringRepresentable {
        DIRECT, CAUSING;

        public static final Codec<EntitySource> CODEC = StringRepresentable.fromEnum(EntitySource::values);

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

}