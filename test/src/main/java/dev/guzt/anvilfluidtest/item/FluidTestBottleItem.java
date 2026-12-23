package dev.guzt.anvilfluidtest.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.function.Supplier;

/**
 * 向测试储罐注入 1000 毫桶流体的测试物品。
 */
public final class FluidTestBottleItem extends Item {
    private final Supplier<? extends Fluid> fluid;

    /**
     * 创建流体测试瓶。
     *
     * @param properties 物品属性，必须包含注册标识符
     * @param fluid 测试瓶提供的流体
     */
    public FluidTestBottleItem(Properties properties, Fluid fluid) {
        this(properties, () -> fluid);
    }

    /**
     * 创建延迟解析流体的测试瓶。
     *
     * @param properties 物品属性，必须包含注册标识符
     * @param fluid 测试瓶提供的流体供应器
     */
    public FluidTestBottleItem(Properties properties, Supplier<? extends Fluid> fluid) {
        super(properties.stacksTo(16));
        this.fluid = fluid;
    }

    /**
     * 创建一次注入用的流体堆。
     *
     * @return 1000 毫桶流体堆
     */
    public FluidStack createFluidStack() {
        return new FluidStack(this.fluid.get(), 1000);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos())
            instanceof dev.guzt.anvilfluidtest.block.entity.FluidTankBlockEntity tank)) {
            return InteractionResult.PASS;
        }
        if (!context.getLevel().isClientSide() && tank.insert(this.createFluidStack())) {
            ItemStack stack = context.getItemInHand();
            if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
