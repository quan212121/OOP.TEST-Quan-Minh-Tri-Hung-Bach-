package ecosystem.world;

import ecosystem.core.Position;

import java.util.Random;

public record SimulationConfig(
        int width,
        int height,
        int ticksPerSecond,
        Random random,
        int initialPlants,
        int initialHerbivores,
        int initialCarnivores,
        double plantEnergy,
        int plantNutritionalValue,
        double plantEnergyTrans,
        double plantReproRate,
        double plantNaturalDeathRate,
        double plantSpawnEnergyCost,
        double herbivoreEnergy,
        int herbivoreNutritionalValue,
        double herbivoreEnergyTrans,
        double herbivoreReproRate,
        double herbivoreNaturalDeathRate,
        double herbivoreSpawnEnergyCost,
        int herbivoreSenseRadius,
        double herbivoreHungerThreshold,
        double carnivoreEnergy,
        double carnivoreHungerThreshold,
        double carnivoreEnergyTrans,
        double carnivoreReproRate,
        double carnivoreNaturalDeathRate,
        double carnivoreSpawnEnergyCost,
        int carnivoreSenseRadius
) {
    public SimulationConfig {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        if (ticksPerSecond <= 0) {
            throw new IllegalArgumentException("ticksPerSecond must be > 0");
        }
        if (random == null) {
            random = new Random();
        }
        if (initialPlants < 0 || initialHerbivores < 0 || initialCarnivores < 0) {
            throw new IllegalArgumentException("Initial populations must be >= 0");
        }
    }

    public static SimulationConfig defaultConfig() {
        return new SimulationConfig(
                30,
                20,
                10,
                new Random(),
                200,
                25,
                5,
                25,
                6,
                1,
                0.2,
                0.0002,
                4,
                60,
                10,
                1,
                0.04,
                0.0008,
                35,
                8,
                55,
                70,
                50,
                1,
                0.02,
                0.001,
                60,
                8
        );
    }

    public Position randomEmptyPosition(World world) {
        int attempts = width * height * 3;
        for (int i = 0; i < attempts; i++) {
            Position p = new Position(random.nextInt(width), random.nextInt(height));
            if (world.isCellEmpty(p)) {
                return p;
            }
        }
        return null;
    }
}
