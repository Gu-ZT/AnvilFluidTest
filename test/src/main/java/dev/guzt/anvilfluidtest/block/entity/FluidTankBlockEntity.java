package dev.guzt.anvilfluidtest.block.entity;

import dev.guzt.anvilfluid.api.FluidEndpoint;
import dev.guzt.anvilfluid.api.FluidNetworkManager;
import dev.guzt.anvilfluid.api.FluidStorage;
import dev.guzt.anvilfluid.api.FluidStorageHandler;
import dev.guzt.anvilfluidtest.init.TestBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.server.level.ServerLevel;

/**
 * 实验小型储罐方块实体，也是管网中的流体端点。
 */
public class FluidTankBlockEntity extends BlockEntity implements FluidEndpoint {
    /** 小型储罐容量，单位为毫桶。 */
    public static final int CAPACITY = 8000;
    private final FluidStorage storage;
    private final FluidStorageHandler fluidHandler;

    /**
     * 创建小型储罐方块实体。
     *
     * @param pos 方块位置
     * @param state 方块状态
     */
    public FluidTankBlockEntity(BlockPos pos, BlockState state) {
        this(TestBlockEntities.FLUID_TANK.get(), pos, state, CAPACITY);
    }

    /**
     * 创建指定类型和容量的储罐方块实体。
     *
     * @param type 方块实体类型
     * @param pos 方块位置
     * @param state 方块状态
     * @param capacity 储罐容量
     */
    protected FluidTankBlockEntity(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state,
        int capacity
    ) {
        super(type, pos, state);
        this.storage = new FluidStorage(capacity, this::onStorageChanged);
        this.fluidHandler = new FluidStorageHandler(this.storage);
    }

    /**
     * 返回储罐容量。
     *
     * @return 储罐容量
     */
    public int capacity() {
        return this.storage.capacity();
    }

    /**
     * 返回流体存储器。
     *
     * @return 流体存储器
     */
    @Override
    public FluidStorage storage() {
        return this.storage;
    }

    /**
     * 返回标准 NeoForge 流体能力适配器。
     *
     * @return 流体能力适配器
     */
    public FluidStorageHandler fluidHandler() {
        return this.fluidHandler;
    }

    /**
     * 返回方块实体位置。
     *
     * @return 方块实体位置
     */
    @Override
    public BlockPos position() {
        return this.getBlockPos();
    }

    /**
     * 向储罐插入一个测试流体堆。
     *
     * @param fluid 待插入流体堆
     * @return 插入了至少一个毫桶时返回 {@code true}
     */
    public boolean insert(FluidStack fluid) {
        return this.storage.insert(fluid) > 0;
    }

    /**
     * 返回用于调试界面的存量摘要。
     *
     * @return 存量摘要
     */
    public String describeContents() {
        if (this.storage.fluids().isEmpty()) {
            return "empty, capacity=" + this.capacity() + "mB";
        }
        StringBuilder result = new StringBuilder();
        for (FluidStack fluid : this.storage.fluids()) {
            if (result.length() > 0) {
                result.append(", ");
            }
            result.append(BuiltInRegistries.FLUID.getKey(fluid.getFluid()));
            result.append('=').append(fluid.getAmount()).append("mB");
        }
        return result + ", capacity=" + this.capacity() + "mB";
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel serverLevel) {
            FluidNetworkManager.INSTANCE.registerEndpoint(serverLevel, this);
        }
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel serverLevel) {
            FluidNetworkManager.INSTANCE.unregisterEndpoint(serverLevel, this.getBlockPos());
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.storage.serialize(output);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storage.deserialize(input);
    }

    /**
     * 执行储罐服务端刻逻辑。
     *
     * @param level 当前世界
     * @param pos 方块位置
     * @param state 方块状态
     * @param entity 储罐方块实体
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidTankBlockEntity entity) {
        if (!level.isClientSide()) {
            entity.setChanged();
        }
    }

    private void onStorageChanged() {
        this.setChanged();
    }
}
