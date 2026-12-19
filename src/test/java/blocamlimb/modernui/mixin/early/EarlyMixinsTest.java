package blocamlimb.modernui.mixin.early;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import cpw.mods.fml.relauncher.Side;

/**
 * Contract tests for the merged early mixin registration list.
 */
public class EarlyMixinsTest {

    @Test
    public void shouldNotReturnClientMixinsOnDedicatedServerSide() {
        List<String> mixins = EarlyMixins.buildMixinsForSide(Side.SERVER);

        Assert.assertTrue(mixins.contains("network.MixinNetHandlerPlayServer"));
        Assert.assertFalse(mixins.contains("network.MixinNetHandlerPlayClient"));
        Assert.assertFalse(mixins.contains("MixinFontRenderer"));
        Assert.assertFalse(mixins.contains("MixinMinecraftWorldLoadPump"));
        Assert.assertFalse(mixins.contains("MixinGuiScreenKeyboardIsolation"));
        Assert.assertFalse(mixins.contains("tesr.MixinAngelicaTesrBatchReplay"));
        Assert.assertFalse(mixins.contains("enhance.MixinGuiNewChat"));
        assertNoNameTagMixins(mixins);
    }

    @Test
    public void shouldReturnClientAndServerNetworkMixinsOnClientSide() {
        List<String> mixins = EarlyMixins.buildMixinsForSide(Side.CLIENT);

        Assert.assertTrue(mixins.contains("network.MixinNetHandlerPlayClient"));
        Assert.assertTrue(mixins.contains("network.MixinNetHandlerPlayServer"));
        Assert.assertTrue(mixins.contains("MixinMinecraftWorldLoadPump"));
        Assert.assertTrue(mixins.contains("MixinGuiScreenKeyboardIsolation"));
        assertGenericNameTagMixins(mixins);
        Assert.assertFalse(mixins.contains("nametag.MixinAngelicaPlayerNameTagReplay"));
        Assert.assertFalse(mixins.contains("tesr.MixinAngelicaTesrBatchReplay"));
        // The merged enhancement early mixins are loaded from the same config.
        Assert.assertTrue(mixins.contains("enhance.MixinGuiNewChat"));
        Assert.assertTrue(mixins.contains("enhance.MixinGuiSlotSmoothScroll"));
        // ModernUI owns zoom only when Angelica is absent.
        Assert.assertTrue(mixins.contains("enhance.MixinEntityRendererZoom"));
        Assert.assertTrue(mixins.contains("enhance.MixinMinecraftZoom"));
        Assert.assertTrue(mixins.contains("enhance.MixinMouseFilterZoom"));
    }

    @Test
    public void shouldAddEfrLoadingMixinsOnlyWhenEfrIsPresent() {
        List<String> withEfr = EarlyMixins.buildMixinsForSide(Side.CLIENT, false, true);
        Assert.assertTrue(withEfr.contains("etfuturum.MixinEfrLoadingScreenRenderer"));
        Assert.assertTrue(withEfr.contains("etfuturum.MixinEfrGuiLoadingBridge"));

        List<String> withoutEfr = EarlyMixins.buildMixinsForSide(Side.CLIENT, false, false);
        Assert.assertFalse(withoutEfr.contains("etfuturum.MixinEfrLoadingScreenRenderer"));
        Assert.assertFalse(withoutEfr.contains("etfuturum.MixinEfrGuiLoadingBridge"));
    }

    @Test
    public void shouldAddAngelicaGuardOnlyForClientWithAngelicaTweaker() {
        List<String> clientMixins = EarlyMixins.buildMixinsForSide(Side.CLIENT, true);
        assertGenericNameTagMixins(clientMixins);
        Assert.assertTrue(clientMixins.contains("nametag.MixinAngelicaPlayerNameTagReplay"));
        Assert.assertTrue("Angelica must install the TESR replay guard",
                clientMixins.contains("tesr.MixinAngelicaTesrBatchReplay"));
        // Angelica owns zoom when present; ModernUI's zoom hooks must be absent.
        Assert.assertFalse(clientMixins.contains("enhance.MixinEntityRendererZoom"));
        Assert.assertFalse(clientMixins.contains("enhance.MixinMinecraftZoom"));
        Assert.assertFalse(clientMixins.contains("enhance.MixinMouseFilterZoom"));

        List<String> serverMixins = EarlyMixins.buildMixinsForSide(Side.SERVER, true);
        assertNoNameTagMixins(serverMixins);
    }

    private static void assertGenericNameTagMixins(List<String> mixins) {
        Assert.assertTrue(mixins.contains("nametag.MixinEntityRendererPlayerNameTagPass"));
        Assert.assertTrue(mixins.contains("nametag.MixinRendererLivingEntityPlayerNameTag"));
        Assert.assertTrue(mixins.contains("nametag.MixinRenderPlayerScoreboardNameTag"));
    }

    private static void assertNoNameTagMixins(List<String> mixins) {
        Assert.assertFalse(mixins.contains("nametag.MixinEntityRendererPlayerNameTagPass"));
        Assert.assertFalse(mixins.contains("nametag.MixinRendererLivingEntityPlayerNameTag"));
        Assert.assertFalse(mixins.contains("nametag.MixinRenderPlayerScoreboardNameTag"));
        Assert.assertFalse(mixins.contains("nametag.MixinAngelicaPlayerNameTagReplay"));
        Assert.assertFalse(mixins.contains("tesr.MixinAngelicaTesrBatchReplay"));
    }
}
