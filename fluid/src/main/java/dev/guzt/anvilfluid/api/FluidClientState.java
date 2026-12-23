package dev.guzt.anvilfluid.api;

/**
 * 保存客户端最近一次收到的管网摘要。
 */
public final class FluidClientState {
    private static volatile String summary = "没有收到流体管网摘要";

    private FluidClientState() {
    }

    /**
     * 更新客户端摘要。
     *
     * @param value 新摘要
     */
    public static void update(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        summary = value;
    }

    /**
     * 返回客户端最近一次收到的摘要。
     *
     * @return 最近一次摘要
     */
    public static String summary() {
        return summary;
    }
}
