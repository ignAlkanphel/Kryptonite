package net.alkanphel.kryptonite.power.logic.value;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteValueSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.FloatValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.logic.value.ValueSerializer;

public class AttackChargeValue extends FloatValue {

    public static final MapCodec<AttackChargeValue> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            modifyFunctionCodec()
    ).apply(instance, AttackChargeValue::new));

    public AttackChargeValue(String molang) {
        super(molang);
    }

    @Override
    public float getFloat(DataContext context) {
        Player player = context.getPlayer();
        return player != null ? player.getAttackStrengthScale(0.0F) : 0.0F;
    }

    @Override
    public ValueSerializer<?> getSerializer() {
        return KryptoniteValueSerializers.ATTACK_CHARGE.get();
    }

    public static class Serializer extends FloatSerializer<AttackChargeValue> {

        @Override
        public MapCodec<AttackChargeValue> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Value, AttackChargeValue> builder, HolderLookup.Provider provider) {
            builder.setName("Attack Charge")
                    .setDescription("Returns the player's current attack charge, a float range from 0.0 to 1.0. See also: https://minecraft.wiki/w/Melee_attack#Attack_cooldown")
                    .addExampleObject(new AttackChargeValue("this * 2"));
        }
    }

}