package ecosystem.gui;

import ecosystem.world.SimulationConfig;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Random;

public class SettingsPanel extends JPanel {
    private final JSpinner widthSpinner;
    private final JSpinner heightSpinner;
    private final JSpinner tpsSpinner;
    private final JSpinner seedSpinner;
    private final JSpinner plantsSpinner;
    private final JSpinner herbivoresSpinner;
    private final JSpinner carnivoresSpinner;

    public SettingsPanel() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Simulation Settings"));

        SimulationConfig defaults = SimulationConfig.defaultConfig();

        widthSpinner = new JSpinner(new SpinnerNumberModel(defaults.width(), 5, 200, 1));
        heightSpinner = new JSpinner(new SpinnerNumberModel(defaults.height(), 5, 200, 1));
        tpsSpinner = new JSpinner(new SpinnerNumberModel(defaults.ticksPerSecond(), 1, 120, 1));
        seedSpinner = new JSpinner(new SpinnerNumberModel(123, 0, Integer.MAX_VALUE, 1));
        plantsSpinner = new JSpinner(new SpinnerNumberModel(defaults.initialPlants(), 0, 20000, 10));
        herbivoresSpinner = new JSpinner(new SpinnerNumberModel(defaults.initialHerbivores(), 0, 20000, 1));
        carnivoresSpinner = new JSpinner(new SpinnerNumberModel(defaults.initialCarnivores(), 0, 20000, 1));

        int row = 0;
        row = addRow(row, "Width", widthSpinner);
        row = addRow(row, "Height", heightSpinner);
        row = addRow(row, "Ticks/sec", tpsSpinner);
        row = addRow(row, "Seed", seedSpinner);
        row = addRow(row, "Plants", plantsSpinner);
        row = addRow(row, "Herbivores", herbivoresSpinner);
        addRow(row, "Carnivores", carnivoresSpinner);
    }

    public SimulationConfig buildConfig() {
        int width = (Integer) widthSpinner.getValue();
        int height = (Integer) heightSpinner.getValue();
        int tps = (Integer) tpsSpinner.getValue();
        long seed = ((Number) seedSpinner.getValue()).longValue();
        int plants = (Integer) plantsSpinner.getValue();
        int herbivores = (Integer) herbivoresSpinner.getValue();
        int carnivores = (Integer) carnivoresSpinner.getValue();

        SimulationConfig base = SimulationConfig.defaultConfig();
        return new SimulationConfig(
                width,
                height,
                tps,
                new Random(seed),
                plants,
                herbivores,
                carnivores,
                base.plantEnergy(),
                base.plantNutritionalValue(),
                base.plantEnergyTrans(),
                base.plantReproRate(),
                base.plantNaturalDeathRate(),
                base.plantSpawnEnergyCost(),
                base.herbivoreEnergy(),
                base.herbivoreNutritionalValue(),
                base.herbivoreEnergyTrans(),
                base.herbivoreReproRate(),
                base.herbivoreNaturalDeathRate(),
                base.herbivoreSpawnEnergyCost(),
                base.herbivoreSenseRadius(),
                base.herbivoreHungerThreshold(),
                base.carnivoreEnergy(),
                base.carnivoreHungerThreshold(),
                base.carnivoreEnergyTrans(),
                base.carnivoreReproRate(),
                base.carnivoreNaturalDeathRate(),
                base.carnivoreSpawnEnergyCost(),
                base.carnivoreSenseRadius()
        );
    }

    private int addRow(int row, String labelText, JSpinner spinner) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.insets = new Insets(4, 8, 4, 8);
        labelConstraints.anchor = GridBagConstraints.LINE_START;
        add(new JLabel(labelText), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.insets = new Insets(4, 8, 4, 8);
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.weightx = 1;
        add(spinner, fieldConstraints);

        return row + 1;
    }
}
