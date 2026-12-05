package blocamlimb.modernui.config.ui.theme;

import blocamlimb.modernui.ui.reactive.ReadableSignal;
import blocamlimb.modernui.ui.scene.form.FormTheme;
import blocamlimb.modernui.ui.scene.form.FormThemes;
import blocamlimb.modernui.ui.scene.paint.SceneChromeTokens;
import blocamlimb.modernui.ui.scene.runtime.SceneRuntime;
import blocamlimb.modernui.ui.scene.theme.SceneSurfaceStyle;
import blocamlimb.modernui.ui.scene.theme.SceneTheme;

/**
 * Config page theme values and helpers.
 *
 * <p>The config screen uses a solid Material 3 palette. Form widgets resolve their colors
 * through {@link FormThemes}; no glass/backdrop variant is exposed here.</p>
 */
public final class ConfigTheme {

    /** 字段卡片间距 */
    public static int FIELD_GAP = SceneChromeTokens.GAP_MD;
    /** 输入框行高（Material 3 dense text field） */
    public static int INPUT_HEIGHT = 44;
    /** 按钮高度（Material 3 common button） */
    public static int BUTTON_HEIGHT = 40;
    /** 按钮宽度 */
    public static int BUTTON_WIDTH = 108;

    /** Opaque black fallback; the screen makes this transparent while a world is loaded. */
    public static final int ROOT_BG = 0xFF000000;
    /** Material 3 dark baseline surface. */
    public static final int SURFACE = 0xFF141218;
    public static final int SURFACE_LOWEST = 0xFF0F0D13;
    public static final int SURFACE_LOW = 0xFF1D1B20;
    public static final int SURFACE_CONTAINER = 0xFF211F26;
    public static final int SURFACE_CONTAINER_LOW = SURFACE_LOW;
    public static final int SURFACE_CONTAINER_HIGH = 0xFF2B2930;
    public static final int SURFACE_CONTAINER_HIGHEST = 0xFF36343B;

    /** Page viewport and tonal containers. */
    public static final int VIEWPORT_BG = SURFACE;

    public static final int ON_SURFACE = 0xFFE6E0E9;
    public static final int ON_SURFACE_VARIANT = 0xFFCAC4D0;
    public static final int OUTLINE = 0xFF938F99;
    public static final int OUTLINE_VARIANT = 0xFF49454F;
    public static final int PRIMARY = 0xFFD0BCFF;
    public static final int ON_PRIMARY = 0xFF381E72;
    public static final int PRIMARY_CONTAINER = 0xFF4F378B;
    public static final int ON_PRIMARY_CONTAINER = 0xFFEADDFF;
    public static final int PRIMARY_INVERSE = 0xFF6750A4;
    public static final int SECONDARY = 0xFFCCC2DC;
    public static final int SECONDARY_CONTAINER = 0xFF4A4458;
    public static final int ON_SECONDARY_CONTAINER = 0xFFE8DEF8;
    public static final int TERTIARY = 0xFFEFB8C8;
    public static final int ERROR = 0xFFF2B8B5;
    public static final int ON_ERROR = 0xFF601410;
    public static final int ERROR_CONTAINER = 0xFF8C1D18;
    public static final int ON_ERROR_CONTAINER = 0xFFF9DEDC;

    /** 标题文本色 */
    public static final int TITLE_COLOR = ON_SURFACE;
    /** 正文文本色 */
    public static final int TEXT_COLOR = ON_SURFACE;
    /** 次要文本色（helper/副标题） */
    public static final int MUTED_COLOR = ON_SURFACE_VARIANT;
    /** 错误文本色 */
    public static final int ERROR_COLOR = ERROR;
    /** 正常态文本色 */
    public static final int OK_COLOR = 0xFFA8DAB5;
    /** 脏态文本色（primary） */
    public static final int DIRTY_COLOR = PRIMARY;
    /** 徽标底色 */
    public static final int READOUT_BG = SURFACE_CONTAINER_HIGH;

    /** 页面内容最大宽度。 */
    public static int PAGE_MAX_WIDTH = 1120;
    /** 单列内容最大宽度。 */
    public static int CONTENT_MAX_WIDTH = 860;
    /** 固定左侧 section navigation 宽度（Material 3 navigation rail）。 */
    public static int NAV_PANE_WIDTH = 80;

    /** 标题条固定高度（Material 3 top app bar）。 */
    public static int TITLE_BAR_HEIGHT = 56;
    /** 状态摘要条固定高度。 */
    public static int STATUS_HEIGHT = 32;
    /** 操作条固定高度。 */
    public static int ACTION_BAR_HEIGHT = 52;
    /** save 反馈独立行固定高度（与 STATUS_HEIGHT 同档，守 grow 求解器不早退） */
    public static int SAVE_FEEDBACK_HEIGHT = 24;
    /** 横向 Tab 导航段内边距（与 {@code SceneSegmented.SEGMENT_PADDING} 对齐，PAD_LG=10） */
    public static int NAV_TAB_PADDING = SceneChromeTokens.PAD_LG;
    /** 横向 Tab 段标签字号（Material 3 labelLarge）。 */
    public static int NAV_TAB_FONT_SIZE = 14;
    /** 根容器内边距（压缩后，原 20） */
    public static int ROOT_PADDING = 16;
    /** 根容器子节点间距。 */
    public static int ROOT_GAP = 12;
    /** 滚动容器内 viewport 与 scrollbar 列间距（M3，原 0） */
    public static int SCROLL_GAP = 3;
    /** Navigation rail item height. */
    public static int NAV_ITEM_HEIGHT = 56;
    /** Navigation rail icon size. */
    public static int NAV_ICON_SIZE = 24;
    /** Navigation rail padding. */
    public static int NAV_PADDING = 8;
    /** Navigation rail item gap. */
    public static int NAV_GAP = 4;
    /** Navigation rail item horizontal padding. */
    public static int NAV_ITEM_PADDING_H = 4;
    /** Navigation rail item vertical padding. */
    public static int NAV_ITEM_PADDING_V = 4;

    /** Material fast Motion。 */
    public static final int MOTION_FAST_MS = SceneChromeTokens.MOTION_FAST_MS;
    /** Material standard Motion。 */
    public static final int MOTION_STANDARD_MS = SceneChromeTokens.MOTION_STANDARD_MS;
    /** Material emphasized Motion。 */
    public static final int MOTION_EMPHASIZED_MS = SceneChromeTokens.MOTION_EMPHASIZED_MS;

    // ===== 字号梯度 token（S1，UI 像素）=====
    /** 页标题字号（titleBar 主标题） */
    public static int FONT_TITLE = 24;
    /** section 标题/导航字号（Material 3 titleMedium）。 */
    public static int FONT_SECTION = 16;
    /** 字段 label 字号（Material 3 bodyMedium）。 */
    public static int FONT_LABEL = 14;
    /** helper text 字号（Material 3 bodySmall）。 */
    public static int FONT_HELPER = 12;
    /** error text 字号。 */
    public static int FONT_ERROR = 12;
    /** 按钮文案字号（Material 3 labelLarge）。 */
    public static int FONT_BUTTON = 14;
    /** 徽标字号 */
    public static int FONT_BADGE = 12;
    /** titleBar 副标题 / navigation rail label 字号（Material 3 labelMedium）。 */
    public static int FONT_SUBTITLE = 12;
    /** slider 读数字号 */
    public static int FONT_READOUT = 14;

    /** 桥接 FormTheme 缓存实例：字段卡片相关通用 token 与 {@link FormTheme#defaultDark()} 对齐 */
    private static float sDensity = 1.0F;
    /** GUI-scale part of the density (1.0 = 100%). */
    private static float sBaseDensity = 1.0F;
    /**
     * Resolution adaptation: the current layout is authored for 2420x1668.
     * At that resolution the factor is exactly 1.0, so nothing changes there;
     * every other resolution scales all config dimensions proportionally.
     */
    private static float sContentScale = 1.0F;

    public static void setContentScale(float scale) {
        sContentScale = Math.max(0.5F, Math.min(3.0F, scale));
        applyDensity();
    }

    public static float contentScale() {
        return sContentScale;
    }

    /**
     * 桥接获取 uilib.form 通用主题 token，供 4 个 FieldRenderer 调
     * {@link blocamlimb.modernui.ui.scene.form.FormFieldShell#build} 时传入。
     *
     * <p>config.ui 是 uilib.form 的适配层，主题 token 仍由本类收口，经此方法转为
     * uilib.form 的 {@link FormTheme} 形态下沉给字段外壳。</p>
     *
     * <p><b>显式旧主题</b>：返回缓存的 {@link FormTheme#defaultDark()} 固定值，
     * <b>不感知主题切换</b>（语义自 G11 前保持原样，未随默认路径迁移而改写）；
     * 需要跟随主题的默认外观请用 {@link #asFormTheme(SceneRuntime)}。</p>
     *
     * @return 深色档 FormTheme 实例（缓存，恒同一对象）
     */
    public static FormTheme asFormTheme() {
        return FormTheme.defaultDark();
    }

    /**
     * 默认路径：把当前来源 {@code SceneTheme} 经 {@link FormThemes} 既有桥派生为
     * 配置页消费的 {@link FormTheme} 信号（G15/Theme 新增，全库默认液态玻璃外观）。
     *
     * <p>解析优先级与语义色/表面映射口径全部由 {@link FormThemes#resolve(SceneRuntime)}
     * 单点定义（页面局部主题 &gt; runtime 默认 &gt; 库默认液态玻璃档）；本方法零色板、
     * 零第二套解析，只是配置包内的消费入口收口。主题切换后信号自动重派生，不重建节点。</p>
     *
     * <p><b>构造期调用</b>：与 {@link FormThemes#resolve(SceneRuntime)} 同一纪律——必须在构建期
     * （{@code mount/show/forEach/portal} 的 builder 内）调用，此时 {@code Owner.current()}
     * 是来源作用域，局部/页面主题才能被捕获；无 Owner 时经 runtime 根作用域解析并安全回落库默认。
     * 与无参 {@link #asFormTheme()} 的显式旧路径并存、互不感知。</p>
     *
     * @param rt 目标 runtime，不可为 null（null 抛 {@link NullPointerException}，不静默降级）
     * @return 表单主题只读信号（恒非 null，其值恒非 null）
     */
    public static ReadableSignal<FormTheme> asFormTheme(SceneRuntime rt) {
        return FormThemes.resolve(rt);
    }

    /** Solid ModernUI/Material 3 dark theme for the flat config page. */
    public static SceneTheme modernDark() {
        return modernTheme();
    }
    private static SceneTheme modernTheme() {
        SceneTheme.Builder builder = SceneTheme.builder()
                .foreground(ON_SURFACE)
                .mutedForeground(ON_SURFACE_VARIANT)
                .disabledForeground(OUTLINE)
                .onAccentForeground(ON_PRIMARY)
                .accent(PRIMARY)
                .accentHover(PRIMARY_CONTAINER)
                .accentPressed(PRIMARY_INVERSE)
                .selectionBackground(PRIMARY_CONTAINER)
                .selectionForeground(ON_PRIMARY_CONTAINER)
                .borderDefault(OUTLINE)
                .borderFocus(PRIMARY)
                .borderDisabled(OUTLINE_VARIANT)
                .danger(ERROR)
                .errorText(ERROR)
                .warningText(TERTIARY)
                .warningSubtle(0xFF3B3220)
                .selectionTintAlpha(0xFF);
        for (SceneTheme.Role role : SceneTheme.Role.values()) {
            builder.surface(role, solidSurface(role));
        }
        return builder.build();
    }

    private static SceneSurfaceStyle solidSurface(SceneTheme.Role role) {
        switch (role) {
            case PANEL:
                return solid(SURFACE, SURFACE_LOW, SURFACE_LOWEST, OUTLINE_VARIANT, dp(12));
            case TOOLBAR:
                return solidNoBorder(SURFACE_CONTAINER, SURFACE_CONTAINER_HIGH, SURFACE_LOW);
            case INPUT:
                return solid(SURFACE_CONTAINER_HIGHEST, SURFACE_CONTAINER_HIGH, SURFACE_CONTAINER,
                        OUTLINE_VARIANT, dp(4));
            case GROUP:
                return solid(SURFACE_CONTAINER_LOW, SURFACE_CONTAINER, SURFACE, OUTLINE_VARIANT, dp(12));
            case OVERLAY:
                return solid(SURFACE_CONTAINER_HIGH, SURFACE_CONTAINER_HIGHEST, SURFACE_CONTAINER,
                        OUTLINE, dp(28));
            case INDICATOR:
                return indicatorSolid();
            case BUTTON_STANDARD:
                return solidFilled(SECONDARY_CONTAINER, 0xFF5B5368, 0xFF3E384B, ON_SECONDARY_CONTAINER, dp(20));
            case BUTTON_PRIMARY:
                return solidFilled(PRIMARY, 0xFFE0D0FF, 0xFFBFA6F5, ON_PRIMARY, dp(20));
            case BUTTON_DANGER:
                return solidFilled(ERROR, 0xFFFFDAD6, 0xFFE58E8A, ON_ERROR, dp(20));
            default:
                return solid(SURFACE_CONTAINER_LOW, SURFACE_CONTAINER, SURFACE, OUTLINE_VARIANT, dp(12));
        }
    }

    private static SceneSurfaceStyle indicatorSolid() {
        return SceneSurfaceStyle.builder()
                .backdrop(null)
                .cornerRadius(SceneTheme.PILL_RADIUS)
                .borderWidth(0)
                .focusEdge(PRIMARY)
                .idle(new SceneSurfaceStyle.StateStyle(SURFACE_CONTAINER_HIGHEST, 0, 0.0F, 0.0F))
                .hovered(new SceneSurfaceStyle.StateStyle(SURFACE_CONTAINER_HIGH, 0, 0.0F, 0.0F))
                .pressed(new SceneSurfaceStyle.StateStyle(SURFACE_CONTAINER, 0, 0.0F, 0.0F))
                .disabled(new SceneSurfaceStyle.StateStyle(SURFACE_LOW, 0, 0.0F, 0.0F))
                .build();
    }

    private static SceneSurfaceStyle solid(int idle, int hover, int pressed, int edge, int radius) {
        return SceneSurfaceStyle.builder()
                .backdrop(null)
                .cornerRadius(radius)
                .borderWidth(1)
                .focusEdge(PRIMARY)
                .idle(new SceneSurfaceStyle.StateStyle(idle, edge, 0.0F, 0.0F))
                .hovered(new SceneSurfaceStyle.StateStyle(hover, edge, 0.0F, 0.0F))
                .pressed(new SceneSurfaceStyle.StateStyle(pressed, edge, 0.0F, 0.0F))
                .disabled(new SceneSurfaceStyle.StateStyle(SURFACE_LOWEST, OUTLINE_VARIANT, 0.0F, 0.0F))
                .build();
    }

    private static SceneSurfaceStyle solidNoBorder(int idle, int hover, int pressed) {
        return SceneSurfaceStyle.builder()
                .backdrop(null)
                .cornerRadius(0)
                .borderWidth(0)
                .focusEdge(PRIMARY)
                .idle(new SceneSurfaceStyle.StateStyle(idle, 0, 0.0F, 0.0F))
                .hovered(new SceneSurfaceStyle.StateStyle(hover, 0, 0.0F, 0.0F))
                .pressed(new SceneSurfaceStyle.StateStyle(pressed, 0, 0.0F, 0.0F))
                .disabled(new SceneSurfaceStyle.StateStyle(SURFACE_LOWEST, 0, 0.0F, 0.0F))
                .build();
    }

    private static SceneSurfaceStyle solidFilled(int idle, int hover, int pressed, int foreground, int radius) {
        return SceneSurfaceStyle.builder()
                .backdrop(null)
                .cornerRadius(radius)
                .borderWidth(0)
                .foreground(foreground)
                .focusEdge(foreground)
                .idle(new SceneSurfaceStyle.StateStyle(idle, 0, 0.0F, 0.0F))
                .hovered(new SceneSurfaceStyle.StateStyle(hover, 0, 0.0F, 0.0F))
                .pressed(new SceneSurfaceStyle.StateStyle(pressed, 0, 0.0F, 0.0F))
                .disabled(new SceneSurfaceStyle.StateStyle(SURFACE_LOW, 0, 0.0F, 0.0F))
                .build();
    }

    /** @return current config UI density (1.0 = 100%). */
    public static float density() {
        return sDensity;
    }

    /** Applies the GUI-scale part of the density; resolution scale is applied on top. */
    public static void setDensity(float density) {
        sBaseDensity = Math.max(0.5F, Math.min(4.0F, density));
        applyDensity();
    }

    private static void applyDensity() {
        sDensity = Math.max(0.5F, Math.min(4.0F, sBaseDensity * sContentScale));
        FIELD_GAP = dp(SceneChromeTokens.GAP_MD);
        INPUT_HEIGHT = dp(44);
        BUTTON_HEIGHT = dp(40);
        BUTTON_WIDTH = dp(108);
        PAGE_MAX_WIDTH = dp(1120);
        CONTENT_MAX_WIDTH = dp(860);
        NAV_PANE_WIDTH = dp(80);
        TITLE_BAR_HEIGHT = dp(56);
        STATUS_HEIGHT = dp(32);
        ACTION_BAR_HEIGHT = dp(52);
        SAVE_FEEDBACK_HEIGHT = dp(24);
        NAV_TAB_PADDING = dp(SceneChromeTokens.PAD_LG);
        NAV_TAB_FONT_SIZE = dp(14);
        ROOT_PADDING = dp(16);
        ROOT_GAP = dp(12);
        SCROLL_GAP = dp(3);
        NAV_ITEM_HEIGHT = dp(56);
        NAV_ICON_SIZE = dp(24);
        NAV_PADDING = dp(8);
        NAV_GAP = dp(4);
        NAV_ITEM_PADDING_H = dp(4);
        NAV_ITEM_PADDING_V = dp(4);
        FONT_TITLE = dp(24);
        FONT_SECTION = dp(16);
        FONT_LABEL = dp(14);
        FONT_HELPER = dp(12);
        FONT_ERROR = dp(12);
        FONT_BUTTON = dp(14);
        FONT_BADGE = dp(12);
        FONT_SUBTITLE = dp(12);
        FONT_READOUT = dp(14);
        FormThemes.setDensity(sDensity);
    }

    /** Scales a base pixel value by the current density. */
    public static int dp(int base) {
        return Math.max(1, Math.round(base * sDensity));
    }
    private ConfigTheme() {
    }
}
