package dev.guzt.anvilfluidtest.command;

import com.mojang.logging.LogUtils;
import dev.guzt.anvilfluid.api.FluidNetworkManager;
import dev.guzt.anvilfluidtest.AnvilFluidTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 执行并汇总流体管网命令测试。
 */
@EventBusSubscriber(modid = AnvilFluidTest.MOD_ID)
public final class FluidCommandTestRunner {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int VERIFICATION_DELAY_TICKS = 20;
    private static final FluidCommandTestRunner INSTANCE = new FluidCommandTestRunner();

    private final Map<MinecraftServer, FluidCommandTestFixture> fixtures = new IdentityHashMap<>();
    private final Map<MinecraftServer, FluidCommandTestRun> pendingRuns = new IdentityHashMap<>();

    private FluidCommandTestRunner() {
    }

    /**
     * 创建测试结构并填充测试流体。
     *
     * @param source 命令来源
     * @return 命令结果
     */
    public static int setup(CommandSourceStack source) {
        return INSTANCE.prepare(source);
    }

    /**
     * 检查上一次创建的测试结构。
     *
     * @param source 命令来源
     * @return 命令结果
     */
    public static int verify(CommandSourceStack source) {
        return INSTANCE.verifyFixture(source);
    }

    /**
     * 创建测试结构并在服务端刻中完成异步检查。
     *
     * @param source 命令来源
     * @return 命令结果
     */
    public static int run(CommandSourceStack source) {
        int result = INSTANCE.prepare(source);
        if (result == 0) {
            return result;
        }
        MinecraftServer server = source.getServer();
        FluidCommandTestFixture fixture = INSTANCE.fixtures.get(server);
        INSTANCE.pendingRuns.put(
            server,
            new FluidCommandTestRun(fixture, source, VERIFICATION_DELAY_TICKS)
        );
        source.sendSuccess(
            () -> Component.literal("流体管网命令测试已启动，将在 " + VERIFICATION_DELAY_TICKS + " 个服务端刻后检查。"),
            false
        );
        LOGGER.info("FLUID_COMMAND_TEST: START，等待 {} 个服务端刻。", VERIFICATION_DELAY_TICKS);
        return 1;
    }

    /**
     * 在服务端刻事件中推进待执行的命令测试。
     *
     * @param event 服务端刻事件
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        INSTANCE.tick(event.getServer());
    }

    /**
     * 清理服务端关闭时的测试状态。
     *
     * @param event 服务端停止事件
     */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        INSTANCE.fixtures.remove(event.getServer());
        INSTANCE.pendingRuns.remove(event.getServer());
    }

    private int prepare(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        try {
            ServerLevel level = source.getLevel();
            BlockPos origin = BlockPos.containing(source.getPosition()).offset(2, -1, 2);
            FluidCommandTestFixture fixture = new FluidCommandTestFixture(level, origin);
            fixture.install();
            this.fixtures.put(server, fixture);
            this.pendingRuns.remove(server);
            source.sendSuccess(
                () -> Component.literal("流体管网命令测试结构已创建：" + origin),
                false
            );
            LOGGER.info("FLUID_COMMAND_TEST: SETUP，origin={}，{}", origin, FluidNetworkManager.INSTANCE.summary());
            return 1;
        } catch (RuntimeException exception) {
            this.reportFailure(source, "准备流体管网命令测试失败：" + exception.getMessage());
            return 0;
        }
    }

    private int verifyFixture(CommandSourceStack source) {
        FluidCommandTestFixture fixture = this.fixtures.get(source.getServer());
        if (fixture == null) {
            this.reportFailure(source, "没有可检查的流体管网测试结构，请先执行 /anvilfluidtest network setup。" );
            return 0;
        }
        return this.reportVerification(source, fixture.verify());
    }

    private void tick(MinecraftServer server) {
        FluidCommandTestRun run = this.pendingRuns.get(server);
        if (run == null || !run.tick()) {
            return;
        }
        this.pendingRuns.remove(server);
        this.reportVerification(run.source(), run.fixture().verify());
    }

    private int reportVerification(CommandSourceStack source, FluidCommandTestVerification verification) {
        if (verification.passed()) {
            source.sendSuccess(() -> Component.literal("FLUID_COMMAND_TEST: PASS " + verification.message()), false);
            LOGGER.info("FLUID_COMMAND_TEST: PASS {}", verification.message());
            return 1;
        }
        this.reportFailure(source, verification.message());
        return 0;
    }

    private void reportFailure(CommandSourceStack source, String message) {
        source.sendFailure(Component.literal("FLUID_COMMAND_TEST: FAIL " + message));
        LOGGER.error("FLUID_COMMAND_TEST: FAIL {}", message);
    }
}
