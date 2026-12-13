package ui;
import javax.swing.*;
import java.awt.*;
import ui.page.*;
import core.Params;

public class ControlPanel extends JPanel {
    public ControlPanel(Params params) {
        setBackground(new Color(0x1E1E1E));
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(500,0));

        //Tab
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(1, 1, 1, 1));
        UIManager.put("TabbedPane.tabAreaInsets", new Insets(0, 0, 0, 0));
        UIManager.put("TabbedPane.light", Color.WHITE);
        UIManager.put("TabbedPane.highlight", Color.WHITE);
        UIManager.put("TabbedPane.shadow", Color.WHITE);
        UIManager.put("TabbedPane.darkShadow", Color.WHITE);
        UIManager.put("TabbedPane.borderHightlightColor", Color.WHITE);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        UIManager.put("TabbedPane.selectedTabPadInsets", new Insets(0, 0, 0, 0)); 
        
        JTabbedPane tabFeature = new JTabbedPane();
        tabFeature.setBackground(new Color(30, 30, 30));
        tabFeature.addTab("Wave", new WavePage(params));
        tabFeature.addTab("Particle", new ParticlePage(params));

        tabFeature.addTab("etc", new JPanel(){{ setBackground(Color.WHITE); }});

        tabFeature.addChangeListener(e -> {
            int idx = tabFeature.getSelectedIndex();
            for (int i = 0; i < tabFeature.getTabCount(); i++) {
                tabFeature.setForegroundAt(i, i == idx ? Color.BLACK : Color.WHITE);
            }
            if (idx == 0) params.setActiveEffect("WAVE");
            else if (idx == 1) params.setActiveEffect("PARTICLE");
        });


        add(tabFeature);

    }

}