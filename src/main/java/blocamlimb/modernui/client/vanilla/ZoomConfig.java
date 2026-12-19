package blocamlimb.modernui.client.vanilla;

/**
 * Zoom configuration (ported from Angelica's Zoom behavior).
 *
 * <p>The zoom trigger key is a regular Minecraft key binding registered in
 * the Controls menu; it is not stored here. {@link #factor} is the default
 * zoom level restored whenever the key is released or a GUI opens; while the
 * key is held the mouse wheel adjusts the live zoom between 1x and 64x.</p>
 */
public final class ZoomConfig {

    private ZoomConfig() {}

    /** Master switch. When Angelica is present this zoom is disabled regardless. */
    public static volatile boolean enabled = true;
    /** Default zoom level restored on release / GUI open (Angelica ZOOM_DEFAULT = 4). */
    public static volatile float factor = 4.0F;
    /** Smooth the transition between 1x and the current zoom target. */
    public static volatile boolean smooth = true;
    /**
     * Transition speed in the legacy 0.02..1.0 range. Internally mapped to
     * Angelica's smooth rate (default 0.25 -> 20).
     */
    public static volatile float speed = 0.25F;
    /**
     * Use cinematic (smooth) camera movement while zoomed, matching
     * Angelica's ZOOM_CINEMATIC setting.
     */
    public static volatile boolean cinematic = true;
}
