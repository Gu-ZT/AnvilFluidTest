package dev.guzt.anvilfluidtest;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Anvil Fluid Test 客户端测试模组入口。
 */
@Mod(AnvilFluidTest.MOD_ID)
public final class AnvilFluidTest {
    /** 模组标识符。 */
    public static final String MOD_ID = "anvilfluidtest";

    /**
     * 创建客户端测试模组入口。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public AnvilFluidTest(IEventBus modEventBus) {
    }
}
