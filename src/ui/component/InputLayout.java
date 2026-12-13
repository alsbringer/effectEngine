package ui.component;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class InputLayout extends JPanel {

    public InputLayout() {
        setLayout(new BorderLayout());
        setOpaque(false);

        Border whiteLine = BorderFactory.createLineBorder(Color.WHITE, 1);
        Border padding = BorderFactory.createEmptyBorder(20, 20, 20, 20);
        setBorder(BorderFactory.createCompoundBorder(whiteLine, padding));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
    }
}
