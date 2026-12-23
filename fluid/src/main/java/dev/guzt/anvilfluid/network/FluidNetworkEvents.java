package dev.guzt.anvilfluid.network;

import dev.anvilcraft.lib.v2.network.register.NetworkRegistrar;
import dev.guzt.anvilfluid.AnvilFluid;
import dev.guzt.anvilfluid.api.FluidNetworkManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 注册流体库网络包并驱动管网服务端更新。
 */
@EventBusSubscriber(modid = AnvilFluid.MOD_ID)
public final class FluidNetworkEvents {
    private static final String NETWORK_VERSION = "1";

    private FluidNetworkEvents() {
    }

    /**
     * 注册流体库使用的 AnvilLib 网络包。
     *
     * @param event NeoForge 网络包注册事件
     */
    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(NETWORK_VERSION);
        NetworkRegistrar.register(registrar, AnvilFluid.MOD_ID);
    }

    /**
     * 驱动服务端管网并定期同步诊断摘要。
     *
     * @param event 服务端刻事件
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        FluidNetworkManager.INSTANCE.tick(event.getServer());
        if (event.getServer().getTickCount() % 20 == 0) {
            PacketDistributor.sendToAllPlayers(new FluidNetworkSummaryPacket(FluidNetworkManager.INSTANCE.summary()));
        }
    }

    /**
     * 清理服务端关闭时的网络缓存。
     *
     * @param event 服务端停止事件
     */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        FluidNetworkManager.INSTANCE.clear();
    }
}
