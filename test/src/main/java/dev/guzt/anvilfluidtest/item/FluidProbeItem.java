package dev.guzt.anvilfluidtest.item;

import dev.guzt.anvilfluid.api.FluidClientState;
import dev.guzt.anvilfluidtest.client.FluidProbeClient;
import net.minecraft.network.chat.Component;
import dev.anvilcraft.lib.v2.util.DistExecutor;
import net.neoforged.api.distmarker.Dist;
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
            DistExecutor.run(Dist.CLIENT, () -> () -> FluidProbeClient.requestSummary(player));
        }
        return InteractionResult.SUCCESS;
    }
}


