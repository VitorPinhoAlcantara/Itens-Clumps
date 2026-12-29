package org.topiinho.itensclumps;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = ItensClumps.MODID)
public class ClumpCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("itensclumps")
                .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("radius")
                        .executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("commands.itens_clumps.radius.query", Config.MERGE_RADIUS.get().toString()), false);
                            return 1;
                        })
                        .then(Commands.argument("blocks", DoubleArgumentType.doubleArg(Config.VANILLA_RADIUS, Config.MAX_RADIUS))
                                .executes(context -> {
                                    double radius = DoubleArgumentType.getDouble(context, "blocks");
                                    Config.MERGE_RADIUS.set(radius);
                                    Config.MERGE_RADIUS.save();
                                    context.getSource().sendSuccess(
                                            () -> Component.translatable("commands.itens_clumps.radius.set", Double.toString(radius)), true);
                                    return 1;
                                }))));
    }
}
