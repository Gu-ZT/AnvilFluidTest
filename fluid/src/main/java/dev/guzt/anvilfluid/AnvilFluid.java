package dev.guzt.anvilfluid;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Anvil Fluid Library 模组入口。
 */
@Mod(AnvilFluid.MOD_ID)
public final class AnvilFluid {
    /** 模组标识符。 */
    public static final String MOD_ID = "anvilfluid";

    /**
     * 创建流体库模组入口。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public AnvilFluid(IEventBus modEventBus) {
    }
}
