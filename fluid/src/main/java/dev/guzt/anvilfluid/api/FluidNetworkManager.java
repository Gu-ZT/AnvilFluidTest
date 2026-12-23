package dev.guzt.anvilfluid.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 管理每个服务端世界的实验流体管网。
 *
 * <p>方块实体在加载和卸载时登记管道、端点和泵。管理器只在拓扑变化后重建连通分量，
 * 每个服务端刻复用缓存网络执行气体扩散和泵输送。</p>
 */
public final class FluidNetworkManager {
    /** 全局流体管网管理器。 */
    public static final FluidNetworkManager INSTANCE = new FluidNetworkManager();

    private final Map<ServerLevel, FluidNetworkState> states = new IdentityHashMap<>();

    private FluidNetworkManager() {
    }

    /**
     * 登记一个管道方块。
     *
     * @param level 管道所在世界
     * @param position 管道位置
     */
    public void registerPipe(ServerLevel level, BlockPos position) {
        this.state(level).registerPipe(position);
    }

    /**
     * 移除一个管道方块。
     *
     * @param level 管道所在世界
     * @param position 管道位置
     */
    public void unregisterPipe(ServerLevel level, BlockPos position) {
        FluidNetworkState state = this.states.get(level);
        if (state != null) {
            state.unregisterPipe(position);
        }
    }

    /**
     * 登记一个流体端点。
     *
     * @param level 端点所在世界
     * @param endpoint 流体端点
     */
    public void registerEndpoint(ServerLevel level, FluidEndpoint endpoint) {
        this.state(level).registerEndpoint(endpoint);
    }

    /**
     * 移除一个流体端点。
     *
     * @param level 端点所在世界
     * @param position 端点位置
     */
    public void unregisterEndpoint(ServerLevel level, BlockPos position) {
        FluidNetworkState state = this.states.get(level);
        if (state != null) {
            state.unregisterEndpoint(position);
        }
    }

    /**
     * 登记一个流体泵。
     *
     * @param level 泵所在世界
     * @param position 泵位置
     * @param outputDirection 泵输出方向
     * @param active 泵是否启动
     */
    public void registerPump(ServerLevel level, BlockPos position, Direction outputDirection, boolean active) {
        this.state(level).registerPipe(position);
        this.state(level).registerPump(new FluidPump(position, outputDirection, active));
    }

    /**
     * 更新一个流体泵的朝向和启动状态。
     *
     * @param level 泵所在世界
     * @param position 泵位置
     * @param outputDirection 泵输出方向
     * @param active 泵是否启动
     */
    public void updatePump(ServerLevel level, BlockPos position, Direction outputDirection, boolean active) {
        this.state(level).registerPipe(position);
        this.state(level).updatePump(position, outputDirection, active);
    }

    /**
     * 移除一个流体泵。
     *
     * @param level 泵所在世界
     * @param position 泵位置
     */
    public void unregisterPump(ServerLevel level, BlockPos position) {
        FluidNetworkState state = this.states.get(level);
        if (state != null) {
            state.unregisterPump(position);
            state.unregisterPipe(position);
        }
    }

    /**
     * 标记一个世界的管网拓扑需要重建。
     *
     * @param level 目标世界
     */
    public void markDirty(ServerLevel level) {
        this.state(level).markDirty();
    }

    /**
     * 执行所有世界的一次管网更新。
     *
     * @param server 当前 Minecraft 服务端
     */
    public void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            this.state(level).tick();
        }
    }

    /**
     * 返回管网诊断摘要。
     *
     * @return 包含网络、管道、端点、泵和气体存量的摘要文本
     */
    public String summary() {
        int networks = 0;
        int pipes = 0;
        int endpoints = 0;
        int activePumps = 0;
        int gasAmount = 0;
        for (FluidNetworkState state : this.states.values()) {
            networks += state.networkCount();
            pipes += state.pipeCount();
            endpoints += state.endpointCount();
            activePumps += state.activePumpCount();
            gasAmount += state.gasAmount();
        }
        return "networks=" + networks + ", pipes=" + pipes + ", endpoints=" + endpoints
            + ", activePumps=" + activePumps + ", gas=" + gasAmount + "mB";
    }

    /**
     * 清理所有服务端世界的管网缓存。
     */
    public void clear() {
        this.states.clear();
    }

    private FluidNetworkState state(ServerLevel level) {
        FluidNetworkState state = this.states.get(level);
        if (state == null) {
            state = new FluidNetworkState();
            this.states.put(level, state);
        }
        return state;
    }
}
