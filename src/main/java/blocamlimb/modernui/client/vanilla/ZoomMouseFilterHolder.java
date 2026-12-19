package blocamlimb.modernui.client.vanilla;

/**
 * Implemented by the EntityRenderer zoom mixin so non-mixin code can reset
 * Minecraft's mouse smoothing filters when zoom is released or a GUI opens.
 */
public interface ZoomMouseFilterHolder {

    void modernui$resetMouseFilters();
}
