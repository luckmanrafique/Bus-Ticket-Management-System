package util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;

/** Sets every piece of text inside a panel to black. */
public final class BlackText {
    private BlackText() {}

    public static void apply(Component component) {
        component.setForeground(Color.BLACK);
        if (component instanceof JTable table) {
            // A light highlight keeps black text readable on the selected row
            table.setSelectionBackground(new Color(184, 212, 245));
            table.setSelectionForeground(Color.BLACK);
            table.getTableHeader().setForeground(Color.BLACK);
        }
        if (component instanceof JComponent c && c.getBorder() instanceof TitledBorder border) {
            border.setTitleColor(Color.BLACK);
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                apply(child);
            }
        }
    }
}
