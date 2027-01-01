package blocamlimb.modernui.client.vanilla;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import blocamlimb.modernui.ModernUI;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * Runtime state for ModernUI's zoom, ported from Angelica's {@code Zoom}.
 *
 * <p>Behavior mirrors Angelica:</p>
 * <ul>
 *   <li>hold the key binding registered in Controls to zoom;</li>
 *   <li>while held, the mouse wheel changes the zoom target between 1x and 64x
 *       and the wheel event is consumed so it does not switch hotbar slots;</li>
 *   <li>FOV is divided by the smoothed current zoom, and mouse sensitivity is
 *       divided by {@code 1 + 0.2 * (zoom - 1)};</li>
 *   <li>releasing the key or opening any GUI resets zoom, target and mouse
 *       smoothing filters;</li>
 *   <li>if Angelica is present, ModernUI's zoom and its mixins are completely
 *       disabled so Angelica's own zoom owns the feature.</li>
 * </ul>
 */
public final class ZoomState {

    public static final float ZOOM_MIN = 1.0F;
    public static final float ZOOM_MAX = 64.0F;
    public static final float ZOOM_STEP = 1.2F;
    public static final float ZOOM_SMOOTH_SNAP_EPSILON = 0.001F;

    private static final String ANGELICA_TWEAKER = "com.gtnewhorizons.angelica.loading.AngelicaTweaker";

    /**
     * Created only after Angelica detection in {@link #init()}. Constructing a
     * KeyBinding at class-init time would add its category to the global
     * category set even when ModernUI zoom is disabled, which makes vanilla
     * GuiKeyBindingList allocate an extra null row and crash on mouse release.
     */
    private static KeyBinding zoomKey;

    private static float zoom = ZoomConfig.factor;
    private static float currentZoom = 1.0F;
    private static long zoomLerpLastNano = 0L;
    private static boolean zoomEnabled = false;
    private static boolean initialized = false;

    /** Angelica owns zoom when present; ModernUI must stay out of its way. */
    private static boolean sAngelicaDetected = false;
    private static boolean sAngelicaChecked = false;

    private ZoomState() {}

    /**
     * Registers the zoom key binding and event handler. Skipped entirely when
     * Angelica is present, matching the early mixin selection.
     */
    public static void init() {
        if (isAngelicaPresent()) {
            ModernUI.LOG.info("Angelica detected: ModernUI zoom is disabled (Angelica Zoom is active)");
            return;
        }
        if (initialized) {
            return;
        }
        initialized = true;
        zoomKey = new KeyBinding("key.modernui.zoom", Keyboard.KEY_NONE, "key.categories.modernui");
        ClientRegistry.registerKeyBinding(zoomKey);
        ZoomEvents events = new ZoomEvents();
        FMLCommonHandler.instance().bus().register(events);
        MinecraftForge.EVENT_BUS.register(events);
    }

    /**
     * Angelica presence check shared by runtime init and mixin selection:
     * the mod id is authoritative, with a class-presence fallback for the
     * same jar check the early mixin plugin performs.
     */
    public static boolean isAngelicaPresent() {
        if (sAngelicaChecked) {
            return sAngelicaDetected;
        }
        boolean present = false;
        try {
            present = Loader.isModLoaded("angelica");
        } catch (Throwable ignored) {
        }
        if (!present) {
            try {
                Class.forName(ANGELICA_TWEAKER, false, ZoomState.class.getClassLoader());
                present = true;
            } catch (Throwable ignored) {
            }
        }
        sAngelicaDetected = present;
        sAngelicaChecked = true;
        return present;
    }

    /** @return the registered zoom key binding (for diagnostics/tests). */
    public static KeyBinding getKeyBinding() {
        return zoomKey;
    }

    /** @return true when ModernUI zoom is allowed to run. */
    public static boolean isEnabled() {
        return ZoomConfig.enabled && !isAngelicaPresent();
    }

    /** @return the currently rendered zoom factor (smoothed). */
    public static float current() {
        return isEnabled() ? currentZoom : 1.0F;
    }

    /** @return the zoom target selected by the wheel (1..64). */
    public static float getZoom() {
        return zoom;
    }

    /** @return true while the zoom key is held and zoom is enabled. */
    public static boolean isZoomedIn() {
        return isEnabled() && zoomEnabled;
    }

    /** @return true while the key binding is pressed (used for sensitivity). */
    public static boolean isZoomKeyPressed() {
        return isEnabled() && zoomKey != null && zoomKey.getIsKeyPressed();
    }

    /** Compatibility alias used by zoom mixins. */
    public static boolean isActive() {
        return isZoomedIn();
    }

    private static float defaultZoom() {
        return MathHelper.clamp_float(ZoomConfig.factor, ZOOM_MIN, ZOOM_MAX);
    }

    /** Adjusts the zoom target using the mouse wheel delta. */
    public static void modifyZoom(int eventDWheel) {
        if (eventDWheel == 0 || !isEnabled()) {
            return;
        }
        zoom = MathHelper.clamp_float(
                (float) (zoom * Math.pow(ZOOM_STEP, Integer.signum(eventDWheel))),
                ZOOM_MIN, ZOOM_MAX);
    }

    /** Advances the smooth zoom interpolation; called once per render tick. */
    public static void updateZoomLerp() {
        if (!isEnabled()) {
            zoomEnabled = false;
            zoom = defaultZoom();
            currentZoom = 1.0F;
            zoomLerpLastNano = 0L;
            return;
        }
        final long now = System.nanoTime();
        float dt = zoomLerpLastNano == 0L ? 0.0F : (now - zoomLerpLastNano) / 1.0e9F;
        zoomLerpLastNano = now;

        final float target = zoomEnabled ? zoom : 1.0F;
        if (dt <= 0.0F || !ZoomConfig.smooth) {
            currentZoom = target;
            return;
        }
        // Clamp dt so a long frame (alt-tab, GC pause) does not snap the zoom.
        dt = Math.min(dt, 0.1F);
        // Map legacy 0.02..1.0 speed onto Angelica's 1..30 smooth rate;
        // the default 0.25 maps to Angelica's default rate 20.
        final float rate = Math.max(1.0F, Math.min(30.0F, ZoomConfig.speed * 80.0F));
        currentZoom += (target - currentZoom) * (1.0F - (float) Math.exp(-dt * rate));
        if (Math.abs(target - currentZoom) < ZOOM_SMOOTH_SNAP_EPSILON) {
            currentZoom = target;
        }
    }

    /** Resets zoom state and mouse smoothing filters. */
    public static void resetZoom() {
        zoomEnabled = false;
        zoom = defaultZoom();
        resetMouseFilters(Minecraft.getMinecraft());
    }

    private static void resetMouseFilters(Minecraft mc) {
        if (mc == null || mc.entityRenderer == null) {
            return;
        }
        if (mc.entityRenderer instanceof ZoomMouseFilterHolder) {
            ((ZoomMouseFilterHolder) mc.entityRenderer).modernui$resetMouseFilters();
        }
    }

    private static void handleKeyEvent() {
        if (!isEnabled() || zoomKey == null || zoomKey.getKeyCode() == Keyboard.KEY_NONE) {
            return;
        }
        final Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.currentScreen != null) {
            return;
        }
        if (zoomKey.getIsKeyPressed()) {
            zoomEnabled = true;
        } else if (zoomEnabled) {
            resetZoom();
        }
    }

    /**
     * Event handler matching Angelica's Zoom listeners: key/mouse press
     * start/release, render-tick interpolation, and GUI-open reset.
     */
    public static final class ZoomEvents {

        @SubscribeEvent
        public void onKeyPress(InputEvent.KeyInputEvent event) {
            handleKeyEvent();
        }

        @SubscribeEvent
        public void onMouseKeyPress(InputEvent.MouseInputEvent event) {
            // MouseInputEvent also fires on movement; only react to buttons.
            if (Mouse.getEventButton() >= 0) {
                handleKeyEvent();
            }
        }

        @SubscribeEvent
        public void onRenderTick(TickEvent.RenderTickEvent event) {
            if (event.phase != TickEvent.Phase.START) {
                return;
            }
            updateZoomLerp();
        }

        @SubscribeEvent
        public void onGuiOpen(GuiOpenEvent event) {
            if (!event.isCanceled() && event.gui != null) {
                resetZoom();
            }
        }
    }
}
