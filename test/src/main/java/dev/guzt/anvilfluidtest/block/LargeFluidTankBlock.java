package dev.guzt.anvilfluidtest.block;

import dev.guzt.anvilfluidtest.block.entity.LargeFluidTankBlockEntity;
import dev.guzt.anvilfluidtest.init.TestBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * 容量更高的实验大型储罐。
 */
public final class LargeFluidTankBlock extends FluidTankBlock {
    /**
     * 创建大型储罐方块。
     *
     * @param properties 方块属性
     */
    public LargeFluidTankBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeFluidTankBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    ) {
        if (level.isClientSide()) {
            return null;
        }
        return BaseEntityBlock.createTickerHelper(
            type,
            TestBlockEntities.LARGE_FLUID_TANK.get(),
            LargeFluidTankBlockEntity::serverTick
        );
    }
}


