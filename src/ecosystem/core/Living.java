package ecosystem.core;

import ecosystem.world.World;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public abstract class Living implements Observable, Reproducible {
    protected double energy;
    protected Position position;
    protected double energyTrans;
    protected double reproRate;
    protected double naturalDeathRate;
    protected double spawnEnergyCost;

    protected Living(double energy, Position position) {
        this.energy = energy;
        this.position = Objects.requireNonNull(position, "position");
    }

    public double getEnergy() {
        return energy;
    }

    public void setEnergy(double energy) {
        this.energy = energy;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    public double getEnergyTrans() {
        return energyTrans;
    }

    public void setEnergyTrans(double energyTrans) {
        this.energyTrans = energyTrans;
    }

    public double getReproRate() {
        return reproRate;
    }

    public void setReproRate(double reproRate) {
        this.reproRate = reproRate;
    }

    public double getNaturalDeathRate() {
        return naturalDeathRate;
    }

    public void setNaturalDeathRate(double naturalDeathRate) {
        this.naturalDeathRate = naturalDeathRate;
    }

    public double getSpawnEnergyCost() {
        return spawnEnergyCost;
    }

    public void setSpawnEnergyCost(double spawnEnergyCost) {
        this.spawnEnergyCost = spawnEnergyCost;
    }

    public boolean isDead() {
        return energy <= 0;
    }

    public abstract void update(World world);

    @Override
    public abstract Living spawn(World world);

    @Override
    public abstract boolean canReproduce();

    @Override
    public String getDisplayInfo() {
        return getSpeciesName() + "@" + position.getX() + "," + position.getY() + " energy=" + energy;
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("energy", energy);
        stats.put("x", position.getX());
        stats.put("y", position.getY());
        stats.put("reproRate", reproRate);
        stats.put("naturalDeathRate", naturalDeathRate);
        return stats;
    }
}
