package blocamlimb.nhx100218.modernui.uilib.client.motd;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;

import net.minecraft.client.gui.FontRenderer;

import blocamlimb.nhx100218.modernui.uilib.font.FontService;
import blocamlimb.nhx100218.modernui.uilib.font.api.DefaultFontRendererAdapter;
import blocamlimb.nhx100218.modernui.uilib.ui.text.TextContentMode;

/**
 * Draws the server-list MOTD with per-glyph colours when the font runtime is
 * available. The font pipeline keeps per-call colours on both the GL and SDL
 * GPU backends, so the gradient is no longer limited to OpenGL.
 *
 * <p>The whole line is emitted as one rich-text call. Drawing glyph by glyph
 * added a fresh inter-character gap for every call, which made 1.7.10 MOTDs
 * look much wider than the 26.3 component renderer.</p>
 */
public final class MotdGradientRenderer {

    private MotdGradientRenderer() {}

    public static boolean shouldReplace(String motd) {
        return MotdGradient.hasMarker(motd) && MotdGradient.hasVisibleText(motd) && canRenderGradient();
    }

    public static boolean shouldReplace(String motd, JsonArray exactColors) {
        return (exactColors != null && exactColors.size() > 0
                ? MotdGradient.hasMarker(motd)
                : MotdGradient.hasMarker(motd) && MotdGradient.hasVisibleText(motd))
                && canRenderGradient();
    }

    private static volatile Boolean renderSupported;

    public static boolean canRenderGradient() {
        Boolean cached = renderSupported;
        if (cached == null) {
            cached = Boolean.valueOf(FontService.isRenderRuntimeSupportedOnThisSide());
            renderSupported = cached;
        }
        return cached.booleanValue();
    }

    public static boolean draw(FontRenderer font, String motd, int x, int y, int maxWidth, int maxLines) {
        return draw(font, motd, null, x, y, maxWidth, maxLines);
    }

    public static boolean draw(FontRenderer font, String motd, JsonArray exactColors,
            int x, int y, int maxWidth, int maxLines) {
        List<MotdGradient.Glyph> glyphs = MotdGradient.parse(motd, exactColors);
        if (glyphs.isEmpty()) {
            return false;
        }
        DefaultFontRendererAdapter adapter = DefaultFontRendererAdapter.getInstance();
        if (adapter == null) {
            return false;
        }
        int line = 0;
        int lineY = y;
        boolean drew = false;
        List<MotdGradient.Glyph> lineGlyphs = new ArrayList<MotdGradient.Glyph>();
        StringBuilder plain = new StringBuilder();
        for (MotdGradient.Glyph glyph : glyphs) {
            if (glyph.codePoint == '\n') {
                if (lineGlyphs.isEmpty()) {
                    if (++line >= maxLines) {
                        break;
                    }
                    lineY += font.FONT_HEIGHT;
                    continue;
                }
                drew |= drawLine(adapter, lineGlyphs, x, lineY);
                lineGlyphs.clear();
                plain.setLength(0);
                if (++line >= maxLines) {
                    break;
                }
                lineY += font.FONT_HEIGHT;
                continue;
            }
            String character = new String(Character.toChars(glyph.codePoint));
            plain.append(character);
            if (!lineGlyphs.isEmpty() && font.getStringWidth(plain.toString()) > maxWidth) {
                drew |= drawLine(adapter, lineGlyphs, x, lineY);
                lineGlyphs.clear();
                plain.setLength(0);
                plain.append(character);
                if (++line >= maxLines) {
                    break;
                }
                lineY += font.FONT_HEIGHT;
            }
            lineGlyphs.add(glyph);
        }
        if (!lineGlyphs.isEmpty() && line < maxLines) {
            drew |= drawLine(adapter, lineGlyphs, x, lineY);
        }
        return drew;
    }

    private static boolean drawLine(DefaultFontRendererAdapter adapter, List<MotdGradient.Glyph> glyphs,
            int x, int y) {
        if (glyphs.isEmpty()) {
            return false;
        }
        StringBuilder rich = new StringBuilder(glyphs.size() * 24);
        for (MotdGradient.Glyph glyph : glyphs) {
            rich.append("<color=#").append(String.format(java.util.Locale.ROOT, "%06x", glyph.rgb)).append('>');
            if (glyph.bold) {
                rich.append("<b>");
            }
            if (glyph.italic) {
                rich.append("<i>");
            }
            if (glyph.underlined) {
                rich.append("<u>");
            }
            rich.appendCodePoint(glyph.codePoint);
            if (glyph.underlined) {
                rich.append("</u>");
            }
            if (glyph.italic) {
                rich.append("</i>");
            }
            if (glyph.bold) {
                rich.append("</b>");
            }
            rich.append("</color>");
        }
        adapter.drawString(rich.toString(), x, y, 0xFFFFFFFF, false, TextContentMode.RICH_TAGS);
        return true;
    }
}
