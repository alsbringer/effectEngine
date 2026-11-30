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

        // JPanel
        JPanel panelMain = new JPanel(new BorderLayout(10,10));
        setContentPane(panelMain);

        // JPanel setup
        panelMain.setBackground(new Color(0x1E1E1E));
        panelMain.setBorder(BorderFactory.createEmptyBorder(40,40,40,40));

        panelMain.add(new ControlPanel(params), BorderLayout.WEST);
        panelMain.add(new PreviewPanel(params), BorderLayout.CENTER);

        

    
    }
}