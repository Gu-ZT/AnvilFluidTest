package dev.guzt.anvilfluidtest.gametest;

import dev.guzt.anvilfluid.api.FluidNetworkManager;
import dev.guzt.anvilfluid.api.FluidProperties;
import dev.guzt.anvilfluid.api.FluidPropertiesRegistry;
import dev.guzt.anvilfluidtest.AnvilFluidTest;
import dev.guzt.anvilfluidtest.block.PumpBlock;
import dev.guzt.anvilfluidtest.block.entity.FluidTankBlockEntity;
import dev.guzt.anvilfluidtest.init.TestBlocks;
import dev.guzt.anvilfluidtest.init.TestFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.function.Consumer;

/**
 * 在专用 GameTest 服务端回归验证流体层、气体扩散和红石泵。
 */
@EventBusSubscriber(modid = AnvilFluidTest.MOD_ID)
public final class FluidGameTests {
    private static final Identifier TEST_ID = Identifier.fromNamespaceAndPath(
        AnvilFluidTest.MOD_ID,
        "fluid_network"
    );
    private static final Identifier FUNCTION_ID = Identifier.fromNamespaceAndPath(
        AnvilFluidTest.MOD_ID,
        "fluid_network"
    );
    private static final Identifier ENVIRONMENT_ID = Identifier.fromNamespaceAndPath(
        AnvilFluidTest.MOD_ID,
        "fluid_network"
    );
    private static final Identifier STRUCTURE_ID = Identifier.fromNamespaceAndPath(
        AnvilFluidTest.MOD_ID,
        "empty"
    );
    private static final ResourceKey<Consumer<GameTestHelper>> FUNCTION_KEY = ResourceKey.create(
        Registries.TEST_FUNCTION,
        FUNCTION_ID
    );

    private FluidGameTests() {
    }

    /**
     * 注册流体 GameTest 函数。
     *
     * @param event 测试函数注册事件
     */
    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(
            Registries.TEST_FUNCTION,
            registry -> registry.register(FUNCTION_KEY, FluidGameTests::verifyNetwork)
        );
    }

    /**
     * 注册流体 GameTest 实例。
     *
     * @param event GameTest 注册事件
     */
    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(ENVIRONMENT_ID);
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(
            environment,
            STRUCTURE_ID,
            80,
            0,
            true,
            Rotation.NONE
        );
        event.registerTest(TEST_ID, new FunctionGameTestInstance(FUNCTION_KEY, data));
    }

    private static String describePair(FluidTankBlockEntity source, FluidTankBlockEntity target) {
        return "，" + FluidNetworkManager.INSTANCE.summary()
            + "，源=" + source.describeContents()
            + "，目标=" + target.describeContents();
    }

    private static void verifyNetwork(GameTestHelper helper) {
        FluidPropertiesRegistry.register(Fluids.WATER, new FluidProperties(1000, false, 0));
        FluidPropertiesRegistry.register(Fluids.LAVA, new FluidProperties(3000, false, 0));
        FluidPropertiesRegistry.register(TestFluids.TEST_GAS.get(), new FluidProperties(0.1, true, 200));

        BlockPos pumpSourcePos = new BlockPos(0, 1, 0);
        BlockPos pumpInputPipePos = new BlockPos(1, 1, 0);
        BlockPos pumpPos = new BlockPos(2, 1, 0);
        BlockPos pumpRedstonePos = new BlockPos(2, 1, 1);
        BlockPos pumpOutputPipePos = new BlockPos(3, 1, 0);
        BlockPos pumpTargetPos = new BlockPos(4, 1, 0);
        BlockPos gasSourcePos = new BlockPos(0, 1, 2);
        BlockPos gasPipeOnePos = new BlockPos(1, 1, 2);
        BlockPos gasPipeTwoPos = new BlockPos(2, 1, 2);
        BlockPos gasTargetPos = new BlockPos(3, 1, 2);

        helper.setBlock(pumpSourcePos, TestBlocks.FLUID_TANK.get());
        helper.setBlock(pumpInputPipePos, TestBlocks.PIPE.get());
        helper.setBlock(pumpRedstonePos, Blocks.REDSTONE_BLOCK);
        helper.setBlock(pumpOutputPipePos, TestBlocks.PIPE.get());
        helper.setBlock(pumpTargetPos, TestBlocks.FLUID_TANK.get());
        helper.setBlock(gasSourcePos, TestBlocks.FLUID_TANK.get());
        helper.setBlock(gasPipeOnePos, TestBlocks.PIPE.get());
        helper.setBlock(gasPipeTwoPos, TestBlocks.PIPE.get());
        helper.setBlock(gasTargetPos, TestBlocks.FLUID_TANK.get());
        helper.setBlock(
            pumpPos,
            TestBlocks.PUMP.get().defaultBlockState()
                .setValue(PumpBlock.FACING, Direction.EAST)
                .setValue(PumpBlock.POWERED, true)
        );

        FluidTankBlockEntity pumpSource = helper.getBlockEntity(pumpSourcePos, FluidTankBlockEntity.class);
        FluidTankBlockEntity pumpTarget = helper.getBlockEntity(pumpTargetPos, FluidTankBlockEntity.class);
        FluidTankBlockEntity gasSource = helper.getBlockEntity(gasSourcePos, FluidTankBlockEntity.class);
        FluidTankBlockEntity gasTarget = helper.getBlockEntity(gasTargetPos, FluidTankBlockEntity.class);
        pumpSource.storage().insert(new FluidStack(Fluids.WATER, 1000));
        pumpSource.storage().insert(new FluidStack(Fluids.LAVA, 1000));
        gasSource.storage().insert(new FluidStack(TestFluids.TEST_GAS.get(), 1000));

        helper.assertTrue(
            pumpSource.storage().layers().get(0).fluid().getFluid() == Fluids.LAVA,
            "密度更高的熔岩应位于储罐底部"
        );
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(
                pumpTarget.storage().amountOf(Fluids.WATER) > 0,
                "红石泵应沿分支管道向目标储罐输送流体" + describePair(pumpSource, pumpTarget)
            );
            helper.assertTrue(
                gasTarget.storage().amountOf(TestFluids.TEST_GAS.get()) > 0,
                "气体应在相连储罐之间扩散" + describePair(gasSource, gasTarget)
            );
            helper.succeed();
        });
    }
}
