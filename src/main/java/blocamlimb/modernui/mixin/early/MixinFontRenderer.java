package blocamlimb.modernui.mixin.early;

import java.util.List;

import blocamlimb.modernui.font.AngelicaBatchTextQueue;
import blocamlimb.modernui.font.FontRendererFallbackInvoker;
import blocamlimb.modernui.font.FontRendererFallbackInvoker.InvocationResult;
import blocamlimb.modernui.font.FontService;
import blocamlimb.modernui.font.api.DefaultFontRendererAdapter;
import blocamlimb.modernui.font.config.FontConfig;
import blocamlimb.modernui.font.event.FontReloadRequest;
import blocamlimb.modernui.font.glyph.VanillaUnicodeGlyphSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.IResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 原版字体渲染替换注入。
 */
@Mixin(value = FontRenderer.class, priority = 999)
public abstract class MixinFontRenderer {

    private static final FontRendererFallbackInvoker modernui$fontInvoker =
            FontRendererFallbackInvoker.getInstance();

    /**
     * Vanilla draws enchanting-table runes with the dedicated
     * {@link Minecraft#standardGalacticFontRenderer} (ascii_sga.png). That
     * renderer must keep the vanilla SGA glyph pipeline; replacing it with the
     * normal UI font turns the runes into readable words.
     */
    @Unique
    private boolean modernui$isGalacticFont() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc != null && mc.standardGalacticFontRenderer == (Object) this;
    }

    @Inject(method = "onResourceManagerReload", at = @At("RETURN"))
    public void onResourceManagerReload(IResourceManager resourceManager, CallbackInfo ci) {
        if (modernui$isGalacticFont()) {
            return;
        }
        VanillaUnicodeGlyphSource.clearCache();
        FontService.getInstance().reload(new FontReloadRequest("resource_manager_reload"));
        if (FontConfig.replaceOrigin) {
            modernui$fontInvoker.warmUpAdapterIfNeeded();
        }
    }

    @Inject(method = "drawSplitString", at = @At("HEAD"), cancellable = true)
    public void drawSplitString(String text, int x, int y, int wrapWidth, int textColor, CallbackInfo ci) {
        if (modernui$isGalacticFont()) {
            return;
        }
        if (modernui$fontInvoker.drawSplitString(text, x, y, wrapWidth, textColor)) {
            ci.cancel();
        }
    }

    @Inject(method = "drawString(Ljava/lang/String;III)I", at = @At("HEAD"), cancellable = true)
    public void drawString(String text, int x, int y, int color, CallbackInfoReturnable<Integer> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<Integer> result = modernui$fontInvoker.drawString(text, x, y, color, false);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
            // 接管即替换：handled 分支内显式 cancel，原版 renderString 不再执行；
            // 原版尾状态由 FontRendererFallbackInvoker.applyVanillaDrawStringTailState 幂等补齐。
            cir.cancel();
        }
    }

    @Inject(method = "drawString(Ljava/lang/String;IIIZ)I", at = @At("HEAD"), cancellable = true)
    public void drawString(String text, int x, int y, int color, boolean dropShadow, CallbackInfoReturnable<Integer> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<Integer> result = modernui$fontInvoker.drawString(text, x, y, color, dropShadow);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
            // 阴影变体同理：handled 分支内显式 cancel，避免原版 renderString 再执行一遍。
            cir.cancel();
        }
    }

    @Inject(method = "drawStringWithShadow", at = @At("HEAD"), cancellable = true)
    public void drawStringWithShadow(String text, int x, int y, int color, CallbackInfoReturnable<Integer> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<Integer> result = modernui$fontInvoker.drawString(text, x, y, color, true);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
            // drawStringWithShadow 原版嵌套 drawString(..., true)：外层不 cancel 则阴影+正文整条
            // 原版链路会继续执行，与 UILib 已有绘制叠加；handled 分支内显式 cancel 一刀切断。
            cir.cancel();
        }
    }

    // 度量注入点逐点结论：getStringWidth / listFormattedStringToWidth / splitStringWidth /
    // trimStringToWidth×2 均纯度量、无 GL 副作用，即使 handled 也只 setReturnValue、有意不 cancel——
    // 原版方法体执行无任何绘制输出，cancel 只会额外缩小与依赖原版体副作用的其他注入共存面。
    @Inject(method = "getStringWidth", at = @At("HEAD"), cancellable = true)
    public void getStringWidth(String text, CallbackInfoReturnable<Integer> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<Integer> result = modernui$fontInvoker.getStringWidth(text);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
        }
    }

    @Inject(method = "listFormattedStringToWidth", at = @At("HEAD"), cancellable = true)
    public void listFormattedStringToWidth(String text, int wrapWidth, CallbackInfoReturnable<List<String>> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<List<String>> result = modernui$fontInvoker.listFormattedStringToWidth(text, wrapWidth);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
        }
    }

    @Inject(method = "splitStringWidth", at = @At("HEAD"), cancellable = true)
    public void splitStringWidth(String text, int wrapWidth, CallbackInfoReturnable<Integer> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<Integer> result = modernui$fontInvoker.splitStringWidth(text, wrapWidth);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
        }
    }

    @Inject(method = "trimStringToWidth(Ljava/lang/String;I)Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
    public void trimStringToWidth(String text, int width, CallbackInfoReturnable<String> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<String> result = modernui$fontInvoker.trimStringToWidth(text, width);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
        }
    }

    @Inject(method = "trimStringToWidth(Ljava/lang/String;IZ)Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
    public void trimStringToWidth(String text, int width, boolean reverse, CallbackInfoReturnable<String> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        InvocationResult<String> result = modernui$fontInvoker.trimStringToWidth(text, width, reverse);
        if (result.isHandled()) {
            cir.setReturnValue(result.getValue());
        }
    }

    /**
     * Angelica routes its debug screen / F3 options text through this batched
     * method instead of drawString. Capture it for ModernUI and replay it after
     * the host geometry, otherwise the text stays on Angelica's bitmap font.
     */
    @Inject(method = "angelica$drawStringBatched(Ljava/lang/String;IIIZ)I",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    public void modernui$drawAngelicaBatched(String text, int x, int y, int color, boolean dropShadow,
            CallbackInfoReturnable<Integer> cir) {
        if (modernui$isGalacticFont()) {
            return;
        }
        if (!FontConfig.replaceOrigin || !AngelicaBatchTextQueue.shouldCapture()) {
            return;
        }
        AngelicaBatchTextQueue.queue(text, x, y, color, dropShadow);
        cir.setReturnValue(Integer.valueOf(DefaultFontRendererAdapter.getInstance().getStringWidth(text)));
        cir.cancel();
    }
}
