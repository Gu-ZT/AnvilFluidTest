package dev.guzt.anvilfluidtest.init;

import dev.guzt.anvilfluidtest.AnvilFluidTest;
import dev.guzt.anvilfluidtest.block.FluidTankBlock;
import dev.guzt.anvilfluidtest.block.LargeFluidTankBlock;
import dev.guzt.anvilfluidtest.block.PipeBlock;
import dev.guzt.anvilfluidtest.block.PumpBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 注册流体管网测试方块。
 */
public final class TestBlocks {
    /** 方块注册器。 */
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, AnvilFluidTest.MOD_ID);

    /** 小型储罐。 */
    public static final DeferredHolder<Block, FluidTankBlock> FLUID_TANK = BLOCKS.register(
        "fluid_tank",
        () -> new FluidTankBlock(metalProperties("fluid_tank"))
    );

    /** 大型储罐。 */
    public static final DeferredHolder<Block, LargeFluidTankBlock> LARGE_FLUID_TANK = BLOCKS.register(
        "large_fluid_tank",
        () -> new LargeFluidTankBlock(metalProperties("large_fluid_tank"))
    );

    /** 流体管道。 */
    public static final DeferredHolder<Block, PipeBlock> PIPE = BLOCKS.register(
        "pipe",
        () -> new PipeBlock(metalProperties("pipe").noOcclusion())
    );

    /** 红石泵。 */
    public static final DeferredHolder<Block, PumpBlock> PUMP = BLOCKS.register(
        "pump",
        () -> new PumpBlock(metalProperties("pump").noOcclusion())
    );

    private TestBlocks() {
    }

    /**
     * 将方块注册器绑定到模组事件总线。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private static BlockBehaviour.Properties metalProperties(String name) {
        ResourceKey<Block> key = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(AnvilFluidTest.MOD_ID, name)
        );
        return BlockBehaviour.Properties.of().setId(key).strength(2.0F);
    }
}
