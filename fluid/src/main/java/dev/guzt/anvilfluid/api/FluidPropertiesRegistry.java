package dev.guzt.anvilfluid.api;

import net.minecraft.world.level.material.Fluid;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 保存实验流体属性的全局注册表。
 *
 * <p>未显式注册的流体使用密度为 1000、非气体且不可扩散的默认属性。</p>
 */
public final class FluidPropertiesRegistry {
    private static final FluidProperties DEFAULT_PROPERTIES = new FluidProperties(1000, false, 0);
    private static final Map<Fluid, FluidProperties> PROPERTIES = new IdentityHashMap<>();

    private FluidPropertiesRegistry() {
    }

    /**
     * 注册一个流体的实验属性。
     *
     * @param fluid 目标流体
     * @param properties 目标属性
     */
    public static void register(Fluid fluid, FluidProperties properties) {
        if (fluid == null) {
            throw new IllegalArgumentException("Fluid must not be null");
        }
        if (properties == null) {
            throw new IllegalArgumentException("Fluid properties must not be null");
        }
        PROPERTIES.put(fluid, properties);
    }

    /**
     * 查询一个流体的实验属性。
     *
     * @param fluid 目标流体
     * @return 已注册属性或默认属性
     */
    public static FluidProperties get(Fluid fluid) {
        FluidProperties properties = PROPERTIES.get(fluid);
        if (properties == null) {
            return DEFAULT_PROPERTIES;
        }
        return properties;
    }

    /**
     * 查询一个流体的密度。
     *
     * @param fluid 目标流体
     * @return 流体密度
     */
    public static double densityOf(Fluid fluid) {
        return get(fluid).density();
    }

    /**
     * 查询一个流体是否属于气体。
     *
     * @param fluid 目标流体
     * @return 流体属于气体时返回 {@code true}
     */
    public static boolean isGas(Fluid fluid) {
        return get(fluid).isGas();
    }

    /**
     * 查询一个流体的气体扩散速率。
     *
     * @param fluid 目标流体
     * @return 单个网络刻的最大扩散量
     */
    public static int diffusionRateOf(Fluid fluid) {
        return get(fluid).diffusionRate();
    }
}
