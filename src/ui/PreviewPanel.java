package ui;

import core.Params;
import ui.page.BenchmarkAnalysisPage;
import ui.page.LivePreviewPage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PreviewPanel extends JPanel {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);

    private final JLabel tabLiveLabel;
    private final JLabel tabBenchLabel;
    private boolean isBenchmarkRunning = false;

    private final LivePreviewPage livePreviewPage;
    private final BenchmarkAnalysisPage benchmarkAnalysisPage;

    public PreviewPanel(Params params) {
        setBackground(new Color(0x1E1E1E));
        setBorder(BorderFactory.createLineBorder(Color.WHITE));
        setLayout(new BorderLayout());

        // CUSTOM HEADER SWITCHER
        JPanel headerPanel = new JPanel(new GridLayout(1, 2));
        headerPanel.setBackground(new Color(0x252526));
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x3E3E42)));

        tabLiveLabel = createTabLabel("LIVE PREVIEW", true);
        tabBenchLabel = createTabLabel("BENCHMARK & ANALYSIS", false);

        tabLiveLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isBenchmarkRunning) switchTab("LIVE");
            }
        });

        tabBenchLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isBenchmarkRunning) switchTab("BENCH");
            }
        });

        headerPanel.add(tabLiveLabel);
        headerPanel.add(tabBenchLabel);
        add(headerPanel, BorderLayout.NORTH);

        // PAGES
        livePreviewPage = new LivePreviewPage(params);
        benchmarkAnalysisPage = new BenchmarkAnalysisPage(running -> {
            this.isBenchmarkRunning = running;
            tabLiveLabel.setEnabled(!running);
        });

        contentCards.add(livePreviewPage, "LIVE");
        contentCards.add(benchmarkAnalysisPage, "BENCH");
        add(contentCards, BorderLayout.CENTER);
    }

    private JLabel createTabLabel(String text, boolean active) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        lbl.setForeground(active ? Color.WHITE : new Color(0x777777));
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return lbl;
    }

    private void switchTab(String tabName) {
        cardLayout.show(contentCards, tabName);
        tabLiveLabel.setForeground("LIVE".equals(tabName) ? Color.WHITE : new Color(0x777777));
        tabBenchLabel.setForeground("BENCH".equals(tabName) ? Color.WHITE : new Color(0x777777));

        if ("LIVE".equals(tabName)) {
            livePreviewPage.resumeRender();
        } else {
            livePreviewPage.pauseRender();
        }
    }
}