package dev.guzt.anvilfluidtest.init;

import dev.guzt.anvilfluidtest.AnvilFluidTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 注册流体系统测试物品栏。
 */
public final class TestItemGroups {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(
        Registries.CREATIVE_MODE_TAB,
        AnvilFluidTest.MOD_ID
    );

    /** 流体系统测试物品栏。 */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FLUID_TESTS = TABS.register(
        "fluid_tests",
        () -> CreativeModeTab.builder()
            .title(net.minecraft.network.chat.Component.translatable("itemGroup.anvilfluidtest.fluid_tests"))
            .icon(() -> new ItemStack(TestItems.PROBE.get()))
            .displayItems((parameters, output) -> {
                output.accept(TestItems.FLUID_TANK.get());
                output.accept(TestItems.LARGE_FLUID_TANK.get());
                output.accept(TestItems.PIPE.get());
                output.accept(TestItems.PUMP.get());
                output.accept(TestItems.WATER_TEST_BOTTLE.get());
                output.accept(TestItems.LAVA_TEST_BOTTLE.get());
                output.accept(TestItems.GAS_TEST_BOTTLE.get());
                output.accept(TestItems.PROBE.get());
            })
            .build()
    );

    private TestItemGroups() {
    }

    /**
     * 将物品栏注册器绑定到模组事件总线。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}

