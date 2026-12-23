package dev.guzt.anvilfluidtest.init;

import dev.guzt.anvilfluidtest.AnvilFluidTest;
import dev.guzt.anvilfluidtest.fluid.TestGasFluid;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 注册测试流体。
 */
public final class TestFluids {
    /** 流体注册器。 */
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, AnvilFluidTest.MOD_ID);

    /** 管网实验气体。 */
    public static final DeferredHolder<Fluid, TestGasFluid> TEST_GAS = FLUIDS.register(
        "test_gas",
        () -> new TestGasFluid(Fluid.Properties.of().descriptionId("block.anvilfluidtest.test_gas"))
    );

    private TestFluids() {
    }

    /**
     * 将流体注册器绑定到模组事件总线。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        FLUIDS.register(modEventBus);
    }
}
