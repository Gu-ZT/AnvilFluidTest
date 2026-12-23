package dev.guzt.anvilfluidtest.client;

import dev.anvilcraft.lib.v2.rpc.RPC;
import dev.anvilcraft.lib.v2.rpc.RpcTarget;
import dev.guzt.anvilfluid.rpc.FluidDiagnosticsRpc;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * 管网诊断物品的客户端实现。
 *
 * <p>该类型只在客户端分发器中访问，避免专用服务端加载测试物品时解析客户端类。</p>
 */
public final class FluidProbeClient {
    private FluidProbeClient() {
    }

    /**
     * 请求服务端管网摘要并在客户端聊天栏显示结果。
     *
     * @param player 当前客户端玩家
     */
    public static void requestSummary(Player player) {
        RPC.invoke(RpcTarget.server(), FluidDiagnosticsRpc::networkSummary)
            .thenAccept(summary -> Minecraft.getInstance().execute(() ->
                player.sendSystemMessage(Component.literal("RPC: " + summary))
            ));
    }
}
