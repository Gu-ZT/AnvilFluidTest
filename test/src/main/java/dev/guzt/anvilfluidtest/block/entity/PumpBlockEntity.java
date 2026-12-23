package dev.guzt.anvilfluidtest.block.entity;

import dev.guzt.anvilfluid.api.FluidNetworkManager;
import dev.guzt.anvilfluidtest.block.PumpBlock;
import dev.guzt.anvilfluidtest.init.TestBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

/**
 * 实验红石泵方块实体。
 */
public final class PumpBlockEntity extends BlockEntity {
    /**
     * 创建泵方块实体。
     *
     * @param pos 方块位置
     * @param state 方块状态
     */
    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(TestBlockEntities.PUMP.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel serverLevel) {
            this.updateNetwork(serverLevel);
        }
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel serverLevel) {
            FluidNetworkManager.INSTANCE.unregisterPump(serverLevel, this.getBlockPos());
        }
        super.setRemoved();
    }

    /**
     * 更新泵在流体管网中的状态。
     *
     * @param level 当前世界
     * @param pos 方块位置
     * @param state 方块状态
     * @param entity 泵方块实体
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, PumpBlockEntity entity) {
        if (level instanceof ServerLevel serverLevel) {
            entity.updateNetwork(serverLevel);
        }
    }

    private void updateNetwork(ServerLevel level) {
        BlockState state = this.getBlockState();
        Direction direction = state.getValue(PumpBlock.FACING);
        boolean active = state.getValue(PumpBlock.POWERED);
        FluidNetworkManager.INSTANCE.updatePump(level, this.getBlockPos(), direction, active);
    }
}
