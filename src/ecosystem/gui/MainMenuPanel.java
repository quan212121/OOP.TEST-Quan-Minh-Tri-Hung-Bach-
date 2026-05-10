package ecosystem.gui;

import ecosystem.world.SimulationConfig;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class MainMenuPanel extends JPanel {
    public interface Listener {
        void onStartRequested(SimulationConfig config);

        void onHelpRequested();
    }

    private final SettingsPanel settingsPanel;

    public MainMenuPanel(Listener listener) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        settingsPanel = new SettingsPanel();
        add(settingsPanel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton start = new JButton("Start");
        JButton help = new JButton("Help");

        start.addActionListener(e -> listener.onStartRequested(settingsPanel.buildConfig()));
        help.addActionListener(e -> listener.onHelpRequested());

        buttons.add(help);
        buttons.add(start);
        add(buttons, BorderLayout.SOUTH);
    }
}
