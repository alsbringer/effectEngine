package ui.component;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class InputColor extends InputLayout {
    private Color currentColor;

    public InputColor(String labelText, Color initialColor, Consumer<Color> onColorChanged) {
        this.currentColor = initialColor;

        // Teks label di sebelah kiri
        JLabel label = new JLabel(labelText);
        label.setForeground(Color.WHITE);
        add(label, BorderLayout.WEST);

        // Kotak tombol warna di sebelah kanan
        JButton colorBtn = new JButton();
        colorBtn.setPreferredSize(new Dimension(50, 30));
        colorBtn.setBackground(currentColor);
        colorBtn.setOpaque(true);
        colorBtn.setBorderPainted(false);
        colorBtn.setFocusPainted(false);
        colorBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Munculkan dialog JColorChooser saat tombol diklik
                colorBtn.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "Pilih " + labelText, currentColor);
            if (chosen != null) {
                currentColor = chosen;
                colorBtn.setBackground(currentColor);
                if (onColorChanged != null) {
                    onColorChanged.accept(currentColor);
                }
            }
        });
        add(colorBtn, BorderLayout.EAST);

    }
}
