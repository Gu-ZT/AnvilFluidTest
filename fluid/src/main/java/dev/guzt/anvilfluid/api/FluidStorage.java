package dev.guzt.anvilfluid.api;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.List;

/**
 * 支持多种流体并按总容量限制存量的实验储罐存储器。
 */
public final class FluidStorage {
    private static final Codec<List<FluidStack>> FLUIDS_CODEC = FluidStack.OPTIONAL_CODEC.listOf();

    private final int capacity;
    private final Runnable changeListener;
    private final List<FluidStack> fluids = new ArrayList<>();

    /**
     * 创建储罐存储器。
     *
     * @param capacity 储罐容量，单位为毫桶
     */
    public FluidStorage(int capacity) {
        this(capacity, () -> {
        });
    }

    /**
     * 创建带变化回调的储罐存储器。
     *
     * @param capacity 储罐容量，单位为毫桶
     * @param changeListener 存量发生变化时调用的回调
     */
    public FluidStorage(int capacity, Runnable changeListener) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Fluid storage capacity must be positive");
        }
        if (changeListener == null) {
            throw new IllegalArgumentException("Fluid storage change listener must not be null");
        }
        this.capacity = capacity;
        this.changeListener = changeListener;
    }

    /**
     * 返回储罐容量。
     *
     * @return 储罐容量
     */
    public int capacity() {
        return this.capacity;
    }

    /**
     * 返回当前总存量。
     *
     * @return 当前总存量
     */
    public int totalAmount() {
        int amount = 0;
        for (FluidStack fluid : this.fluids) {
            amount += fluid.getAmount();
        }
        return amount;
    }

    /**
     * 返回当前剩余容量。
     *
     * @return 剩余容量
     */
    public int freeCapacity() {
        return Math.max(0, this.capacity - this.totalAmount());
    }

    /**
     * 返回存储流体的副本列表。
     *
     * @return 流体副本列表
     */
    public List<FluidStack> fluids() {
        List<FluidStack> copies = new ArrayList<>();
        for (FluidStack fluid : this.fluids) {
            copies.add(fluid.copy());
        }
        return List.copyOf(copies);
    }

    /**
     * 返回按密度排序的储罐层。
     *
     * @return 从底部到顶部排列的储罐层
     */
    public List<FluidLayer> layers() {
        return FluidLayering.createLayers(this.fluids, this.capacity);
    }

    /**
     * 向储罐插入流体。
     *
     * @param fluid 待插入流体
     * @return 实际插入的毫桶数量
     */
    public int insert(FluidStack fluid) {
        if (fluid == null || fluid.isEmpty()) {
            return 0;
        }
        int amount = Math.min(fluid.getAmount(), this.freeCapacity());
        if (amount <= 0) {
            return 0;
        }
        int index = this.find(fluid);
        if (index < 0) {
            this.fluids.add(fluid.copyWithAmount(amount));
        } else {
            this.fluids.get(index).grow(amount);
        }
        this.changeListener.run();
        return amount;
    }

    /**
     * 从储罐提取指定流体。
     *
     * @param fluid 目标流体
     * @param amount 最大提取量
     * @return 实际提取的流体堆
     */
    public FluidStack extract(Fluid fluid, int amount) {
        if (fluid == null || amount <= 0) {
            return FluidStack.EMPTY;
        }
        int index = this.find(fluid);
        if (index < 0) {
            return FluidStack.EMPTY;
        }
        FluidStack stored = this.fluids.get(index);
        int extracted = Math.min(amount, stored.getAmount());
        FluidStack result = stored.copyWithAmount(extracted);
        stored.shrink(extracted);
        if (stored.isEmpty()) {
            this.fluids.remove(index);
        }
        this.changeListener.run();
        return result;
    }

    /**
     * 从储罐提取与目标堆具有相同流体和组件的流体。
     *
     * @param target 目标流体堆
     * @param amount 最大提取量
     * @return 实际提取的流体堆
     */
    public FluidStack extract(FluidStack target, int amount) {
        if (target == null || target.isEmpty() || amount <= 0) {
            return FluidStack.EMPTY;
        }
        int index = this.find(target);
        if (index < 0) {
            return FluidStack.EMPTY;
        }
        FluidStack stored = this.fluids.get(index);
        int extracted = Math.min(amount, stored.getAmount());
        FluidStack result = stored.copyWithAmount(extracted);
        stored.shrink(extracted);
        if (stored.isEmpty()) {
            this.fluids.remove(index);
        }
        this.changeListener.run();
        return result;
    }

    /**
     * 从储罐提取任意一种非空流体。
     *
     * @param amount 最大提取量
     * @return 实际提取的流体堆
     */
    public FluidStack extractAny(int amount) {
        if (amount <= 0 || this.fluids.isEmpty()) {
            return FluidStack.EMPTY;
        }
        FluidStack stored = this.fluids.get(0);
        return this.extract(stored.getFluid(), amount);
    }

    /**
     * 返回指定流体的存量。
     *
     * @param fluid 目标流体
     * @return 指定流体的存量
     */
    public int amountOf(Fluid fluid) {
        int index = this.find(fluid);
        if (index < 0) {
            return 0;
        }
        return this.fluids.get(index).getAmount();
    }

    /**
     * 将存量写入方块实体数据。
     *
     * @param output 方块实体数据输出
     */
    public void serialize(ValueOutput output) {
        output.store("Fluids", FLUIDS_CODEC, this.fluids());
    }

    /**
     * 从方块实体数据恢复存量。
     *
     * @param input 方块实体数据输入
     */
    public void deserialize(ValueInput input) {
        this.fluids.clear();
        input.read("Fluids", FLUIDS_CODEC).ifPresent(contents -> {
            for (FluidStack fluid : contents) {
                this.insertWithoutCallback(fluid);
            }
        });
        this.changeListener.run();
    }

    void restore(List<FluidStack> contents) {
        this.fluids.clear();
        for (FluidStack fluid : contents) {
            this.insertWithoutCallback(fluid);
        }
        this.changeListener.run();
    }

    private int find(FluidStack target) {
        for (int index = 0; index < this.fluids.size(); index++) {
            if (FluidStack.isSameFluidSameComponents(this.fluids.get(index), target)) {
                return index;
            }
        }
        return -1;
    }

    private int find(Fluid target) {
        for (int index = 0; index < this.fluids.size(); index++) {
            if (this.fluids.get(index).getFluid() == target) {
                return index;
            }
        }
        return -1;
    }

    private void insertWithoutCallback(FluidStack fluid) {
        if (fluid == null || fluid.isEmpty()) {
            return;
        }
        int amount = Math.min(fluid.getAmount(), this.freeCapacity());
        if (amount <= 0) {
            return;
        }
        int index = this.find(fluid);
        if (index < 0) {
            this.fluids.add(fluid.copyWithAmount(amount));
        } else {
            this.fluids.get(index).grow(amount);
        }
    }
}
