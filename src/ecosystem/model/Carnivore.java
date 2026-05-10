package ecosystem.model;

import ecosystem.core.Living;
import ecosystem.core.Position;
import ecosystem.core.Predator;
import ecosystem.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

public class Carnivore extends Animal implements Predator {
    private final double hungerThreshold;

    public Carnivore(double energy, Position position, double hungerThreshold) {
        super(energy, position);
        this.hungerThreshold = hungerThreshold;
    }

    @Override
    public double getHungerThreshold() {
        return hungerThreshold;
    }

    @Override
    public Class<? extends Living> getPreyType() {
        return Herbivore.class;
    }

    @Override
    public Living spawn(World world) {
        if (energy <= spawnEnergyCost) {
            return null;
        }
        energy -= spawnEnergyCost;
        for (Position candidate : position.adjacentCells(world.getWidth(), world.getHeight())) {
            if (world.isCellEmpty(candidate)) {
                Carnivore child = new Carnivore(spawnEnergyCost, candidate, hungerThreshold);
                child.energyTrans = energyTrans;
                child.reproRate = reproRate;
                child.naturalDeathRate = naturalDeathRate;
                child.spawnEnergyCost = spawnEnergyCost;
                child.senseRadius = senseRadius;
                return child;
            }
        }
        return null;
    }

    @Override
    public boolean canReproduce() {
        return energy > spawnEnergyCost;
    }

    @Override
    public String getSpeciesName() {
        return "Carnivore";
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>(super.getStats());
        stats.put("senseRadius", senseRadius);
        stats.put("hungerThreshold", hungerThreshold);
        stats.put("preyType", getPreyType().getSimpleName());
        return stats;
    }
}
