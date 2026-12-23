package dev.guzt.anvilfluid.rpc;

import dev.anvilcraft.lib.v2.rpc.RemoteCallable;
import dev.guzt.anvilfluid.api.FluidNetworkManager;

/**
 * 提供给客户端调试物品使用的流体管网 RPC 接口。
 */
public final class FluidDiagnosticsRpc {
    private FluidDiagnosticsRpc() {
    }

    /**
     * 返回服务端当前流体管网摘要。
     *
     * @return 管网诊断摘要
     */
    @RemoteCallable
    public static String networkSummary() {
        return FluidNetworkManager.INSTANCE.summary();
    }
}
