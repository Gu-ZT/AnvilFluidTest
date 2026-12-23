package dev.guzt.anvilfluidtest.command;

import dev.guzt.anvilfluid.api.FluidNetworkManager;
import dev.guzt.anvilfluid.api.FluidProperties;
import dev.guzt.anvilfluid.api.FluidPropertiesRegistry;
import dev.guzt.anvilfluidtest.block.PumpBlock;
import dev.guzt.anvilfluidtest.block.entity.FluidTankBlockEntity;
import dev.guzt.anvilfluidtest.init.TestBlocks;
import dev.guzt.anvilfluidtest.init.TestFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

final class FluidCommandTestFixture {
    private final ServerLevel level;
    private final BlockPos origin;
    private final BlockPos pumpSourcePosition;
    private final BlockPos pumpInputPipePosition;
    private final BlockPos pumpPosition;
    private final BlockPos pumpRedstonePosition;
    private final BlockPos pumpOutputPipePosition;
    private final BlockPos pumpTargetPosition;
    private final BlockPos gasSourcePosition;
    private final BlockPos gasPipeOnePosition;
    private final BlockPos gasPipeTwoPosition;
    private final BlockPos gasTargetPosition;

    FluidCommandTestFixture(ServerLevel level, BlockPos origin) {
        this.level = level;
        this.origin = origin.immutable();
        this.pumpSourcePosition = this.origin;
        this.pumpInputPipePosition = this.origin.offset(1, 0, 0);
        this.pumpPosition = this.origin.offset(2, 0, 0);
        this.pumpRedstonePosition = this.origin.offset(2, 0, 1);
        this.pumpOutputPipePosition = this.origin.offset(3, 0, 0);
        this.pumpTargetPosition = this.origin.offset(4, 0, 0);
        this.gasSourcePosition = this.origin.offset(0, 0, 2);
        this.gasPipeOnePosition = this.origin.offset(1, 0, 2);
        this.gasPipeTwoPosition = this.origin.offset(2, 0, 2);
        this.gasTargetPosition = this.origin.offset(3, 0, 2);
    }

    void install() {
        this.clearPositions();
        this.level.setBlockAndUpdate(this.pumpRedstonePosition, Blocks.REDSTONE_BLOCK.defaultBlockState());
        this.level.setBlockAndUpdate(this.pumpSourcePosition, TestBlocks.FLUID_TANK.get().defaultBlockState());
        this.level.setBlockAndUpdate(this.pumpInputPipePosition, TestBlocks.PIPE.get().defaultBlockState());
        this.level.setBlockAndUpdate(
            this.pumpPosition,
            TestBlocks.PUMP.get().defaultBlockState()
                .setValue(PumpBlock.FACING, Direction.EAST)
                .setValue(PumpBlock.POWERED, true)
        );
        this.level.setBlockAndUpdate(this.pumpOutputPipePosition, TestBlocks.PIPE.get().defaultBlockState());
        this.level.setBlockAndUpdate(this.pumpTargetPosition, TestBlocks.FLUID_TANK.get().defaultBlockState());
        this.level.setBlockAndUpdate(this.gasSourcePosition, TestBlocks.FLUID_TANK.get().defaultBlockState());
        this.level.setBlockAndUpdate(this.gasPipeOnePosition, TestBlocks.PIPE.get().defaultBlockState());
        this.level.setBlockAndUpdate(this.gasPipeTwoPosition, TestBlocks.PIPE.get().defaultBlockState());
        this.level.setBlockAndUpdate(this.gasTargetPosition, TestBlocks.FLUID_TANK.get().defaultBlockState());
        this.registerProperties();
        this.fillTanks();
        FluidNetworkManager.INSTANCE.markDirty(this.level);
    }

    FluidCommandTestVerification verify() {
        try {
            FluidTankBlockEntity pumpSource = this.tankAt(this.pumpSourcePosition);
            FluidTankBlockEntity pumpTarget = this.tankAt(this.pumpTargetPosition);
            FluidTankBlockEntity gasSource = this.tankAt(this.gasSourcePosition);
            FluidTankBlockEntity gasTarget = this.tankAt(this.gasTargetPosition);
            if (pumpTarget.storage().layers().isEmpty()
                || pumpTarget.storage().layers().get(0).fluid().getFluid() != Fluids.LAVA) {
                return new FluidCommandTestVerification(false, "密度分层失败：输送后的目标储罐中熔岩没有位于底层。" + this.describePair(pumpSource, pumpTarget));
            }
            if (pumpTarget.storage().amountOf(Fluids.WATER) <= 0) {
                return new FluidCommandTestVerification(false, "红石泵输送失败：目标储罐没有水。" + this.describePair(pumpSource, pumpTarget));
            }
            if (gasTarget.storage().amountOf(TestFluids.TEST_GAS.get()) <= 0) {
                return new FluidCommandTestVerification(false, "气体扩散失败：目标储罐没有测试气体。" + this.describePair(gasSource, gasTarget));
            }
            String message = "密度分层、红石泵输送和气体扩散均通过；"
                + FluidNetworkManager.INSTANCE.summary()
                + "；泵源=" + pumpSource.describeContents()
                + "；泵目标=" + pumpTarget.describeContents()
                + "；气体源=" + gasSource.describeContents()
                + "；气体目标=" + gasTarget.describeContents();
            return new FluidCommandTestVerification(true, message);
        } catch (RuntimeException exception) {
            return new FluidCommandTestVerification(false, "执行流体管网检查时发生异常：" + exception.getMessage());
        }
    }

    private void clearPositions() {
        for (BlockPos position : this.positions()) {
            this.level.setBlockAndUpdate(position, Blocks.AIR.defaultBlockState());
        }
    }

    private List<BlockPos> positions() {
        return List.of(
            this.pumpSourcePosition,
            this.pumpInputPipePosition,
            this.pumpPosition,
            this.pumpRedstonePosition,
            this.pumpOutputPipePosition,
            this.pumpTargetPosition,
            this.gasSourcePosition,
            this.gasPipeOnePosition,
            this.gasPipeTwoPosition,
            this.gasTargetPosition
        );
    }

    private void registerProperties() {
        FluidPropertiesRegistry.register(Fluids.WATER, new FluidProperties(1000, false, 0));
        FluidPropertiesRegistry.register(Fluids.LAVA, new FluidProperties(3000, false, 0));
        FluidPropertiesRegistry.register(TestFluids.TEST_GAS.get(), new FluidProperties(0.1, true, 200));
    }

    private void fillTanks() {
        FluidTankBlockEntity pumpSource = this.tankAt(this.pumpSourcePosition);
        FluidTankBlockEntity gasSource = this.tankAt(this.gasSourcePosition);
        this.clearStorage(pumpSource);
        this.clearStorage(this.tankAt(this.pumpTargetPosition));
        this.clearStorage(gasSource);
        this.clearStorage(this.tankAt(this.gasTargetPosition));
        pumpSource.storage().insert(new FluidStack(Fluids.WATER, 1000));
        pumpSource.storage().insert(new FluidStack(Fluids.LAVA, 1000));
        gasSource.storage().insert(new FluidStack(TestFluids.TEST_GAS.get(), 1000));
    }

    private void clearStorage(FluidTankBlockEntity tank) {
        for (FluidStack fluid : tank.storage().fluids()) {
            tank.storage().extract(fluid.getFluid(), fluid.getAmount());
        }
    }

    private FluidTankBlockEntity tankAt(BlockPos position) {
        if (this.level.getBlockEntity(position) instanceof FluidTankBlockEntity tank) {
            return tank;
        }
        throw new IllegalStateException("位置 " + position + " 没有储罐方块实体");
    }

    private String describePair(FluidTankBlockEntity source, FluidTankBlockEntity target) {
        return "；" + FluidNetworkManager.INSTANCE.summary()
            + "；源=" + source.describeContents()
            + "；目标=" + target.describeContents();
    }
}
