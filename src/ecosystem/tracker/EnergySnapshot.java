package ecosystem.tracker;

public record EnergySnapshot(
        int tick,
        double totalEnergy,
        double plantEnergy,
        double herbivoreEnergy,
        double carnivoreEnergy
) {}
