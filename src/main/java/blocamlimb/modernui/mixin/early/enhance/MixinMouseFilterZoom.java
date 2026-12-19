package blocamlimb.modernui.mixin.early.enhance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import blocamlimb.modernui.client.vanilla.ZoomMouseFilterExt;
import net.minecraft.util.MouseFilter;

/**
 * Lets zoom reset/opening a GUI clear Minecraft's mouse smoothing filters so
 * the camera does not keep drifting after zoom, ported from Angelica's
 * {@code MixinMouseFilter}. Registered only when Angelica is absent.
 */
@Mixin(MouseFilter.class)
public abstract class MixinMouseFilterZoom implements ZoomMouseFilterExt {

    @Shadow
    private float field_76336_a;

    @Shadow
    private float field_76334_b;

    @Shadow
    private float field_76335_c;

    @Override
    public void modernui$reset() {
        this.field_76336_a = 0.0F;
        this.field_76334_b = 0.0F;
        this.field_76335_c = 0.0F;
    }
}
