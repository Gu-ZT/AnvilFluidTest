package dev.guzt.anvilfluidtest.client;

import com.mojang.logging.LogUtils;
import dev.guzt.anvilfluidtest.AnvilFluidTest;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

/**
 * 在调试客户端进入世界后自动发送流体管网命令测试。
 */
@EventBusSubscriber(modid = AnvilFluidTest.MOD_ID, value = Dist.CLIENT)
public final class FluidClientCommandRunner {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean commandSent;

    private FluidClientCommandRunner() {
    }

    /**
     * 在启用调试系统属性且客户端玩家已连接时发送一次测试命令。
     *
     * @param event 客户端刻事件
     */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("anvilfluidtest.auto_test") || commandSent) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.connection == null) {
            return;
        }
        commandSent = true;
        minecraft.player.connection.sendCommand("anvilfluidtest network run");
        LOGGER.info("FLUID_COMMAND_TEST: CLIENT_COMMAND_SENT anvilfluidtest network run");
    }
}
