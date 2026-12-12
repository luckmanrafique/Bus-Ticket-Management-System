package util;

import java.awt.Font;
import java.util.ArrayList;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/** Makes every Swing component, including dialogs, use Times New Roman. */
public final class UIFont {
    public static final String NAME = "Times New Roman";

    private UIFont() {}

    public static void apply() {
        for (Object key : new ArrayList<>(UIManager.getLookAndFeelDefaults().keySet())) {
            Font font = UIManager.getFont(key);
            if (font != null) {
                UIManager.put(key, new FontUIResource(NAME, font.getStyle(), Math.max(font.getSize(), 13)));
            }
        }
    }
}
