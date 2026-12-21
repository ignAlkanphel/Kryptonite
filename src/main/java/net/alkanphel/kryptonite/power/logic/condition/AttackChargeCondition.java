package net.alkanphel.kryptonite.power.logic.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteConditionSerializers;
import net.minecraft.core.HolderLookup;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.condition.Condition;
import net.threetag.palladium.logic.condition.ConditionSerializer;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.util.NumberComparator;

public record AttackChargeCondition(NumberComparator comparator, Value compareTo) implements Condition {

    public static final MapCodec<AttackChargeCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NumberComparator.CODEC.fieldOf("comparator").forGetter(AttackChargeCondition::comparator),
            Value.NUMBER_CODEC.fieldOf("compare_to").forGetter(AttackChargeCondition::compareTo)
    ).apply(instance, AttackChargeCondition::new));

    @Override
    public boolean test(DataContext context) {
        var player = context.getPlayer();
        if (player == null) return false;

        float currentCharge = player.getAttackStrengthScale(0.0f);
        float wantedCharge = compareTo.getAsFloat(context);

        return comparator.compare(currentCharge, wantedCharge);
    }

    @Override
    public ConditionSerializer<AttackChargeCondition> getSerializer() {
        return KryptoniteConditionSerializers.ATTACK_CHARGE.get();
    }

    public static class Serializer extends ConditionSerializer<AttackChargeCondition> {

        @Override
        public MapCodec<AttackChargeCondition> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Condition, AttackChargeCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Attack Charge")
                    .setDescription("Checks the player's current attack charge against a specified value. See also: https://minecraft.wiki/w/Melee_attack#Attack_cooldown")
                    .add("comparator", TYPE_NUMBER_COMPARATOR, "Comparison operator being used.")
                    .add("compare_to", TYPE_DOUBLE_VALUE, "Value that is being compared against.")
                    .addExampleObject(new AttackChargeCondition(NumberComparator.GREATER_OR_EQUAL, new StaticValue(1.0F)))
                    .addExampleObject(new AttackChargeCondition(NumberComparator.EQUALS, new StaticValue(0.5F)));
        }
    }

}