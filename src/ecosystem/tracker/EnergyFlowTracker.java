package ecosystem.tracker;

import ecosystem.core.Living;
import ecosystem.core.WorldObserver;
import ecosystem.model.Carnivore;
import ecosystem.model.Herbivore;
import ecosystem.model.Plant;
import ecosystem.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EnergyFlowTracker implements WorldObserver {
    private final List<EnergySnapshot> snapshots = new ArrayList<>();
    private boolean enabled;
    private int tick;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void reset() {
        snapshots.clear();
        tick = 0;
    }

    public List<EnergySnapshot> getSnapshots() {
        return Collections.unmodifiableList(snapshots);
    }

    public EnergySnapshot getLatest() {
        if (snapshots.isEmpty()) {
            return new EnergySnapshot(0, 0, 0, 0, 0);
        }
        return snapshots.get(snapshots.size() - 1);
    }

    @Override
    public void onWorldUpdated(World world) {
        if (!enabled) {
            return;
        }

        double plantEnergy = 0;
        double herbivoreEnergy = 0;
        double carnivoreEnergy = 0;

        for (Living living : world.getLivings()) {
            if (living instanceof Plant) {
                plantEnergy += living.getEnergy();
            } else if (living instanceof Herbivore) {
                herbivoreEnergy += living.getEnergy();
            } else if (living instanceof Carnivore) {
                carnivoreEnergy += living.getEnergy();
            }
        }

        double total = plantEnergy + herbivoreEnergy + carnivoreEnergy;
        snapshots.add(new EnergySnapshot(tick, total, plantEnergy, herbivoreEnergy, carnivoreEnergy));
        tick++;
    }
}
