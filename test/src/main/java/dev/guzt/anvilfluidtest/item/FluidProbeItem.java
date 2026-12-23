package dev.guzt.anvilfluidtest.item;

import dev.anvilcraft.lib.v2.rpc.RPC;
import dev.anvilcraft.lib.v2.rpc.RpcTarget;
import dev.guzt.anvilfluid.api.FluidClientState;
import dev.guzt.anvilfluid.rpc.FluidDiagnosticsRpc;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 通过 AnvilLib RPC 查询流体管网摘要的测试物品。
 */
public final class FluidProbeItem extends Item {
    /**
     * 创建管网诊断物品。
     *
     * @param properties 物品属性
     */
    public FluidProbeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            player.sendSystemMessage(Component.literal(FluidClientState.summary()));
            RPC.invoke(RpcTarget.server(), FluidDiagnosticsRpc::networkSummary)
                .thenAccept(summary -> Minecraft.getInstance().execute(() ->
                    player.sendSystemMessage(Component.literal("RPC: " + summary))
                ));
        }
        return InteractionResult.SUCCESS;
    }
}


