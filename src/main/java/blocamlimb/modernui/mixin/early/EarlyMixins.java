package blocamlimb.modernui.mixin.early;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import cpw.mods.fml.relauncher.Side;

import blocamlimb.modernui.mixin.BundledMixinRuntime;

/**
 * Early mixin loader for vanilla classes. Loads both the library and the merged
 * enhancement mixins through a single coremod and a single mixin config.
 *
 * <p>The jar is a pure coremod: FML instantiates this class while it discovers
 * coremods, which is before launchwrapper constructs the Mixin tweaker. The
 * embedded runtime is installed here when no provider exists in {@code mods}.
 * The early config itself is picked up from the {@code MixinConfigs} manifest
 * attribute, so no code has to register it.</p>
 */
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class EarlyMixins implements IFMLLoadingPlugin {

    private static final Logger LOG = LogManager.getLogger("ModernUI-GTNH/Mixin");

    private static final String ANGELICA_TWEAKER = "com.gtnewhorizons.angelica.loading.AngelicaTweaker";

    static {
        try {
            BundledMixinRuntime.ensureAvailable();
        } catch (Throwable t) {
            LOG.error("ModernUI-GTNH could not install its Mixin runtime", t);
        }
    }

    static List<String> buildMixinsForSide(Side side) {
        return buildMixinsForSide(side, false, false);
    }

    public static List<String> buildMixinsForSide(Side side, boolean angelicaPresent) {
        return buildMixinsForSide(side, angelicaPresent, false);
    }

    public static List<String> buildMixinsForSide(Side side, boolean angelicaPresent, boolean etfuturumPresent) {
        List<String> mixins = new ArrayList<String>();
        if (side == Side.CLIENT) {
            // Library
            mixins.add("MixinFontRenderer");
            mixins.add("MixinMinecraftWorldLoadPump");
            mixins.add("MixinGuiScreenKeyboardIsolation");
            mixins.add("network.MixinNetHandlerPlayClient");
            mixins.add("nametag.MixinEntityRendererPlayerNameTagPass");
            mixins.add("nametag.MixinRendererLivingEntityPlayerNameTag");
            mixins.add("nametag.MixinRenderPlayerScoreboardNameTag");
            if (angelicaPresent) {
                mixins.add("nametag.MixinAngelicaPlayerNameTagReplay");
                mixins.add("tesr.MixinAngelicaTesrBatchReplay");
                mixins.add("debug.MixinAngelicaDebugTextColor");
                mixins.add("debug.MixinAngelicaDebugTextBatched");
                mixins.add("debug.MixinAngelicaDebugScreenOverlay");
                mixins.add("debug.MixinAngelicaDebugOptionsText");
                mixins.add("debug.MixinAngelicaDebugOptionsTooltip");
                mixins.add("debug.MixinAngelicaDebugOptionsSmoothScroll");
                mixins.add("debug.MixinAngelicaDebugKeyHandler");
            } else {
                // Angelica ships its own Zoom and controls the same vanilla
                // hooks. Only install ModernUI's zoom when Angelica is absent.
                mixins.add("enhance.MixinEntityRendererZoom");
                mixins.add("enhance.MixinMinecraftZoom");
                mixins.add("enhance.MixinMouseFilterZoom");
            }
            // Merged enhancement
            mixins.add("enhance.MixinGuiScreenTooltip");
            mixins.add("enhance.MixinGuiSlotSmoothScroll");
            mixins.add("enhance.MixinEntityRendererScreenTransition");
            mixins.add("enhance.MixinEntityRendererWorldSkip");
            mixins.add("enhance.MixinGuiNewChat");
            mixins.add("enhance.MixinMinecraftUnfocused");
            mixins.add("enhance.MixinGameSettingsUnfocused");
            mixins.add("enhance.MixinGuiTextFieldUndo");
            mixins.add("enhance.MixinGuiContainerPause");
            mixins.add("enhance.MixinGuiContainerCreativeSmoothScroll");
            mixins.add("enhance.MixinGuiTextFieldSmoothScroll");
            mixins.add("enhance.MixinGuiTextFieldSelection");
            mixins.add("enhance.MixinGuiTextFieldSearchBorder");
            mixins.add("enhance.MixinGuiTextFieldChatColors");
            mixins.add("enhance.MixinMinecraftScreenPoke");
            mixins.add("enhance.MixinGuiIngameHotbarScroll");
            mixins.add("enhance.MixinGuiHotbarTexture");
            mixins.add("enhance.MixinInventoryPlayerHotbar");
            mixins.add("enhance.MixinGuiNewChatScroll");
            mixins.add("motd.client.MixinServerListEntryNormal");
            mixins.add("motd.client.MixinServerData");
            mixins.add("motd.client.MixinFMLClientHandler");
            mixins.add("motd.MixinServerStatusResponse");
            mixins.add("motd.MixinServerStatusResponseDeserializer");
            // Menu and loading-screen takeover.
            mixins.add("enhance.menu.MixinLoadingScreenRenderer");
            mixins.add("enhance.menu.MixinGuiDownloadTerrain");
            mixins.add("enhance.menu.MixinGuiScreenBackground");
            mixins.add("enhance.menu.MixinGuiChatCommandSuggestions");
            mixins.add("enhance.menu.MixinGuiSlotBackground");
            mixins.add("enhance.menu.MixinGuiScrollingListBackground");
            mixins.add("enhance.menu.MixinGuiSelectWorldAccessor");
            mixins.add("enhance.menu.MixinGuiSelectWorldList");
            mixins.add("enhance.menu.MixinGuiMultiplayerAccessor");
            mixins.add("enhance.menu.MixinGuiMultiplayerArrows");
            mixins.add("enhance.menu.MixinGuiSnooperServerStats");
            mixins.add("enhance.menu.MixinGuiStreamUnavailableLayout");
            mixins.add("enhance.menu.MixinServerListEntryNormal");
            if (etfuturumPresent) {
                mixins.add("etfuturum.MixinEfrLoadingScreenRenderer");
                mixins.add("etfuturum.MixinEfrGuiLoadingBridge");
                mixins.add("etfuturum.MixinEfrGamemodeSwitcher");
                mixins.add("etfuturum.MixinEfrDebugKeys");
            }
        }
        mixins.add("network.MixinNetHandlerPlayServer");
        mixins.add("network.MixinNetHandlerHandshakeTCP");
        mixins.add("motd.MixinNetHandlerStatusServer");
        mixins.add("motd.MixinServerStatusResponseSerializer");
        mixins.add("motd.MixinS00PacketServerInfo");
        mixins.add("motd.MixinPingResponseHandler");
        return mixins;
    }

    /** Whether the early list contains the Angelica-only compatibility mixins. */
    public static boolean isAngelicaPresent(ClassLoader classLoader) {
        return isClassPresent(classLoader, ANGELICA_TWEAKER);
    }

    /** Whether EFR's loading classes are present, so the optional mixins can be registered. */
    public static boolean isEtFuturumPresent(ClassLoader classLoader) {
        return isClassPresent(classLoader, "ganymedes01.etfuturum.client.loading.LoadingScreenStateTracker");
    }

    private static boolean isClassPresent(ClassLoader classLoader, String className) {
        try {
            return classLoader.getResource(className.replace('.', '/') + ".class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public String[] getASMTransformerClass() {
        // Registered directly from the static initialiser so it is active
        // before any other coremod or Mixin starts loading FML classes.
        return null;
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        Object location = data.get("mcLocation");
        if (location instanceof File) {
            blocamlimb.modernui.client.vanilla.StartupConfigFixer
                    .fix(new File((File) location, "config"));
        }
        // Normally UniMixins, Angelica or GTNHLib schedules a Mixin tweaker. If
        // none is present, start Mixin ourselves before the game launches.
        try {
            Class<?> registration = Class.forName(
                    "blocamlimb.modernui.mixin.MixinRegistration",
                    true,
                    EarlyMixins.class.getClassLoader());
            registration.getMethod("startAndRegisterEarly").invoke(null);
        } catch (Throwable t) {
            LOG.error("ModernUI-GTNH could not ensure the Mixin subsystem is running", t);
        }
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
