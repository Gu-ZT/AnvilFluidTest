package dev.guzt.anvilfluidtest.init;

import dev.guzt.anvilfluidtest.AnvilFluidTest;
import dev.guzt.anvilfluidtest.block.entity.FluidTankBlockEntity;
import dev.guzt.anvilfluidtest.block.entity.LargeFluidTankBlockEntity;
import dev.guzt.anvilfluidtest.block.entity.PipeBlockEntity;
import dev.guzt.anvilfluidtest.block.entity.PumpBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 注册管网测试方块实体。
 */
public final class TestBlockEntities {
    /** 方块实体类型注册器。 */
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(
        Registries.BLOCK_ENTITY_TYPE,
        AnvilFluidTest.MOD_ID
    );

    /** 小型储罐方块实体类型。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTankBlockEntity>> FLUID_TANK =
        BLOCK_ENTITIES.register("fluid_tank", () -> new BlockEntityType<>(
            FluidTankBlockEntity::new,
            TestBlocks.FLUID_TANK.get()
        ));

    /** 大型储罐方块实体类型。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeFluidTankBlockEntity>> LARGE_FLUID_TANK =
        BLOCK_ENTITIES.register("large_fluid_tank", () -> new BlockEntityType<>(
            LargeFluidTankBlockEntity::new,
            TestBlocks.LARGE_FLUID_TANK.get()
        ));

    /** 管道方块实体类型。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeBlockEntity>> PIPE =
        BLOCK_ENTITIES.register("pipe", () -> new BlockEntityType<>(
            PipeBlockEntity::new,
            TestBlocks.PIPE.get()
        ));

    /** 泵方块实体类型。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBlockEntity>> PUMP =
        BLOCK_ENTITIES.register("pump", () -> new BlockEntityType<>(
            PumpBlockEntity::new,
            TestBlocks.PUMP.get()
        ));

    private TestBlockEntities() {
    }

    /**
     * 将方块实体注册器绑定到模组事件总线。
     *
     * @param modEventBus NeoForge 模组事件总线
     */
    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
