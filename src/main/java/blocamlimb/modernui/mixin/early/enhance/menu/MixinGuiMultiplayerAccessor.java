package blocamlimb.modernui.mixin.early.enhance.menu;

import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.ServerSelectionList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the server selection list to the arrow/reorder mixin. */
@Mixin(GuiMultiplayer.class)
public interface MixinGuiMultiplayerAccessor {

    @Accessor("field_146803_h")
    ServerSelectionList modernui$getServerSelectionList();
}
