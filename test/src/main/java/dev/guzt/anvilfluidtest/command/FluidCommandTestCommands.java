package dev.guzt.anvilfluidtest.command;

import dev.guzt.anvilfluidtest.AnvilFluidTest;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandPermissionLevels;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 注册流体管网命令驱动测试。
 */
@EventBusSubscriber(modid = AnvilFluidTest.MOD_ID)
public final class FluidCommandTestCommands {
    private FluidCommandTestCommands() {
    }

    /**
     * 注册流体管网测试命令。
     *
     * @param event 命令注册事件
     */
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(
            Commands.literal("anvilfluidtest")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("network")
                    .then(Commands.literal("setup")
                        .executes(context -> FluidCommandTestRunner.setup(context.getSource())))
                    .then(Commands.literal("verify")
                        .executes(context -> FluidCommandTestRunner.verify(context.getSource())))
                    .then(Commands.literal("run")
                        .executes(context -> FluidCommandTestRunner.run(context.getSource())))
                )
        );
    }
}


