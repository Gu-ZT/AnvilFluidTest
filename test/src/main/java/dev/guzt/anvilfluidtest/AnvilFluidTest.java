package dev.guzt.anvilfluidtest;

import dev.guzt.anvilfluid.api.FluidProperties;
import dev.guzt.anvilfluid.api.FluidPropertiesRegistry;
import dev.guzt.anvilfluidtest.init.TestBlockEntities;
import dev.guzt.anvilfluidtest.init.TestBlocks;
import dev.guzt.anvilfluidtest.init.TestFluids;
import dev.guzt.anvilfluidtest.init.TestItemGroups;
import dev.guzt.anvilfluidtest.init.TestItems;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Anvil Fluid Test 客户端测试模组入口。
 */
@Mod(AnvilFluidTest.MOD_ID)
public final class AnvilFluidTest {
    /** 模组标识符。 */
    public static final String MOD_ID = "anvilfluidtest";

    /**
     * 创建客户端测试模组入口并注册测试内容。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public AnvilFluidTest(IEventBus modEventBus) {
        TestFluids.register(modEventBus);
        TestBlocks.register(modEventBus);
        TestItems.register(modEventBus);
        TestBlockEntities.register(modEventBus);
        TestItemGroups.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::registerCapabilities);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FluidPropertiesRegistry.register(Fluids.WATER, new FluidProperties(1000, false, 0));
            FluidPropertiesRegistry.register(Fluids.LAVA, new FluidProperties(3000, false, 0));
            FluidPropertiesRegistry.register(TestFluids.TEST_GAS.get(), new FluidProperties(0.1, true, 200));
        });
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            TestBlockEntities.FLUID_TANK.get(),
            (blockEntity, side) -> blockEntity.fluidHandler()
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            TestBlockEntities.LARGE_FLUID_TANK.get(),
            (blockEntity, side) -> blockEntity.fluidHandler()
        );
    }
}
