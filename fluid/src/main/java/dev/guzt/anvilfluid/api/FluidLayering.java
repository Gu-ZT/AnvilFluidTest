package dev.guzt.anvilfluid.api;

import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 根据密度创建储罐流体层。
 *
 * <p>密度较高的流体排在列表前方并占据较低位置。密度相同的流体按注册表标识符排序，
 * 这样客户端和服务端可以得到一致的层顺序。</p>
 */
public final class FluidLayering {
    private FluidLayering() {
    }

    /**
     * 按密度从高到低复制并排序流体堆。
     *
     * @param contents 待排序流体
     * @return 排序后的流体副本
     */
    public static List<FluidStack> sortByDensity(List<FluidStack> contents) {
        List<FluidStack> sorted = new ArrayList<>();
        for (FluidStack content : contents) {
            if (!content.isEmpty()) {
                sorted.add(content.copy());
            }
        }
        sorted.sort(FluidLayering::compareByDensity);
        return List.copyOf(sorted);
    }

    /**
     * 将流体堆转换为储罐层。
     *
     * @param contents 待分层流体
     * @param capacity 储罐容量，单位为毫桶
     * @return 从底部到顶部排列的流体层
     */
    public static List<FluidLayer> createLayers(List<FluidStack> contents, int capacity) {
        if (capacity <= 0) {
            return List.of();
        }
        List<FluidStack> sorted = sortByDensity(contents);
        List<FluidLayer> layers = new ArrayList<>();
        double bottom = 0;
        for (FluidStack fluid : sorted) {
            if (bottom >= 1) {
                break;
            }
            double amount = (double) fluid.getAmount() / capacity;
            double top = Math.min(1, bottom + amount);
            layers.add(new FluidLayer(fluid, bottom, top));
            bottom = top;
        }
        return List.copyOf(layers);
    }

    /**
     * 根据储罐相对高度返回对应流体。
     *
     * @param layers 从底部到顶部排列的流体层
     * @param relativeHeight 相对高度，范围通常为 0 到 1
     * @return 对应流体的副本；没有流体时返回 {@link FluidStack#EMPTY}
     */
    public static FluidStack atHeight(List<FluidLayer> layers, double relativeHeight) {
        for (FluidLayer layer : layers) {
            if (relativeHeight <= layer.top()) {
                return layer.fluid();
            }
        }
        if (layers.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return layers.get(layers.size() - 1).fluid();
    }

    private static int compareByDensity(FluidStack left, FluidStack right) {
        int densityComparison = Double.compare(
            FluidPropertiesRegistry.densityOf(right.getFluid()),
            FluidPropertiesRegistry.densityOf(left.getFluid())
        );
        if (densityComparison != 0) {
            return densityComparison;
        }
        Fluid leftFluid = left.getFluid();
        Fluid rightFluid = right.getFluid();
        String leftId = BuiltInRegistries.FLUID.getKey(leftFluid).toString();
        String rightId = BuiltInRegistries.FLUID.getKey(rightFluid).toString();
        return leftId.compareTo(rightId);
    }
}
