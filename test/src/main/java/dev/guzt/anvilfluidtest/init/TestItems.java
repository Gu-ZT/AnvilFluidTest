package dev.guzt.anvilfluidtest.init;

import dev.guzt.anvilfluidtest.AnvilFluidTest;
import dev.guzt.anvilfluidtest.item.FluidProbeItem;
import dev.guzt.anvilfluidtest.item.FluidTestBottleItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 注册流体管网测试物品。
 */
public final class TestItems {
    /** 物品注册器。 */
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, AnvilFluidTest.MOD_ID);

    /** 小型储罐物品。 */
    public static final DeferredHolder<Item, BlockItem> FLUID_TANK = ITEMS.register(
        "fluid_tank",
        () -> new BlockItem(TestBlocks.FLUID_TANK.get(), new Item.Properties())
    );

    /** 大型储罐物品。 */
    public static final DeferredHolder<Item, BlockItem> LARGE_FLUID_TANK = ITEMS.register(
        "large_fluid_tank",
        () -> new BlockItem(TestBlocks.LARGE_FLUID_TANK.get(), new Item.Properties())
    );

    /** 管道物品。 */
    public static final DeferredHolder<Item, BlockItem> PIPE = ITEMS.register(
        "pipe",
        () -> new BlockItem(TestBlocks.PIPE.get(), new Item.Properties())
    );

    /** 泵物品。 */
    public static final DeferredHolder<Item, BlockItem> PUMP = ITEMS.register(
        "pump",
        () -> new BlockItem(TestBlocks.PUMP.get(), new Item.Properties())
    );

    /** 水测试瓶。 */
    public static final DeferredHolder<Item, FluidTestBottleItem> WATER_TEST_BOTTLE = ITEMS.register(
        "water_test_bottle",
        () -> new FluidTestBottleItem(Fluids.WATER)
    );

    /** 熔岩测试瓶。 */
    public static final DeferredHolder<Item, FluidTestBottleItem> LAVA_TEST_BOTTLE = ITEMS.register(
        "lava_test_bottle",
        () -> new FluidTestBottleItem(Fluids.LAVA)
    );

    /** 气体测试瓶。 */
    public static final DeferredHolder<Item, FluidTestBottleItem> GAS_TEST_BOTTLE = ITEMS.register(
        "gas_test_bottle",
        () -> new FluidTestBottleItem(TestFluids.TEST_GAS)
    );

    /** 管网诊断物品。 */
    public static final DeferredHolder<Item, FluidProbeItem> PROBE = ITEMS.register(
        "fluid_probe",
        () -> new FluidProbeItem(new Item.Properties().stacksTo(1))
    );

    private TestItems() {
    }

    /**
     * 将物品注册器绑定到模组事件总线。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
