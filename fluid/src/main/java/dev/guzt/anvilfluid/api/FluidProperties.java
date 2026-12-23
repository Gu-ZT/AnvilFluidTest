package dev.guzt.anvilfluid.api;

import net.minecraft.world.level.material.Fluid;

/**
 * 描述流体在实验管网中的物理属性。
 *
 * <p>密度用于储罐分层，气体标志决定是否参与管道扩散，扩散速率表示单个网络刻最多
 * 允许转移的毫桶数量。</p>
 */
public final class FluidProperties {
    private final double density;
    private final boolean gas;
    private final int diffusionRate;

    /**
     * 创建流体属性。
     *
     * @param density 流体密度，必须大于零
     * @param gas 是否将流体视为气体
     * @param diffusionRate 单个网络刻的最大扩散量，必须不小于零
     */
    public FluidProperties(double density, boolean gas, int diffusionRate) {
        if (density <= 0) {
            throw new IllegalArgumentException("Fluid density must be positive");
        }
        if (diffusionRate < 0) {
            throw new IllegalArgumentException("Fluid diffusion rate must not be negative");
        }
        this.density = density;
        this.gas = gas;
        this.diffusionRate = diffusionRate;
    }

    /**
     * 返回流体密度。
     *
     * @return 流体密度
     */
    public double density() {
        return this.density;
    }

    /**
     * 返回流体是否属于气体。
     *
     * @return 流体属于气体时返回 {@code true}
     */
    public boolean isGas() {
        return this.gas;
    }

    /**
     * 返回气体扩散速率。
     *
     * @return 单个网络刻的最大扩散量
     */
    public int diffusionRate() {
        return this.diffusionRate;
    }

    /**
     * 返回流体的实验属性描述。
     *
     * @return 属性描述
     */
    @Override
    public String toString() {
        return "FluidProperties[density=" + this.density + ", gas=" + this.gas
            + ", diffusionRate=" + this.diffusionRate + "]";
    }
}
