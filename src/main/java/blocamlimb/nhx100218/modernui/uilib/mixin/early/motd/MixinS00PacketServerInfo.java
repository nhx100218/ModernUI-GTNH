package blocamlimb.nhx100218.modernui.uilib.mixin.early.motd;

import java.io.IOException;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.network.internal.FMLNetworkHandler;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import blocamlimb.nhx100218.modernui.server.RgbStatusPacket;
import blocamlimb.nhx100218.modernui.server.ServerMotdService;
import blocamlimb.nhx100218.modernui.uilib.MyMod;

/**
 * Writes the colour-enhanced MOTD JSON directly into the status packet.
 *
 * <p>Modern clients get the 1.16+ RGB component. Legacy clients keep the plain
 * {@code IChatComponent} description and receive exact per-glyph colours in a
 * separate {@code modernui_rgb} field that vanilla ignores. Keeping the extra
 * data out of the description means the vanilla server-list ping path stays
 * untouched and cannot be broken by long {@code §} payloads.</p>
 */
@Mixin(S00PacketServerInfo.class)
public abstract class MixinS00PacketServerInfo implements RgbStatusPacket {

    @Shadow
    private ServerStatusResponse field_149296_b;

    @Unique
    private JsonObject modernui$rgbDescription;

    @Unique
    private JsonArray modernui$legacyColors;

    @Unique
    private static long modernui$lastWriteLog;

    @Unique
    @Override
    public void modernui$setRgbDescription(JsonObject description) {
        modernui$rgbDescription = description;
    }

    @Unique
    @Override
    public void modernui$setLegacyColors(JsonArray colors) {
        modernui$legacyColors = colors;
    }

    @Inject(method = "writePacketData", at = @At("HEAD"), cancellable = true)
    private void modernui$writeColourDescription(PacketBuffer data, CallbackInfo callbackInfo) throws IOException {
        JsonObject rgb = modernui$rgbDescription;
        if (rgb == null) {
            rgb = ServerMotdService.directDescription(field_149296_b);
        }
        JsonArray legacyColors = modernui$legacyColors;
        if (legacyColors == null) {
            legacyColors = ServerMotdService.legacyColors(field_149296_b);
        }
        long now = System.currentTimeMillis();
        boolean log = now - modernui$lastWriteLog > 5000L;
        if (log) {
            modernui$lastWriteLog = now;
            MyMod.LOG.info("MOTD packet mixin: rgb={} legacy={} packet={}",
                    Boolean.valueOf(rgb != null), Boolean.valueOf(legacyColors != null),
                    Integer.valueOf(System.identityHashCode(this)));
        }
        if (rgb != null) {
            // Modern clients: let the normal ServerStatusResponse serializer run.
            // MixinServerStatusResponseSerializer replaces `description` with the
            // RGB component there. The old packet-level manual JSON was needed
            // for legacy clients but made some 1.16+ clients ignore the MOTD.
            return;
        }
        if (legacyColors == null) {
            return;
        }

        JsonObject json = new JsonObject();
        IChatComponent description = field_149296_b == null ? null : field_149296_b.func_151317_a();
        JsonElement legacyDescription = description == null
                ? new JsonParser().parse("\"\"")
                : new JsonParser().parse(IChatComponent.Serializer.func_150696_a(description));
        json.add("description", legacyDescription);

        ServerStatusResponse.PlayerCountData players = field_149296_b == null
                ? null : field_149296_b.func_151318_b();
        if (players != null) {
            JsonObject playerJson = new JsonObject();
            playerJson.addProperty("max", Integer.valueOf(players.func_151332_a()));
            playerJson.addProperty("online", Integer.valueOf(players.func_151333_b()));
            GameProfile[] sample = players.func_151331_c();
            if (sample != null && sample.length > 0) {
                JsonArray sampleJson = new JsonArray();
                for (GameProfile profile : sample) {
                    if (profile == null) {
                        continue;
                    }
                    JsonObject entry = new JsonObject();
                    entry.addProperty("id", profile.getId() == null ? "" : profile.getId().toString());
                    entry.addProperty("name", profile.getName() == null ? "" : profile.getName());
                    sampleJson.add(entry);
                }
                playerJson.add("sample", sampleJson);
            }
            json.add("players", playerJson);
        }

        ServerStatusResponse.MinecraftProtocolVersionIdentifier version = field_149296_b == null
                ? null : field_149296_b.func_151322_c();
        if (version != null) {
            JsonObject versionJson = new JsonObject();
            versionJson.addProperty("name", version.func_151303_a());
            versionJson.addProperty("protocol", Integer.valueOf(version.func_151304_b()));
            json.add("version", versionJson);
        }

        String favicon = field_149296_b == null ? null : field_149296_b.func_151316_d();
        if (favicon != null) {
            json.addProperty("favicon", favicon);
        }
        if (legacyColors != null) {
            json.add("modernui_rgb", legacyColors);
        }
        // Vanilla's serializer adds this in the Forge patch. Our manual JSON
        // must add it too, otherwise the server list labels an FML server as
        // "Vanilla" and Forge cannot compare the mod list.
        try {
            FMLNetworkHandler.enhanceStatusQuery(json);
        } catch (Throwable failure) {
            MyMod.LOG.warn("Could not add the FML modinfo field to the status response", failure);
            modernui$addModInfoFallback(json);
        }

        ServerMotdService.fitStatusJson(json, true);
        callbackInfo.cancel();
        String text = json.toString();
        data.writeStringToBuffer(text);
        if (log) {
            MyMod.LOG.info("MOTD packet: wrote {} status component ({} chars, {} bytes)",
                    legacyColors != null ? "legacy+exact" : "RGB",
                    Integer.valueOf(text.length()), Integer.valueOf(ServerMotdService.utf8Length(text)));
        }
    }

    @Unique
    private static void modernui$addModInfoFallback(JsonObject json) {
        try {
            JsonObject modInfo = new JsonObject();
            modInfo.addProperty("type", "FML");
            JsonArray modList = new JsonArray();
            for (cpw.mods.fml.common.ModContainer mod : cpw.mods.fml.common.Loader.instance().getActiveModList()) {
                JsonObject entry = new JsonObject();
                entry.addProperty("modid", mod.getModId());
                entry.addProperty("version", mod.getVersion());
                modList.add(entry);
            }
            modInfo.add("modList", modList);
            json.add("modinfo", modInfo);
        } catch (Throwable failure) {
            MyMod.LOG.warn("Could not build the fallback FML modinfo field", failure);
        }
    }
}
