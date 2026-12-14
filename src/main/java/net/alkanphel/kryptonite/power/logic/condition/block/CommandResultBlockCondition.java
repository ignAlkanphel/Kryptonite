package net.alkanphel.kryptonite.power.logic.condition.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.alkanphel.kryptonite.power.logic.BlockLogicEnvironment;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockCondition;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializer;
import net.alkanphel.kryptonite.power.logic.condition.block.internal.BlockConditionSerializers;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContextKeys;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.documentation.CodecDocumentationBuilder;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.StaticValue;
import net.threetag.palladium.logic.value.Value;
import net.threetag.palladium.logic.value.holder.StringValueHolder;
import net.threetag.palladium.util.NumberComparator;

import java.util.concurrent.atomic.AtomicInteger;

public record CommandResultBlockCondition(StringValueHolder command, NumberComparator comparator, Value compareTo) implements BlockCondition {

    public static final MapCodec<CommandResultBlockCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringValueHolder.CODEC.fieldOf("command").forGetter(CommandResultBlockCondition::command),
            NumberComparator.CODEC.fieldOf("comparator").forGetter(CommandResultBlockCondition::comparator),
            Value.NUMBER_CODEC.fieldOf("compare_to").forGetter(CommandResultBlockCondition::compareTo)
    ).apply(instance, CommandResultBlockCondition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CommandResultBlockCondition> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodecWithRegistriesTrusted(StringValueHolder.CODEC), CommandResultBlockCondition::command,
            NumberComparator.STREAM_CODEC, CommandResultBlockCondition::comparator,
            ByteBufCodecs.fromCodecWithRegistriesTrusted(Value.NUMBER_CODEC), CommandResultBlockCondition::compareTo,
            CommandResultBlockCondition::new
    );

    @Override
    public boolean test(DataContext context) {
        if (!(context.getLevel() instanceof ServerLevel serverLevel)) return false;

        BlockState blockState = context.get(KryptoniteDataContextKeys.BLOCK_STATE);

        BlockPos blockPos = context.getBlockPos();
        if (blockPos == null) return false;

        MinecraftServer server = serverLevel.getServer();
        AtomicInteger result = new AtomicInteger();

        String blockName = blockState.getBlock().toString();

        CommandSourceStack source = new CommandSourceStack(
                CommandSource.NULL,
                Vec3.atCenterOf(blockPos),
                Vec2.ZERO,
                serverLevel,
                PermissionSet.ALL_PERMISSIONS,
                blockName,
                Component.literal(blockName),
                server,
                null
        );

        source = source.withCallback((success, returnValue) -> result.set(returnValue));
        server.getCommands().performPrefixedCommand(source, command.get(context));

        return comparator.compare(result.get(), compareTo.getAsInt(context));
    }

    @Override
    public BlockConditionSerializer<CommandResultBlockCondition> getSerializer() {
        return BlockConditionSerializers.COMMAND_RESULT.get();
    }

    public static class Serializer extends BlockConditionSerializer<CommandResultBlockCondition> {

        @Override
        public MapCodec<CommandResultBlockCondition> codec() {
            return CODEC;
        }

        @Override
        public BlockLogicEnvironment getEnvironment() {
            return BlockLogicEnvironment.SERVER;
        }

        @Override
        public void addDocumentation(CodecDocumentationBuilder<BlockCondition, CommandResultBlockCondition> builder, HolderLookup.Provider provider) {
            builder.setName("Command Result")
                    .setDescription("Runs a command at the block's position and compares its result. Operates server-side.")
                    .add("command", TYPE_STRING_VALUE, "The command to run.")
                    .add("comparator", TYPE_NUMBER_COMPARATOR, "Comparison operator being used")
                    .add("compare_to", TYPE_INT_VALUE, "Value that is being compared against")
                    .addExampleObject(new CommandResultBlockCondition(new StringValueHolder("execute align xyz if entity @e[dy=0,dx=0,dz=0]"), NumberComparator.GREATER_OR_EQUAL, new StaticValue(1)));
        }
    }

}