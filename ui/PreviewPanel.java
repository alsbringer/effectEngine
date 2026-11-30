package ui;
import javax.swing.*;
import core.Params;
import ui.component.CanvasPanel;
import java.awt.*;

public class PreviewPanel extends JPanel {
    public PreviewPanel(Params params) {
        setBackground(new Color(0x1E1E1E));
        setBorder(BorderFactory.createLineBorder(Color.WHITE));
        setLayout(new BorderLayout());

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0x252526));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JLabel headerLabel = new JLabel("Preview Render", SwingConstants.CENTER);
        headerLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);


        // CANVAS
        CanvasPanel canvasPanel = new CanvasPanel(params);
        add(canvasPanel, BorderLayout.CENTER);
    }

    

}