package ecosystem.model;

import ecosystem.core.Edible;
import ecosystem.core.Living;
import ecosystem.core.Position;
import ecosystem.core.Predator;
import ecosystem.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

public class Herbivore extends Animal implements Edible {
    private final int nutritionalValue;

    public Herbivore(double energy, Position position, int nutritionalValue) {
        super(energy, position);
        this.nutritionalValue = nutritionalValue;
    }

    @Override
    public int getNutritionalValue() {
        return nutritionalValue;
    }

    @Override
    public boolean isEdibleBy(Living consumer) {
        if (!(consumer instanceof Predator predator)) {
            return false;
        }
        return predator.getPreyType().isAssignableFrom(getClass());
    }

    @Override
    public Living spawn(World world) {
        if (energy <= spawnEnergyCost) {
            return null;
        }
        energy -= spawnEnergyCost;
        for (Position candidate : position.adjacentCells(world.getWidth(), world.getHeight())) {
            if (world.isCellEmpty(candidate)) {
                Herbivore child = new Herbivore(spawnEnergyCost, candidate, nutritionalValue);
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
        return "Herbivore";
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>(super.getStats());
        stats.put("senseRadius", senseRadius);
        stats.put("nutritionalValue", nutritionalValue);
        return stats;
    }
}
