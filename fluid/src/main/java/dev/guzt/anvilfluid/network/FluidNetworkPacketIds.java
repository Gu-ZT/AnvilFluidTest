package dev.guzt.anvilfluid.network;

import dev.guzt.anvilfluid.AnvilFluid;
import net.minecraft.resources.Identifier;

/**
 * 生成流体库网络包标识符。
 */
public final class FluidNetworkPacketIds {
    private FluidNetworkPacketIds() {
    }

    /**
     * 根据路径创建流体库网络包标识符。
     *
     * @param path 网络包路径
     * @return 流体库命名空间下的标识符
     */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(AnvilFluid.MOD_ID, path);
    }
}
