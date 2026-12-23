package dev.guzt.anvilfluidtest.block.entity;

import dev.guzt.anvilfluidtest.init.TestBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 实验大型储罐方块实体。
 */
public final class LargeFluidTankBlockEntity extends FluidTankBlockEntity {
    /** 大型储罐容量，单位为毫桶。 */
    public static final int CAPACITY = 32000;

    /**
     * 创建大型储罐方块实体。
     *
     * @param pos 方块位置
     * @param state 方块状态
     */
    public LargeFluidTankBlockEntity(BlockPos pos, BlockState state) {
        super(TestBlockEntities.LARGE_FLUID_TANK.get(), pos, state, CAPACITY);
    }

    /**
     * 执行大型储罐服务端刻逻辑。
     *
     * @param level 当前世界
     * @param pos 方块位置
     * @param state 方块状态
     * @param entity 大型储罐方块实体
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, LargeFluidTankBlockEntity entity) {
        if (!level.isClientSide()) {
            entity.setChanged();
        }
    }
}


