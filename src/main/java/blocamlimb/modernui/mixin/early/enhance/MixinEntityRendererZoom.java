package blocamlimb.modernui.mixin.early.enhance;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import blocamlimb.modernui.client.vanilla.ZoomConfig;
import blocamlimb.modernui.client.vanilla.ZoomMouseFilterExt;
import blocamlimb.modernui.client.vanilla.ZoomMouseFilterHolder;
import blocamlimb.modernui.client.vanilla.ZoomState;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MouseFilter;

/**
 * Zoom FOV, sensitivity and cinematic-camera hooks, ported from Angelica's
 * {@code MixinEntityRenderer_Zoom}. Registered only when Angelica is absent.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRendererZoom implements ZoomMouseFilterHolder {

    @Shadow
    private MouseFilter mouseFilterXAxis;

    @Shadow
    private MouseFilter mouseFilterYAxis;

    @ModifyReturnValue(method = "getFOVModifier", at = @At("RETURN"))
    private float modernui$modifyFOV(float original) {
        final float current = ZoomState.current();
        return current > 1.0001F ? original / current : original;
    }

    @ModifyConstant(method = "updateCameraAndRender", constant = @Constant(floatValue = 8.0F), require = 0)
    private float modernui$modifyMouseSensitivity(float original) {
        if (ZoomState.isZoomKeyPressed()) {
            return original / (1.0F + 0.2F * (ZoomState.getZoom() - ZoomState.ZOOM_MIN));
        }
        return original;
    }

    @Redirect(method = { "updateRenderer", "updateCameraAndRender" },
            at = @At(value = "FIELD",
                    target = "Lnet/minecraft/client/settings/GameSettings;smoothCamera:Z",
                    opcode = Opcodes.GETFIELD),
            require = 0)
    private boolean modernui$checkZoomEnablement(GameSettings settings) {
        if (ZoomConfig.cinematic) {
            return settings.smoothCamera || ZoomState.isZoomedIn();
        }
        return settings.smoothCamera;
    }

    @Override
    public void modernui$resetMouseFilters() {
        reset(mouseFilterXAxis);
        reset(mouseFilterYAxis);
    }

    private static void reset(MouseFilter filter) {
        if (filter instanceof ZoomMouseFilterExt) {
            ((ZoomMouseFilterExt) filter).modernui$reset();
        }
    }
}
