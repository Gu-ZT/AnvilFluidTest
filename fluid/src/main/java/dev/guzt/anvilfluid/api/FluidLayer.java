package dev.guzt.anvilfluid.api;

import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 表示储罐中一段连续的流体层。
 */
public final class FluidLayer {
    private final FluidStack fluid;
    private final double bottom;
    private final double top;

    /**
     * 创建流体层。
     *
     * @param fluid 该层的流体
     * @param bottom 该层底部相对高度，范围为 0 到 1
     * @param top 该层顶部相对高度，范围为 0 到 1
     */
    public FluidLayer(FluidStack fluid, double bottom, double top) {
        this.fluid = fluid.copy();
        this.bottom = bottom;
        this.top = top;
    }

    /**
     * 返回该层流体的副本。
     *
     * @return 流体副本
     */
    public FluidStack fluid() {
        return this.fluid.copy();
    }

    /**
     * 返回该层底部相对高度。
     *
     * @return 底部相对高度
     */
    public double bottom() {
        return this.bottom;
    }

    /**
     * 返回该层顶部相对高度。
     *
     * @return 顶部相对高度
     */
    public double top() {
        return this.top;
    }

    /**
     * 返回该层相对高度。
     *
     * @return 层高度
     */
    public double height() {
        return this.top - this.bottom;
    }
}
