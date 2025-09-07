package sidly.build_maker.UI;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.function.Supplier;

public class DynamicTooltip {
    public static void attach(JComponent comp, Supplier<String> supplier) {
        comp.setToolTipText(" "); // enable Swing tooltips
        comp.putClientProperty("tooltipSupplier", supplier);

        // Override tooltip fetching dynamically
        comp.addMouseMotionListener(new MouseMotionAdapter() {
            @SuppressWarnings("unchecked")
            @Override
            public void mouseMoved(MouseEvent e) {
                ToolTipManager.sharedInstance().setInitialDelay(100);
                comp.setToolTipText(((Supplier<String>) comp.getClientProperty("tooltipSupplier")).get());
            }
        });
    }
}
