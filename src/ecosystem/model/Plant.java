package ecosystem.model;

import ecosystem.core.Edible;
import ecosystem.core.Living;
import ecosystem.core.Position;
import ecosystem.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

public class Plant extends Living implements Edible {
    private final int nutritionalValue;

    public Plant(double energy, Position position, int nutritionalValue) {
        super(energy, position);
        this.nutritionalValue = nutritionalValue;
    }

    @Override
    public int getNutritionalValue() {
        return nutritionalValue;
    }

    @Override
    public boolean isEdibleBy(Living consumer) {
        return consumer instanceof Herbivore;
    }

    @Override
    public void update(World world) {
        energy -= 0.1;
    }

    @Override
    public Living spawn(World world) {
        if (energy <= spawnEnergyCost) {
            return null;
        }
        energy -= spawnEnergyCost;
        for (Position candidate : position.adjacentCells(world.getWidth(), world.getHeight())) {
            if (world.isCellEmpty(candidate)) {
                Plant child = new Plant(spawnEnergyCost, candidate, nutritionalValue);
                child.energyTrans = energyTrans;
                child.reproRate = reproRate;
                child.naturalDeathRate = naturalDeathRate;
                child.spawnEnergyCost = spawnEnergyCost;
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
        return "Plant";
    }

    @Override
    public String getDisplayInfo() {
        return getSpeciesName() + "@" + position.getX() + "," + position.getY() + " energy=" + energy;
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>(super.getStats());
        stats.put("nutritionalValue", nutritionalValue);
        return stats;
    }
}
