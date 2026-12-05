package blocamlimb.modernui.client.vanilla;

/**
 * 平滑滚动配置（对齐 Minecraft-Smooth-Scrolling 的分面口径）。
 *
 * <p>每个面有两个参数：{@code smoothness}（0..100，0=关闭缓动，越大越慢；100=不再滚动）
 * 与 {@code amount}（每次滚轮的像素量，0=自动）。字段由配置页回灌。</p>
 */
public final class SmoothScrollConfig {

    private SmoothScrollConfig() {}

    /** 总开关。 */
    public static volatile boolean enabled = true;

    /** 原版可滚动列表（{@code GuiSlot}）：缓动强度 0..100。 */
    public static volatile int listSmoothness = 50;
    /** 原版可滚动列表每次滚轮像素量，0=自动（默认 40px，可在配置页微调）。 */
    public static volatile int listAmount = 40;

    /** 聊天栏：缓动强度 0..100。 */
    public static volatile int chatSmoothness = 50;
    /** 聊天栏每次滚轮像素量，0=自动。 */
    public static volatile int chatAmount = 0;
    /** 聊天栏打开时的滑入平滑 0..100（0=关闭，越大越慢）。 */
    public static volatile int chatOpenSmoothness = 50;

    /** 创造模式物品栏：缓动强度 0..100。 */
    public static volatile int creativeSmoothness = 50;
    /** 创造模式物品栏每次滚轮像素量。 */
    public static volatile int creativeAmount = 30;

    /** 文本框：缓动强度 0..100。 */
    public static volatile int textSmoothness = 50;
    /** 文本框每次滚轮像素量。 */
    public static volatile int textAmount = 100;

    /** 快捷栏：缓动强度 0..100。 */
    public static volatile int hotbarSmoothness = 20;
    /** 快捷栏跨过首尾时是否环绕。 */
    public static volatile boolean hotbarRollover = true;
    /** 选择框固定在中间、快捷栏整体滚动。 */
    public static volatile boolean hotbarStaticSelector = false;

    /** 0..100 的百分比转 0..1 保留比例。 */
    public static double smoothness(int percent) {
        int clamped = percent < 0 ? 0 : (percent > 100 ? 100 : percent);
        return clamped / 100.0D;
    }

    /** 连续滚轮事件的加速窗口：超过这个间隔就回到 1x。 */
    public static final long WHEEL_BURST_WINDOW_MS = 300L;

    /**
     * 分级加速倍率。第一格永远是 1x；连续快速滚动时逐级提升，
     * 让“越滚越快”有明确、可感知的档位，而不是只差几个像素。
     */
    private static final float[] WHEEL_TIERS = { 1.0F, 1.6F, 2.4F, 3.6F, 5.2F, 7.5F, 10.0F };

    /** 更新连续滚轮计数；超过窗口后从 1 重新开始。 */
    public static float updateWheelBurst(float current, long elapsedMs) {
        float base = elapsedMs > WHEEL_BURST_WINDOW_MS ? 0.0F : current;
        return Math.min(7.0F, base + 1.0F);
    }

    /**
     * 计算本次滚轮事件的加速倍率。
     *
     * @param burst       连续滚轮计数（1 表示单次慢速滚动）
     * @param wheelDelta  原始滚轮增量（通常是 ±120，高分辨率滚轮可能更大）
     */
    public static float wheelAcceleration(float burst, int wheelDelta) {
        int tier = Math.min(WHEEL_TIERS.length - 1, Math.max(0, (int) Math.ceil(burst) - 1));
        float acceleration = WHEEL_TIERS[tier];
        float magnitude = Math.abs(wheelDelta) / 120.0F;
        if (magnitude > 1.0F) {
            acceleration *= Math.min(2.0F, magnitude);
        }
        return acceleration;
    }
}
