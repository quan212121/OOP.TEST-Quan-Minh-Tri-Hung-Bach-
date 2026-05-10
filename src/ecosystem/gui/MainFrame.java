package ecosystem.gui;

import ecosystem.tracker.EnergyFlowTracker;
import ecosystem.tracker.PopulationTracker;
import ecosystem.world.Scenario;
import ecosystem.world.SimulationConfig;
import ecosystem.world.World;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import java.awt.BorderLayout;
import java.awt.CardLayout;

public class MainFrame extends JFrame implements MainMenuPanel.Listener {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final MainMenuPanel menuPanel = new MainMenuPanel(this);
    private final SimulationPanel simulationPanel = new SimulationPanel();
    private final ChartPanel chartPanel = new ChartPanel();

    private World world;
    private AnimationTimer timer;
    private PopulationTracker populationTracker;
    private EnergyFlowTracker energyFlowTracker;

    public MainFrame() {
        super("Ecosystem Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);

        JPanel simulationView = new JPanel(new BorderLayout(8, 8));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, simulationPanel, chartPanel);
        split.setResizeWeight(0.75);
        simulationView.add(split, BorderLayout.CENTER);

        simulationPanel.setOnBack(this::showMenu);

        root.add(menuPanel, "menu");
        root.add(simulationView, "sim");
        add(root);

        showMenu();
    }

    private void showMenu() {
        stopSimulation();
        cards.show(root, "menu");
    }

    private void startSimulation(SimulationConfig config) {
        stopSimulation();

        Scenario scenario = Scenario.defaultScenario();
        world = scenario.createWorld(config);

        populationTracker = new PopulationTracker();
        populationTracker.setEnabled(true);
        energyFlowTracker = new EnergyFlowTracker();
        energyFlowTracker.setEnabled(true);

        world.addObserver(populationTracker);
        world.addObserver(energyFlowTracker);

        simulationPanel.setWorld(world);
        simulationPanel.setPopulationTracker(populationTracker);
        world.addObserver(simulationPanel);

        chartPanel.setPopulationTracker(populationTracker);
        world.addObserver(chartPanel);

        timer = new AnimationTimer(config.ticksPerSecond(), world::update);
        simulationPanel.setAnimationTimer(timer);

        cards.show(root, "sim");
        timer.start();
    }

    private void stopSimulation() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        if (world != null) {
            if (populationTracker != null) {
                world.removeObserver(populationTracker);
            }
            if (energyFlowTracker != null) {
                world.removeObserver(energyFlowTracker);
            }
            world.removeObserver(simulationPanel);
            world.removeObserver(chartPanel);
            world = null;
        }
        populationTracker = null;
        energyFlowTracker = null;
    }

    @Override
    public void onStartRequested(SimulationConfig config) {
        startSimulation(config);
    }

    @Override
    public void onHelpRequested() {
        HelpPanel help = new HelpPanel();
        JDialog dialog = new JDialog(this, "Help", true);
        dialog.getContentPane().add(help);
        dialog.setSize(520, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
