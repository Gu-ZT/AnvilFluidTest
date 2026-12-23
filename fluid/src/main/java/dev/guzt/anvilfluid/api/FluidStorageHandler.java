package dev.guzt.anvilfluid.api;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;

/**
 * 将 {@link FluidStorage} 适配为 NeoForge 26.4 的流体传输能力。
 *
 * <p>NeoForge 26.4 使用 {@link ResourceHandler} 和事务上下文替代旧版
 * {@code IFluidHandler}。该适配器将每种已存储流体映射为一个虚拟索引，
 * 插入和提取仍然由底层 {@link FluidStorage} 负责，并继续遵循总容量限制和密度分层规则。</p>
 */
public final class FluidStorageHandler extends SnapshotJournal<List<FluidStack>>
    implements ResourceHandler<FluidResource> {
    private final FluidStorage storage;

    /**
     * 创建流体传输能力适配器。
     *
     * @param storage 要适配的流体存储器
     */
    public FluidStorageHandler(FluidStorage storage) {
        if (storage == null) {
            throw new IllegalArgumentException("Fluid storage must not be null");
        }
        this.storage = storage;
    }

    /**
     * 返回适配器绑定的流体存储器。
     *
     * @return 流体存储器
     */
    public FluidStorage storage() {
        return this.storage;
    }

    /**
     * 返回当前虚拟流体索引数量。
     *
     * @return 至少为一个的虚拟索引数量
     */
    @Override
    public int size() {
        return Math.max(1, this.storage.fluids().size());
    }

    /**
     * 返回指定索引的流体资源。
     *
     * @param index 虚拟流体索引
     * @return 对应资源；索引无效时返回空资源
     */
    @Override
    public FluidResource getResource(int index) {
        FluidStack fluid = this.fluidAt(index);
        if (fluid.isEmpty()) {
            return FluidResource.EMPTY;
        }
        return FluidResource.of(fluid);
    }

    /**
     * 返回指定索引的流体存量。
     *
     * @param index 虚拟流体索引
     * @return 流体存量
     */
    @Override
    public long getAmountAsLong(int index) {
        return this.fluidAt(index).getAmount();
    }

    /**
     * 返回指定索引的总容量提示。
     *
     * @param index 虚拟流体索引
     * @param resource 查询容量的流体资源
     * @return 总容量；索引无效时返回零
     */
    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        if (index < 0 || index >= this.size()) {
            return 0;
        }
        return this.storage.capacity();
    }

    /**
     * 判断指定索引是否允许存储目标资源。
     *
     * @param index 虚拟流体索引
     * @param resource 目标流体资源
     * @return 索引有效且资源非空时返回 {@code true}
     */
    @Override
    public boolean isValid(int index, FluidResource resource) {
        return index >= 0 && index < this.size() && resource != null && !resource.isEmpty();
    }

    /**
     * 在指定索引插入流体。
     *
     * @param index 虚拟流体索引
     * @param resource 待插入的流体资源
     * @param amount 最大插入量
     * @param transaction 当前传输事务
     * @return 实际插入量
     */
    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || !this.isValid(index, resource)) {
            return 0;
        }
        this.updateSnapshots(transaction);
        return this.storage.insert(resource.toStack(amount));
    }

    /**
     * 从指定索引提取流体。
     *
     * @param index 虚拟流体索引
     * @param resource 目标流体资源
     * @param amount 最大提取量
     * @param transaction 当前传输事务
     * @return 实际提取量
     */
    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || !this.isValid(index, resource)) {
            return 0;
        }
        FluidStack stored = this.fluidAt(index);
        if (stored.isEmpty() || !resource.matches(stored)) {
            return 0;
        }
        this.updateSnapshots(transaction);
        return this.storage.extract(stored, amount).getAmount();
    }

    @Override
    protected List<FluidStack> createSnapshot() {
        return this.storage.fluids();
    }

    @Override
    protected void revertToSnapshot(List<FluidStack> snapshot) {
        this.storage.restore(snapshot);
    }

    private FluidStack fluidAt(int index) {
        List<FluidStack> fluids = FluidLayering.sortByDensity(this.storage.fluids());
        if (index < 0 || index >= fluids.size()) {
            return FluidStack.EMPTY;
        }
        return fluids.get(index);
    }
}
