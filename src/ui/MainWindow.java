package ui;
import javax.swing.*;
import core.Params;

import java.awt.*;

public class MainWindow extends JFrame {
    public MainWindow() {
        Params params = new Params();
        // JFrame setup
        setTitle("Hello World");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Main Pane
        JPanel panelMain = new JPanel(new BorderLayout(10,10));
        setContentPane(panelMain);

        // Main Pane setup
        panelMain.setBackground(new Color(0x1E1E1E));
        panelMain.setBorder(BorderFactory.createEmptyBorder(40,40,40,40));

        // Add Control and View Pane
        panelMain.add(new ControlPanel(params), BorderLayout.WEST);
        panelMain.add(new PreviewPanel(params), BorderLayout.CENTER);
    }
}