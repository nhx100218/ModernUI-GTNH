package blocamlimb.modernui.config.ui.field;

import java.util.function.Supplier;

import blocamlimb.modernui.config.schema.FieldSpec;
import blocamlimb.modernui.config.ui.DraftSignalAdapter;
import blocamlimb.modernui.config.ui.theme.ConfigTheme;
import blocamlimb.modernui.ui.reactive.Effect;
import blocamlimb.modernui.ui.reactive.ReadableSignal;
import blocamlimb.modernui.ui.reactive.Signal;
import blocamlimb.modernui.ui.scene.form.FormFieldShell;
import blocamlimb.modernui.ui.scene.form.FormTheme;
import blocamlimb.modernui.ui.scene.form.FormThemes;
import blocamlimb.modernui.ui.scene.layout.AnchorRect;
import blocamlimb.modernui.ui.scene.layout.CrossAxisAlign;
import blocamlimb.modernui.ui.scene.layout.LogicalBox;
import blocamlimb.modernui.ui.scene.layout.MainAxisAlign;
import blocamlimb.modernui.ui.scene.layout.SceneGeometry;
import blocamlimb.modernui.ui.scene.node.Transform;
import blocamlimb.modernui.ui.scene.control.SceneTooltip;
import blocamlimb.modernui.ui.scene.node.SceneNode;
import blocamlimb.modernui.ui.scene.runtime.SceneRuntime;

/** Wraps FieldSpec/adapter signals into a field shell. */
public final class FieldShellBinder {

    private static boolean sRowMode;

    private FieldShellBinder() {
    }

    /** Config screen row mode: label/helper left, control right, no per-field card. */
    public static void setRowMode(boolean rowMode) {
        sRowMode = rowMode;
    }

    public static SceneNode build(SceneRuntime rt, FieldSpec spec, DraftSignalAdapter adapter,
                                  Supplier<SceneNode> controlFn) {
        if (sRowMode) {
            return buildRow(rt, spec, adapter, controlFn, -1);
        }
        String path = spec.path();
        return FormFieldShell.build(rt,
                FieldRenderSupport.labelOf(spec), spec.helper(),
                adapter.errorSignal(path), adapter.dirtySignal(path),
                controlFn);
    }

    public static SceneNode build(SceneRuntime rt, FieldSpec spec, DraftSignalAdapter adapter,
                                  Supplier<SceneNode> controlFn, int controlHeight) {
        if (sRowMode) {
            return buildRow(rt, spec, adapter, controlFn, controlHeight);
        }
        String path = spec.path();
        return FormFieldShell.build(rt,
                FieldRenderSupport.labelOf(spec), spec.helper(),
                adapter.errorSignal(path), adapter.dirtySignal(path),
                controlFn, controlHeight);
    }

    private static SceneNode buildRow(SceneRuntime rt, FieldSpec spec, DraftSignalAdapter adapter,
                                      Supplier<SceneNode> controlFn, int controlHeight) {
        String path = spec.path();
        ReadableSignal<FormTheme> themeSignal = FormThemes.resolve(rt);
        FormTheme theme = themeSignal.get();

        // MD3 list rows keep a single-line control at the trailing edge. Large
        // composite controls (string lists, structured lists) need the full
        // row width, with the label above the control.
        boolean wide = controlHeight > ConfigTheme.INPUT_HEIGHT;
        SceneNode row = wide ? SceneNode.column() : SceneNode.row();
        row.setFillParentWidth(true);
        row.setPadding(theme.cardPad());
        row.setGap(wide ? ConfigTheme.dp(8) : theme.cardPad());
        row.setCrossAxisAlign(wide ? CrossAxisAlign.STRETCH : CrossAxisAlign.CENTER);

        SceneNode left = SceneNode.column();
        left.setFlexGrow(wide ? 0 : 1);
        if (wide) {
            left.setFillParentWidth(true);
        }
        left.setGap(ConfigTheme.dp(2));
        left.setMainAxisAlign(MainAxisAlign.CENTER);

        SceneNode label = text(FieldRenderSupport.labelOf(spec), theme.textColor(), ConfigTheme.FONT_LABEL);
        label.setMaxTextWidth(ConfigTheme.dp(520));
        label.setMaxLines(1);
        label.setEllipsis(true);
        label.setHitTestable(true);
        rt.bindComputed(() -> Integer.valueOf(themeSignal.get().textColor()), label::setTextColor);
        left.appendChild(label);

        if (spec.helper() != null && !spec.helper().isEmpty()) {
            // ModernUI plain tooltip (core TooltipPopup): bodySmall text on the
            // Material 3 inverse surface, 4dp corners and 8/4dp padding.
            SceneTooltip.Style tooltipStyle = new SceneTooltip.Style(
                    ConfigTheme.SURFACE_INVERSE, ConfigTheme.ON_SURFACE_INVERSE,
                    ConfigTheme.dp(4), ConfigTheme.dp(8), ConfigTheme.dp(4),
                    ConfigTheme.dp(12));
            SceneTooltip.attach(rt, new SceneTooltip.Props(label,
                    Signal.create(spec.helper()), null, 350,
                    ConfigTheme.dp(420), 0, true, tooltipStyle));
        }

        SceneNode error = text("", theme.errorColor(), ConfigTheme.FONT_ERROR);
        error.setMaxTextWidth(ConfigTheme.dp(520));
        error.setMaxLines(2);
        error.setEllipsis(true);
        rt.bind(adapter.errorSignal(path), error::setText);
        rt.bindComputed(() -> Integer.valueOf(themeSignal.get().errorColor()), error::setTextColor);
        left.appendChild(error);

        SceneNode right = SceneNode.column();
        if (wide) {
            right.setFillParentWidth(true);
            right.setMainAxisAlign(MainAxisAlign.START);
            right.setCrossAxisAlign(CrossAxisAlign.START);
        } else {
            right.setPreferredWidth(ConfigTheme.dp(400));
            right.setMainAxisAlign(MainAxisAlign.CENTER);
            right.setCrossAxisAlign(CrossAxisAlign.END);
        }
        SceneNode control = controlFn.get();
        if (control != null) {
            if (controlHeight > 0) {
                // Material 3 dense field height for single-line controls; the
                // taller multi-line list viewports keep their own height.
                control.setPreferredHeight(Math.max(controlHeight, ConfigTheme.INPUT_HEIGHT));
            }
            if (wide) {
                control.setFillParentWidth(true);
            }
            right.appendChild(control);
        }

        row.appendChild(left);
        row.appendChild(right);
        if (!wide) {
            rt.bind(rt.layoutDoneSignal(), epoch -> Effect.untrack(() -> {
                LogicalBox viewport = rt.logicalBox().get();
                if (!viewport.isPresent()) {
                    right.setTransform(Transform.translate(0.0f, 0.0f));
                    return;
                }
                AnchorRect box = SceneGeometry.absoluteBox(control, 0, 0);
                int maxRight = maxRight(control, 0, 0);
                int overflow = maxRight - (viewport.widthPx() - ConfigTheme.dp(8));
                int shift = Math.min(Math.max(0, overflow),
                        Math.max(0, box.getX() - ConfigTheme.dp(8)));
                right.setTransform(Transform.translate(-shift, 0.0f));
            }));
        }
        return row;
    }

    private static int maxRight(SceneNode node, int rootX, int rootY) {
        AnchorRect box = SceneGeometry.absoluteBox(node, rootX, rootY);
        int right = box.getX() + box.getWidth();
        for (SceneNode child : node.__getChildren()) {
            right = Math.max(right, maxRight(child, rootX, rootY));
        }
        return right;
    }
    private static SceneNode text(String value, int color, int fontSize) {
        SceneNode node = new SceneNode();
        node.setText(value);
        node.setFontSize(fontSize);
        node.setTextColor(color);
        node.setHitTestable(false);
        return node;
    }
}