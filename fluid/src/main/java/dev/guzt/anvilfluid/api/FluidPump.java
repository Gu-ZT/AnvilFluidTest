package dev.guzt.anvilfluid.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * 表示管网中的红石泵。
 */
public final class FluidPump {
    private final BlockPos position;
    private Direction outputDirection;
    private boolean active;

    /**
     * 创建一个泵。
     *
     * @param position 泵方块位置
     * @param outputDirection 泵的输出方向
     * @param active 泵是否启动
     */
    public FluidPump(BlockPos position, Direction outputDirection, boolean active) {
        this.position = position.immutable();
        this.outputDirection = outputDirection;
        this.active = active;
    }

    /**
     * 返回泵位置。
     *
     * @return 泵位置
     */
    public BlockPos position() {
        return this.position;
    }

    /**
     * 返回泵输出方向。
     *
     * @return 输出方向
     */
    public Direction outputDirection() {
        return this.outputDirection;
    }

    /**
     * 返回泵是否处于启动状态。
     *
     * @return 泵启动时返回 {@code true}
     */
    public boolean active() {
        return this.active;
    }

    /**
     * 更新泵状态。
     *
     * @param outputDirection 新的输出方向
     * @param active 新的启动状态
     */
    public void update(Direction outputDirection, boolean active) {
        this.outputDirection = outputDirection;
        this.active = active;
    }
}
