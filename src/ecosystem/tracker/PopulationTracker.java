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

public class PopulationTracker implements WorldObserver {
    private final List<PopSnapshot> snapshots = new ArrayList<>();
    private boolean enabled;
    private int tick;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void reset() {
        snapshots.clear();
        tick = 0;
    }

    public List<PopSnapshot> getSnapshots() {
        return Collections.unmodifiableList(snapshots);
    }

    public PopSnapshot getLatest() {
        if (snapshots.isEmpty()) {
            return new PopSnapshot(0, 0, 0, 0);
        }
        return snapshots.get(snapshots.size() - 1);
    }

    @Override
    public void onWorldUpdated(World world) {
        if (!enabled) {
            return;
        }
        int plants = 0;
        int herbivores = 0;
        int carnivores = 0;

        for (Living living : world.getLivings()) {
            if (living instanceof Plant) {
                plants++;
            } else if (living instanceof Herbivore) {
                herbivores++;
            } else if (living instanceof Carnivore) {
                carnivores++;
            }
        }

        snapshots.add(new PopSnapshot(tick, plants, herbivores, carnivores));
        tick++;
    }
}
