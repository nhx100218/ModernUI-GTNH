package blocamlimb.modernui.server;

import java.nio.charset.StandardCharsets;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.server.MinecraftServer;

import com.google.gson.JsonObject;

import blocamlimb.modernui.ModernUI;
import cpw.mods.fml.common.Loader;

/**
 * Appends one MSPT/TPS line to ServerUtilities' custom tab.
 *
 * <p>ServerUtilities keeps its own header/footer configuration and sends it on
 * {@code SU|TabHF}. We read those values and re-send them with one extra footer
 * line, so the server's custom content is preserved. If ServerUtilities is not
 * installed the feature stays disabled.</p>
 */
public final class ServerTabService {

    public static final String CHANNEL = "SU|TabHF";
    public static final String SERVER_UTILITIES_MODID = "serverutilities";

    private static final long UPDATE_MS = 1000L;

    private static String lastPayload;
    private static long lastSendMs;
    private static boolean wasEnabled;
    private static boolean warnedMissing;

    private ServerTabService() {}

    public static boolean available() {
        return Loader.isModLoaded(SERVER_UTILITIES_MODID);
    }

    public static void tick() {
        if (!available()) {
            if (ServerFeatureConfig.tabEnabled && !warnedMissing) {
                warnedMissing = true;
                ModernUI.LOG.warn("服务端 tab 显示已启用，但未安装 ServerUtilities；该功能不会生效");
            }
            return;
        }
        if (!ServerFeatureConfig.tabEnabled) {
            if (wasEnabled) {
                // Restore ServerUtilities' own header/footer without our line.
                sendAll(readTabField("headerText"), readTabField("footerText"));
                wasEnabled = false;
                lastPayload = null;
            }
            return;
        }

        wasEnabled = true;
        long now = System.currentTimeMillis();
        if (now - lastSendMs < UPDATE_MS) {
            return;
        }
        String header = readTabField("headerText");
        String footer = appendLine(readTabField("footerText"), metricsLine());
        String payload = payload(header, footer);
        if (!payload.equals(lastPayload)) {
            sendAllJson(payload);
            lastPayload = payload;
        }
        lastSendMs = now;
    }

    public static void onPlayerLogin(EntityPlayerMP player) {
        if (!available() || !ServerFeatureConfig.tabEnabled || player == null) {
            return;
        }
        String header = readTabField("headerText");
        String footer = appendLine(readTabField("footerText"), metricsLine());
        sendJson(player, payload(header, footer));
    }

    public static void forceUpdate() {
        lastPayload = null;
        lastSendMs = 0L;
    }

    private static String appendLine(String footer, String line) {
        String base = footer == null ? "" : footer;
        if (base.isEmpty()) {
            return line;
        }
        return base + "\n" + line;
    }

    /**
     * TabTPS-style metrics line. The old implementation switched to dark green
     * exactly at the decimal point; TabTPS instead fades the colour character
     * by character from green to dark green across the whole number. ModernUI's
     * font pipeline understands {@code §x§r§r§g§g§b§b}, so emit an exact RGB
     * gradient instead of a two-tone split.
     */
    private static String metricsLine() {
        return "&7TPS: " + gradient(ServerMetrics.formatTps(), 0x55FF55, 0x00AA00)
                + "  &7MSPT: " + gradient(ServerMetrics.formatMspt(), 0x55FF55, 0x00AA00);
    }

    private static String gradient(String value, int from, int to) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        int length = value.length();
        StringBuilder out = new StringBuilder(length * 14);
        for (int i = 0; i < length; i++) {
            float t = length <= 1 ? 0.0F : (float) i / (float) (length - 1);
            appendHexColor(out, lerp(from, to, t));
            out.append(value.charAt(i));
        }
        return out.toString();
    }

    private static void appendHexColor(StringBuilder out, int rgb) {
        out.append('\u00a7').append('x');
        appendHexPair(out, (rgb >> 16) & 0xFF);
        appendHexPair(out, (rgb >> 8) & 0xFF);
        appendHexPair(out, rgb & 0xFF);
    }

    private static void appendHexPair(StringBuilder out, int value) {
        out.append('\u00a7').append(Character.forDigit((value >> 4) & 0xF, 16));
        out.append('\u00a7').append(Character.forDigit(value & 0xF, 16));
    }

    private static int lerp(int from, int to, float t) {
        int ar = (from >> 16) & 0xFF;
        int ag = (from >> 8) & 0xFF;
        int ab = from & 0xFF;
        int br = (to >> 16) & 0xFF;
        int bg = (to >> 8) & 0xFF;
        int bb = to & 0xFF;
        int r = Math.round((float) ar + t * (float) (br - ar));
        int g = Math.round((float) ag + t * (float) (bg - ag));
        int b = Math.round((float) ab + t * (float) (bb - ab));
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    private static int clamp(int value) {
        return value < 0 ? 0 : (value > 255 ? 255 : value);
    }

    /**
     * Reads a {@code ServerUtilitiesConfig.Tab} field without a compile-time
     * dependency on ServerUtilities.
     */
    private static String readTabField(String name) {
        try {
            Class<?> config = Class.forName("serverutils.ServerUtilitiesConfig", true,
                    ServerTabService.class.getClassLoader());
            Object tab = config.getField("tab").get(null);
            if (tab == null) {
                return "";
            }
            Object value = tab.getClass().getField(name).get(tab);
            return value == null ? "" : value.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String payload(String header, String footer) {
        JsonObject json = new JsonObject();
        json.addProperty("header", header == null ? "" : header);
        json.addProperty("footer", footer == null ? "" : footer);
        return json.toString();
    }

    private static void sendAll(String header, String footer) {
        sendAllJson(payload(header, footer));
    }

    private static void sendAllJson(String json) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<EntityPlayerMP> players = server.getConfigurationManager().playerEntityList;
        for (EntityPlayerMP player : players) {
            sendJson(player, json);
        }
    }

    private static void sendJson(EntityPlayerMP player, String json) {
        if (player == null || player.playerNetServerHandler == null) {
            return;
        }
        player.playerNetServerHandler.sendPacket(
                new S3FPacketCustomPayload(CHANNEL, json.getBytes(StandardCharsets.UTF_8)));
    }
}
