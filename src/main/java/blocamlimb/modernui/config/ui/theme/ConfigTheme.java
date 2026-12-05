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
    /** 输入框行高 */
    public static int INPUT_HEIGHT = SceneChromeTokens.INPUT_HEIGHT;
    /** 按钮高度 */
    public static int BUTTON_HEIGHT = SceneChromeTokens.BUTTON_HEIGHT;
    /** 按钮宽度 */
    public static int BUTTON_WIDTH = 108;

    /** Opaque black fallback; the screen makes this transparent while a world is loaded. */
    public static final int ROOT_BG = 0xFF000000;
    /** Material dark surface container。 */
    public static final int VIEWPORT_BG = 0xFF1A110F;
    /** 导航与底部操作区的 tonal surface。 */
    public static final int SURFACE_CONTAINER = 0xFF231917;
    /** 字段与状态读数的高一级 tonal surface。 */
    public static final int SURFACE_CONTAINER_HIGH = 0xFF322825;

    /** 标题文本色 */
    public static final int TITLE_COLOR = 0xFFF1DFDA;
    /** 正文文本色 */
    public static final int TEXT_COLOR = 0xFFF1DFDA;
    /** 次要文本色（helper/副标题） */
    public static final int MUTED_COLOR = 0xFFD8C2BC;
    /** 错误文本色 */
    public static final int ERROR_COLOR = 0xFFFFB4AB;
    /** 正常态文本色 */
    public static final int OK_COLOR = 0xFFA8DAB5;
    /** 脏态文本色（primary） */
    public static final int DIRTY_COLOR = 0xFFFFB5A1;
    /** 徽标底色 */
    public static final int READOUT_BG = SURFACE_CONTAINER_HIGH;

    /** 页面内容最大宽度。 */
    public static int PAGE_MAX_WIDTH = 1120;
    /** 单列内容最大宽度。 */
    public static int CONTENT_MAX_WIDTH = 860;
    /** 固定左侧 section navigation 宽度。 */
    public static int NAV_PANE_WIDTH = 88;

    /** 标题条固定高度（压缩后） */
    public static int TITLE_BAR_HEIGHT = 44;
    /** 状态摘要条固定高度（压缩后） */
    public static int STATUS_HEIGHT = 28;
    /** 操作条固定高度（压缩后） */
    public static int ACTION_BAR_HEIGHT = 46;
    /** save 反馈独立行固定高度（与 STATUS_HEIGHT 同档，守 grow 求解器不早退） */
    public static int SAVE_FEEDBACK_HEIGHT = 24;
    /** 横向 Tab 导航段内边距（与 {@code SceneSegmented.SEGMENT_PADDING} 对齐，PAD_LG=10） */
    public static int NAV_TAB_PADDING = SceneChromeTokens.PAD_LG;
    /** 横向 Tab 段标签字号（与 {@code SceneSegmented.SEG_LABEL_FONT_SIZE} 对齐） */
    public static int NAV_TAB_FONT_SIZE = 16;
    /** 根容器内边距（压缩后，原 20） */
    public static int ROOT_PADDING = 16;
    /** 根容器子节点间距（压缩后，原 12） */
    public static int ROOT_GAP = 10;
    /** 滚动容器内 viewport 与 scrollbar 列间距（M3，原 0） */
    public static int SCROLL_GAP = 3;
    /** Navigation rail item height. */
    public static int NAV_ITEM_HEIGHT = 64;
    /** Navigation rail icon size. */
    public static int NAV_ICON_SIZE = 24;
    /** Navigation rail padding. */
    public static int NAV_PADDING = 8;
    /** Navigation rail item gap. */
    public static int NAV_GAP = 2;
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
    /** section 标题/导航字号 */
    public static int FONT_SECTION = 18;
    /** 字段 label / 按钮文案字号 */
    public static int FONT_LABEL = 16;
    /** helper text 字号 */
    public static int FONT_HELPER = 13;
    /** error text 字号 */
    public static int FONT_ERROR = 13;
    /** 按钮文案字号 */
    public static int FONT_BUTTON = 16;
    /** 徽标字号 */
    public static int FONT_BADGE = 12;
    /** titleBar 副标题（modId）字号 */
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

    /** 纯常量类，禁止实例化 */
    // ModernUI default Material 3 dark palette (SystemTheme subclass 0).
    public static final int SURFACE = 0xFF1A110F;
    public static final int SURFACE_LOWEST = 0xFF140C0A;
    public static final int SURFACE_LOW = 0xFF231917;
    public static final int SURFACE_CONTAINER_TONE = 0xFF271D1B;
    public static final int SURFACE_HIGH = 0xFF322825;
    public static final int SURFACE_HIGHEST = 0xFF3D3230;
    public static final int ON_SURFACE = 0xFFF1DFDA;
    public static final int ON_SURFACE_VARIANT = 0xFFD8C2BC;
    public static final int OUTLINE = 0xFFA08C87;
    public static final int OUTLINE_VARIANT = 0xFF53433F;
    public static final int PRIMARY = 0xFFFFB5A1;
    public static final int ON_PRIMARY = 0xFF561F10;
    public static final int PRIMARY_CONTAINER = 0xFF723523;
    public static final int ON_PRIMARY_CONTAINER = 0xFFFFDBD1;
    public static final int PRIMARY_INVERSE = 0xFF8F4B39;
    public static final int SECONDARY = 0xFFE7BDB2;
    public static final int SECONDARY_CONTAINER = 0xFF5D4038;
    public static final int TERTIARY = 0xFFD9C58D;
    public static final int ERROR = 0xFFFFB4AB;
    public static final int ON_ERROR = 0xFF690005;
    public static final int ERROR_CONTAINER = 0xFF93000A;

    /** Material 3 {@code colorSurfaceContainerLow}; alias of {@link #SURFACE_LOW}. */
    public static final int SURFACE_CONTAINER_LOW = SURFACE_LOW;
    /** Material 3 {@code colorSurfaceContainerHighest}; alias of {@link #SURFACE_HIGHEST}. */
    public static final int SURFACE_CONTAINER_HIGHEST = SURFACE_HIGHEST;
    /** Material 3 {@code colorOnSecondaryContainer}. */
    public static final int ON_SECONDARY_CONTAINER = 0xFFFFDBD1;
    /** Material 3 {@code colorSurfaceInverse}: plain tooltip background. */
    public static final int SURFACE_INVERSE = 0xFFF1DFDA;
    /** Material 3 {@code colorOnSurfaceInverse}: plain tooltip foreground. */
    public static final int ON_SURFACE_INVERSE = 0xFF392E2B;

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
                return solid(SURFACE_LOW, SURFACE_CONTAINER_TONE, SURFACE, OUTLINE_VARIANT, dp(12));
            case INPUT:
                return solid(SURFACE_LOWEST, SURFACE_LOW, SURFACE, 0xFFC9B6B0, dp(6));
            case GROUP:
                // ModernUI ThemeControl.makeOutlinedCard: colorSurface fill, a flat
                // colorOutlineVariant stroke and a 12dp radius. The config page
                // uses a 3dp stroke so the outline reads clearly at every GUI
                // scale. The relief channel is disabled so it stays a crisp line
                // instead of the glass bevel used by the other solid roles.
                return outlinedCard(SURFACE, SURFACE_LOW, SURFACE_LOWEST, OUTLINE_VARIANT, dp(12));
            case OVERLAY:
                return solid(SURFACE_HIGH, SURFACE_HIGHEST, SURFACE_CONTAINER_TONE, OUTLINE, dp(16));
            case INDICATOR:
                return indicatorSolid();
            case BUTTON_STANDARD:
                return solid(SURFACE_HIGH, SURFACE_HIGHEST, SURFACE_CONTAINER_TONE, OUTLINE_VARIANT, dp(20));
            case BUTTON_PRIMARY:
                return solid(PRIMARY, PRIMARY_CONTAINER, PRIMARY_INVERSE, PRIMARY, dp(20));
            case BUTTON_DANGER:
                return solid(ERROR, 0xFFFFDAD6, ERROR_CONTAINER, ERROR, dp(20));
            default:
                return solid(SURFACE_CONTAINER_TONE, SURFACE_HIGH, SURFACE_LOW, OUTLINE_VARIANT, dp(12));
        }
    }

    private static SceneSurfaceStyle indicatorSolid() {
        return SceneSurfaceStyle.builder()
                .backdrop(null)
                .cornerRadius(SceneTheme.PILL_RADIUS)
                .borderWidth(0)
                .focusEdge(PRIMARY)
                .idle(new SceneSurfaceStyle.StateStyle(0xFF322825, 0, 0.0F, 0.0F))
                .hovered(new SceneSurfaceStyle.StateStyle(0xFF3D3230, 0, 0.0F, 0.0F))
                .pressed(new SceneSurfaceStyle.StateStyle(0xFF44312C, 0, 0.0F, 0.0F))
                .disabled(new SceneSurfaceStyle.StateStyle(0xFF231917, 0, 0.0F, 0.0F))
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

    /**
     * Flat MD3 outlined surface (upstream {@code ThemeControl.makeOutlinedCard}).
     *
     * <p>The relief channel is explicitly disabled: the regular solid roles
     * render their edge as a translucent glass bevel, which is not the flat
     * opaque outline that Material 3 outlined cards use. The width is kept at
     * 3dp so the border remains visible on high-DPI GUIs.</p>
     */
    private static SceneSurfaceStyle outlinedCard(int idle, int hover, int pressed,
                                                  int edge, int radius) {
        return SceneSurfaceStyle.builder()
                .backdrop(null)
                .cornerRadius(radius)
                .borderWidth(Math.max(1, dp(3)))
                .focusEdge(PRIMARY)
                .reliefDisabled(true)
                .idle(new SceneSurfaceStyle.StateStyle(idle, edge, 0.0F, 0.0F))
                .hovered(new SceneSurfaceStyle.StateStyle(hover, edge, 0.0F, 0.0F))
                .pressed(new SceneSurfaceStyle.StateStyle(pressed, edge, 0.0F, 0.0F))
                .disabled(new SceneSurfaceStyle.StateStyle(SURFACE_LOWEST, OUTLINE_VARIANT, 0.0F, 0.0F))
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
        INPUT_HEIGHT = dp(SceneChromeTokens.INPUT_HEIGHT);
        BUTTON_HEIGHT = dp(SceneChromeTokens.BUTTON_HEIGHT);
        BUTTON_WIDTH = dp(108);
        PAGE_MAX_WIDTH = dp(1120);
        CONTENT_MAX_WIDTH = dp(860);
        NAV_PANE_WIDTH = dp(88);
        TITLE_BAR_HEIGHT = dp(44);
        STATUS_HEIGHT = dp(28);
        ACTION_BAR_HEIGHT = dp(46);
        SAVE_FEEDBACK_HEIGHT = dp(24);
        NAV_TAB_PADDING = dp(SceneChromeTokens.PAD_LG);
        NAV_TAB_FONT_SIZE = dp(16);
        ROOT_PADDING = dp(16);
        ROOT_GAP = dp(10);
        SCROLL_GAP = dp(3);
        NAV_ITEM_HEIGHT = dp(64);
        NAV_ICON_SIZE = dp(24);
        NAV_PADDING = dp(8);
        NAV_GAP = dp(2);
        NAV_ITEM_PADDING_H = dp(4);
        NAV_ITEM_PADDING_V = dp(4);
        FONT_TITLE = dp(24);
        FONT_SECTION = dp(18);
        FONT_LABEL = dp(16);
        FONT_HELPER = dp(13);
        FONT_ERROR = dp(13);
        FONT_BUTTON = dp(16);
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
