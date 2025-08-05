package util;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

public class Utils {

    private static final Pattern YT_PATTERN = Pattern.compile("^(https?://)?(www\\.)?(youtube\\.com|youtu\\.be)/.+$");

    public static boolean isValidURL(String url) {
        return YT_PATTERN.matcher(url).matches();
    }

    public static void showError(JFrame parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void updateComponentTheme(Component component, Color bg, Color fg) {
        component.setBackground(bg);
        component.setForeground(fg);

        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                updateComponentTheme(child, bg, fg);
            }
        }
    }
}
