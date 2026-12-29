package net.alkanphel.kryptonite.power.logic.action;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.KryptoniteActionSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.action.Action;
import net.threetag.palladium.logic.action.ActionSerializer;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.FloatValueHolder;

public class SetHealthAction extends Action {

    public static final MapCodec<SetHealthAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            FloatValueHolder.CODEC.fieldOf("amount").forGetter(a -> a.amount)
    ).apply(instance, SetHealthAction::new));

    private final FloatValueHolder amount;

    public SetHealthAction(FloatValueHolder amount) {
        this.amount = amount;
    }

    @Override
    protected boolean execute(DataContext context) {
        if (context.getEntity() instanceof LivingEntity living) {
            living.setHealth(Mth.clamp(amount.get(context), 0.0F, living.getMaxHealth()));
            return true;
        }

        return false;
    }

    @Override
    public ActionSerializer<?> getSerializer() {
        return KryptoniteActionSerializers.SET_HEALTH.get();
    }

    public static class Serializer extends ActionSerializer<SetHealthAction> {

        @Override
        public MapCodec<SetHealthAction> codec() {
            return CODEC;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<Action, SetHealthAction> builder, HolderLookup.Provider provider) {
            builder.setName("Set Health")
                    .setDescription("Sets the entity's current health.")
                    .add("amount", TYPE_FLOAT_VALUE, "The amount of health to set.")
                    .addExampleObject(new SetHealthAction(new FloatValueHolder(4)));
        }
    }

}