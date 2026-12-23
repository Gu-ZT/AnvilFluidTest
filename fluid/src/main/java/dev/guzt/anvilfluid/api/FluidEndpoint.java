package dev.guzt.anvilfluid.api;

import net.minecraft.core.BlockPos;

/**
 * 表示可以连接到实验管网的流体端点。
 */
public interface FluidEndpoint {
    /**
     * 返回端点方块位置。
     *
     * @return 端点方块位置
     */
    BlockPos position();

    /**
     * 返回端点的流体存储器。
     *
     * @return 流体存储器
     */
    FluidStorage storage();
}
