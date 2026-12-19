package blocamlimb.modernui.mixin.early.enhance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import blocamlimb.modernui.client.vanilla.ZoomState;
import net.minecraft.client.Minecraft;

/**
 * Captures mouse-wheel input while the zoom key is held, ported from
 * Angelica's {@code MixinMinecraft_Zoom}. Consuming the wheel prevents the
 * same scroll from switching the hotbar slot. Registered only when Angelica
 * is absent.
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraftZoom {

    @ModifyExpressionValue(method = "runTick",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I",
                    remap = false))
    private int modernui$captureMouseWheel(int original) {
        if (ZoomState.isZoomKeyPressed()) {
            ZoomState.modifyZoom(original);
            return 0;
        }
        return original;
    }
}
