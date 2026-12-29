package net.alkanphel.kryptonite.power.logic.molang;

import net.alkanphel.kryptonite.Kryptonite;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.threetag.palladium.documentation.MoLangQueryDocumentationBuilder;
import net.threetag.palladium.event.RegisterMoLangQueriesEvent;
import net.threetag.palladium.logic.molang.EntityContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.redlance.mocha.runtime.binding.Binding;
import org.redlance.mocha.runtime.value.ObjectProperty;
import org.redlance.mocha.runtime.value.ObjectValue;
import org.redlance.mocha.runtime.value.Value;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@EventBusSubscriber(modid = Kryptonite.MOD_ID)
public class KryptoniteQueries implements ObjectValue {

    public static final String DIFFICULTY = "difficulty";

    @SubscribeEvent
    static void registerMoLang(RegisterMoLangQueriesEvent e) {
        e.register(Kryptonite.MOD_ID, KryptoniteQueries.class, KryptoniteQueries::new, KryptoniteQueries::addDocumentation);
    }

    static void addDocumentation(MoLangQueryDocumentationBuilder builder) {
        builder.setDescription("Queries added by Kryptonite.")
                .add("difficulty", "The current world difficulty as an integer: 0 for peaceful, 1 for easy, 2 for normal, and 3 for hard.");
    }

    private final EntityContext context;
    private final Map<String, Supplier<Object>> functions = new HashMap<>();

    public KryptoniteQueries(EntityContext context) {
        this.context = context;
        this.functions.put(DIFFICULTY, this::difficulty);
    }

    @Override
    public @NotNull Value get(@NotNull String name) {
        if (this.functions.containsKey(name)) {
            return Value.of(this.functions.get(name).get());
        }
        return Value.nil();
    }

    @Override
    public @Nullable ObjectProperty getProperty(@NotNull String name) {
        return null;
    }

    @Binding(DIFFICULTY)
    public double difficulty() {
        return context.entity() != null ? context.level().getDifficulty().getId() : 0D;
    }

}