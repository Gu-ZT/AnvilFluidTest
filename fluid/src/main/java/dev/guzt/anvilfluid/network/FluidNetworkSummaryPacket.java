package dev.guzt.anvilfluid.network;

import dev.anvilcraft.lib.v2.network.packet.IClientboundPacket;
import dev.anvilcraft.lib.v2.network.packet.IPacket;
import dev.guzt.anvilfluid.api.FluidClientState;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

/**
 * 向客户端同步流体管网诊断摘要。
 */
public final class FluidNetworkSummaryPacket implements IClientboundPacket {
    /** 网络包标识符。 */
    public static final Type<FluidNetworkSummaryPacket> TYPE = IPacket.type(
        FluidNetworkPacketIds.id("network_summary")
    );

    /** 网络包编解码器。 */
    public static final StreamCodec<ByteBuf, FluidNetworkSummaryPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        FluidNetworkSummaryPacket::summary,
        FluidNetworkSummaryPacket::new
    );

    private final String summary;

    /**
     * 创建管网摘要网络包。
     *
     * @param summary 管网诊断摘要
     */
    public FluidNetworkSummaryPacket(String summary) {
        this.summary = summary;
    }

    /**
     * 返回管网诊断摘要。
     *
     * @return 管网诊断摘要
     */
    public String summary() {
        return this.summary;
    }

    /**
     * 返回网络包类型。
     *
     * @return 网络包类型
     */
    @Override
    public Type<FluidNetworkSummaryPacket> type() {
        return TYPE;
    }

    /**
     * 在客户端保存最新摘要。
     *
     * @param player 收到网络包的客户端玩家
     */
    @Override
    public void handleOnClient(Player player) {
        FluidClientState.update(this.summary);
    }
}
