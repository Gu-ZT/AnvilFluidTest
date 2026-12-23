package dev.guzt.anvilfluidtest.block.entity;

import dev.guzt.anvilfluid.api.FluidNetworkManager;
import dev.guzt.anvilfluidtest.init.TestBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

/**
 * 实验管道方块实体，用于登记管网拓扑。
 */
public final class PipeBlockEntity extends BlockEntity {
    /**
     * 创建管道方块实体。
     *
     * @param pos 方块位置
     * @param state 方块状态
     */
    public PipeBlockEntity(BlockPos pos, BlockState state) {
        super(TestBlockEntities.PIPE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel serverLevel) {
            FluidNetworkManager.INSTANCE.registerPipe(serverLevel, this.getBlockPos());
        }
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel serverLevel) {
            FluidNetworkManager.INSTANCE.unregisterPipe(serverLevel, this.getBlockPos());
        }
        super.setRemoved();
    }
}
