package dev.guzt.anvilfluidtest.client;

import dev.guzt.anvilfluidtest.AnvilFluidTest;
import dev.guzt.anvilfluidtest.init.TestFluids;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;

/**
 * 注册测试气体的客户端流体模型。
 */
@EventBusSubscriber(modid = AnvilFluidTest.MOD_ID, value = Dist.CLIENT)
public final class TestClientEvents {
    private TestClientEvents() {
    }

    /**
     * 使用半透明水纹理为测试气体提供基础流体模型。
     *
     * @param event 流体模型注册事件
     */
    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(
            TestFluids.TEST_GAS,
            new FluidModel.Unbaked(
                translucentMaterial("block/water_still"),
                translucentMaterial("block/water_flow"),
                null,
                null
            )
        );
    }

    private static Material translucentMaterial(String path) {
        return new Material(Identifier.withDefaultNamespace(path), true);
    }
}

