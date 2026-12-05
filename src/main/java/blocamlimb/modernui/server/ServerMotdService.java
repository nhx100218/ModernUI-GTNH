package blocamlimb.modernui.server;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Base64;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;

import javax.imageio.ImageIO;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.network.NetworkManager;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

import blocamlimb.modernui.ModernUI;

/**
 * Builds the server-list response from {@code config/MiniMOTD/main.conf} when
 * present, otherwise from a built-in ModernUI-GTNH fallback.
 *
 * <p>1.7.10 clients receive the legacy (16-colour) MOTD plus ModernUI's marker.
 * 1.16+ clients receive a component with exact RGB colours, so MiniMOTD
 * gradients are displayed smoothly without a client mod.</p>
 */
public final class ServerMotdService {

    /** 1.16 introduced RGB component colours and {@code §x} legacy RGB. */
    private static final int HEX_COLOR_PROTOCOL = 735;

    /**
     * 1.7.10's {@code PacketBuffer.writeStringToBuffer} rejects status strings
     * larger than 32767 UTF-8 bytes. When that happens the status response is
     * never sent, so modern clients silently fall back to the legacy 0xFE ping
     * and lose the RGB MOTD.
     */
    public static final int MAX_STATUS_BYTES = 32767;

    /** Leave a little room for the packet framing around the JSON string. */
    private static final int STATUS_BUDGET = 32000;

    private static final Map<NetworkManager, Integer> PROTOCOLS =
            Collections.synchronizedMap(new WeakHashMap<NetworkManager, Integer>());
    private static final Map<ServerStatusResponse, JsonObject> DESCRIPTIONS =
            Collections.synchronizedMap(new WeakHashMap<ServerStatusResponse, JsonObject>());
    private static final Map<ServerStatusResponse, JsonArray> LEGACY_COLORS =
            Collections.synchronizedMap(new WeakHashMap<ServerStatusResponse, JsonArray>());
    private static final Map<ServerStatusResponse, String> MODERN_TEXTS =
            Collections.synchronizedMap(new WeakHashMap<ServerStatusResponse, String>());

    private static Boolean enabledOverride;
    private static Selection cachedFallbackLegacy;
    private static Selection cachedFallbackHex;
    private static String cachedIcon;
    private static String cachedIconPath;
    private static long cachedIconStamp = -1L;
    private static long lastDiagnosticMs;
    private static long lastStatusSizeLog;

    private ServerMotdService() {}

    /** Remembers the protocol version from the status/login handshake. */
    public static void rememberProtocol(NetworkManager manager, int protocol) {
        if (manager != null) {
            PROTOCOLS.put(manager, Integer.valueOf(protocol));
        }
    }

    /** Returns the handshake protocol, or -1 when it was not recorded. */
    public static int protocolFor(NetworkManager manager) {
        if (manager == null) {
            return -1;
        }
        Integer protocol = PROTOCOLS.get(manager);
        return protocol == null ? -1 : protocol.intValue();
    }

    /** Whether a handshake protocol was captured for this connection. */
    public static boolean hasProtocol(NetworkManager manager) {
        return manager != null && PROTOCOLS.containsKey(manager);
    }

    /** RGB component produced for a modern status response, or null. */
    public static JsonObject directDescription(ServerStatusResponse response) {
        return response == null ? null : DESCRIPTIONS.get(response);
    }

    /** Exact per-glyph colours for a legacy status response, or null. */
    public static JsonArray legacyColors(ServerStatusResponse response) {
        return response == null ? null : LEGACY_COLORS.get(response);
    }

    /** Legacy {@code §x} RGB text for modern server-list renderers. */
    public static String modernText(ServerStatusResponse response) {
        return response == null ? null : MODERN_TEXTS.get(response);
    }

    /** Writes the exact RGB description into an already serialized status JSON. */
    public static boolean applyDirectDescription(ServerStatusResponse response, JsonObject json) {
        JsonObject description = directDescription(response);
        if (description == null || json == null) {
            return false;
        }
        json.add("description", description);
        return true;
    }

    /** UTF-8 size of a status JSON document, as written by the 1.7.10 packet. */
    public static int utf8Length(String text) {
        return text == null ? 0 : text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
    }

    /**
     * Trims an already-built status JSON until it fits the 1.7.10 packet
     * buffer. Large FML mod lists, favicons and per-glyph colour arrays can
     * otherwise push the response over 32 KiB, which makes the server drop
     * the status packet and clients fall back to the legacy ping.
     *
     * @param keepModInfo true for a 1.7.10 response, where the FML mod list
     *                    drives the mod-compatibility indicator
     */
    public static void fitStatusJson(JsonObject json, boolean keepModInfo) {
        if (json == null) {
            return;
        }
        boolean trimmed = false;
        if (!keepModInfo && json.remove("modinfo") != null) {
            trimmed = true;
        }
        int bytes = utf8Length(json.toString());
        while (bytes > STATUS_BUDGET) {
            String field = null;
            // The icon is cosmetic; the mod list is only useful to a client
            // that could actually join; the exact colours are the last thing
            // to lose because they carry the gradient.
            if (json.has("favicon")) {
                field = "favicon";
            } else if (json.has("modinfo")) {
                field = "modinfo";
            } else if (json.has("modernui_rgb")) {
                field = "modernui_rgb";
            }
            if (field == null) {
                break;
            }
            json.remove(field);
            trimmed = true;
            bytes = utf8Length(json.toString());
        }
        long now = System.currentTimeMillis();
        if (trimmed || now - lastStatusSizeLog > 5000L) {
            lastStatusSizeLog = now;
            ModernUI.LOG.info("MOTD status JSON: {} bytes{}", Integer.valueOf(bytes),
                    trimmed ? " (trimmed to fit the 32 KiB packet limit)" : "");
        }
    }

    public static void setEnabledOverride(Boolean enabled) {
        enabledOverride = enabled;
    }

    public static void clearEnabledOverride() {
        enabledOverride = null;
    }

    public static void invalidate() {
        cachedFallbackLegacy = null;
        cachedFallbackHex = null;
        cachedIcon = null;
        cachedIconPath = null;
        cachedIconStamp = -1L;
        MiniMotdConfig.invalidate();
    }

    public static ServerStatusResponse apply(MinecraftServer server, ServerStatusResponse response) {
        return apply(server, response, 5);
    }

    public static ServerStatusResponse apply(MinecraftServer server, ServerStatusResponse response, int protocol) {
        if (!isEnabled() || response == null) {
            return response;
        }
        // A proxy or a late handshake may leave the protocol unknown. In that
        // case leave the server/MiniMOTD response untouched instead of
        // guessing 1.7.10 and downgrading a modern client's gradient.
        if (protocol < 0) {
            return response;
        }
        boolean hexColors = protocol >= HEX_COLOR_PROTOCOL;
        Selection selection = selection(hexColors);
        logDiagnostic(protocol, hexColors);
        // Copy the cached status so one ping's protocol/random MOTD cannot
        // leak into another client's response.
        ServerStatusResponse out = new ServerStatusResponse();
        out.func_151321_a(response.func_151322_c());
        if (server != null) {
            out.func_151319_a(
                    new ServerStatusResponse.PlayerCountData(
                            server.getMaxPlayers(),
                            server.getCurrentPlayerCount()));
        } else {
            out.func_151319_a(response.func_151318_b());
        }
        String icon = selection.icon != null ? selection.icon : response.func_151316_d();
        if (icon != null) {
            out.func_151320_a(icon);
        }
        // Keep the legacy fallback in the component: if the serializer mixin
        // is unavailable the client still sees the normal MOTD.
        out.func_151315_a(new ChatComponentText(selection.legacyText));
        if (selection.description != null) {
            DESCRIPTIONS.put(out, selection.description);
        }
        if (selection.legacyColors != null) {
            LEGACY_COLORS.put(out, selection.legacyColors);
        }
        if (hexColors && selection.modernText != null) {
            MODERN_TEXTS.put(out, selection.modernText);
        }
        return out;
    }

    public static boolean isEnabled() {
        if (enabledOverride != null) {
            return enabledOverride.booleanValue();
        }
        MiniMotdConfig.Data mini = MiniMotdConfig.current();
        return mini != null && mini.enabled;
    }

    /** Legacy (0xFE) ping text, including the same MiniMOTD content. */
    public static String legacyMotd(MinecraftServer server) {
        if (!isEnabled()) {
            return server == null ? "" : server.getMOTD();
        }
        logLegacyDiagnostic();
        return selection(false).legacyText;
    }

    private static void logDiagnostic(int protocol, boolean hexColors) {
        long now = System.currentTimeMillis();
        if (now - lastDiagnosticMs < 5000L) {
            return;
        }
        lastDiagnosticMs = now;
        MiniMotdConfig.Data mini = MiniMotdConfig.current();
        ModernUI.LOG.info("MOTD ping: protocol={} rgb={} mini={}",
                Integer.valueOf(protocol), Boolean.valueOf(hexColors),
                Boolean.valueOf(mini != null && mini.enabled));
        if (mini != null && mini.enabled && !mini.motds.isEmpty()) {
            MiniMotdConfig.Entry entry = mini.motds.get(0);
            ModernUI.LOG.info("MOTD source[0]: line1='{}' line2='{}'", entry.line1, entry.line2);
        }
    }

    private static void logLegacyDiagnostic() {
        long now = System.currentTimeMillis();
        if (now - lastDiagnosticMs < 5000L) {
            return;
        }
        lastDiagnosticMs = now;
        ModernUI.LOG.info("MOTD ping: legacy 0xFE (no protocol; legacy colours only)");
    }

    private static Selection selection(boolean hexColors) {
        MiniMotdConfig.Data mini = MiniMotdConfig.current();
        if (mini != null && mini.enabled && !mini.motds.isEmpty()) {
            int index = mini.motds.size() == 1 ? 0 : ThreadLocalRandom.current().nextInt(mini.motds.size());
            MiniMotdConfig.Entry entry = mini.motds.get(index);
            String raw1 = ServerMetrics.expand(entry.line1);
            String raw2 = ServerMetrics.expand(entry.line2);
            String legacy1 = LegacyMotdText.render(raw1, false);
            String legacy2 = LegacyMotdText.render(raw2, false);
            if (!LegacyMotdText.hasVisibleText(legacy1) && !LegacyMotdText.hasVisibleText(legacy2)) {
                ModernUI.LOG.warn("MiniMOTD 配置渲染结果为空，使用默认 MOTD: line1={}, line2={}",
                        entry.line1, entry.line2);
            }
            if (!LegacyMotdText.hasVisibleText(legacy1) && !LegacyMotdText.hasVisibleText(legacy2)) {
                raw1 = "ModernUI-GTNH";
                raw2 = "";
                legacy1 = "\u00a7bModernUI-GTNH";
                legacy2 = "";
            }
            String icon = mini.iconsEnabled ? miniIcon(entry.icon) : null;
            return build(raw1, raw2, legacy1, legacy2, icon, hexColors);
        }
        return fallback(hexColors);
    }

    private static Selection fallback(boolean hexColors) {
        Selection cached = hexColors ? cachedFallbackHex : cachedFallbackLegacy;
        if (cached != null) {
            return cached;
        }
        String raw1 = "&bModernUI-GTNH";
        String raw2 = "";
        String legacy1 = LegacyMotdText.render(raw1, false);
        String legacy2 = LegacyMotdText.render(raw2, false);
        Selection selection = build(raw1, raw2, legacy1, legacy2, null, hexColors);
        if (hexColors) {
            cachedFallbackHex = selection;
        } else {
            cachedFallbackLegacy = selection;
        }
        return selection;
    }

    private static Selection build(String raw1, String raw2, String legacy1, String legacy2, String icon,
            boolean hexColors) {
        String text = legacy2.isEmpty() ? legacy1 : legacy1 + "\n" + legacy2;
        String legacy = LegacyMotdText.MARKER + text;
        JsonObject description = hexColors ? LegacyMotdText.renderJson(raw1, raw2) : null;
        String modernText = null;
        if (hexColors) {
            String modern1 = LegacyMotdText.render(raw1, true);
            String modern2 = LegacyMotdText.render(raw2, true);
            modernText = modern2.isEmpty() ? modern1 : modern1 + "\n" + modern2;
        }
        // Exact per-glyph colours are useful to both paths: the legacy
        // description for 1.7.10 and the component for modern clients. Some
        // modern server-list renderers also read this field, and vanilla
        // clients simply ignore it.
        JsonArray legacyColors = null;
        try {
            legacyColors = LegacyMotdText.exactColors(raw1, raw2);
        } catch (Throwable failure) {
            // A broken/unsupported tag must never take down the status ping;
            // vanilla clients still get the legacy fallback.
            ModernUI.LOG.warn("MOTD exact-colour payload failed; falling back to legacy colours", failure);
        }
        return new Selection(legacy, description, legacyColors, icon, modernText);
    }

    private static String miniIcon(String configured) {
        File icons = MiniMotdConfig.iconsDirectory();
        if (icons == null || !icons.isDirectory()) {
            return null;
        }
        File[] pngs = icons.listFiles(
                (dir, name) -> name != null && name.toLowerCase(Locale.ROOT).endsWith(".png"));
        if (pngs == null || pngs.length == 0) {
            return null;
        }
        if (configured == null || configured.isEmpty() || "random".equalsIgnoreCase(configured)) {
            return dataUri(pngs[ThreadLocalRandom.current().nextInt(pngs.length)]);
        }
        String name = configured.toLowerCase(Locale.ROOT).endsWith(".png")
                ? configured
                : configured + ".png";
        return dataUri(new File(icons, name));
    }

    private static String dataUri(File file) {
        if (file == null || !file.isFile()) {
            return null;
        }
        long stamp = file.lastModified();
        if (cachedIcon != null && file.getAbsolutePath().equals(cachedIconPath) && stamp == cachedIconStamp) {
            return cachedIcon;
        }
        try {
            java.awt.image.BufferedImage image = ImageIO.read(file);
            if (image == null || image.getWidth() != 64 || image.getHeight() != 64) {
                ModernUI.LOG.warn("MOTD 图标必须是 64x64 PNG: {}", file);
                return null;
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", output);
            cachedIcon = "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());
            cachedIconPath = file.getAbsolutePath();
            cachedIconStamp = stamp;
            return cachedIcon;
        } catch (Throwable t) {
            ModernUI.LOG.warn("读取 MOTD 图标失败: {}", file, t);
            return null;
        }
    }

    private static final class Selection {

        private final String legacyText;
        private final JsonObject description;
        private final JsonArray legacyColors;
        private final String icon;
        private final String modernText;

        Selection(String legacyText, JsonObject description, JsonArray legacyColors, String icon, String modernText) {
            this.legacyText = legacyText;
            this.description = description;
            this.legacyColors = legacyColors;
            this.icon = icon;
            this.modernText = modernText;
        }
    }
}
