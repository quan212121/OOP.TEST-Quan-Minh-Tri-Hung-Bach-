package ecosystem.world;

import ecosystem.core.Position;
import ecosystem.model.Carnivore;
import ecosystem.model.Herbivore;
import ecosystem.model.Plant;

public interface Scenario {
    World createWorld(SimulationConfig config);

    static Scenario defaultScenario() {
        return new DefaultScenario();
    }

    final class DefaultScenario implements Scenario {
        @Override
        public World createWorld(SimulationConfig config) {
            World world = new World(config.width(), config.height(), config.random());

            for (int i = 0; i < config.initialPlants(); i++) {
                Position p = config.randomEmptyPosition(world);
                if (p == null) {
                    break;
                }
                Plant plant = new Plant(config.plantEnergy(), p, config.plantNutritionalValue());
                plant.setEnergyTrans(config.plantEnergyTrans());
                plant.setNaturalDeathRate(config.plantNaturalDeathRate());
                plant.setReproRate(config.plantReproRate());
                plant.setSpawnEnergyCost(config.plantSpawnEnergyCost());
                world.addLiving(plant);
            }

            for (int i = 0; i < config.initialHerbivores(); i++) {
                Position p = config.randomEmptyPosition(world);
                if (p == null) {
                    break;
                }
                Herbivore herbivore = new Herbivore(config.herbivoreEnergy(), p, config.herbivoreNutritionalValue());
                herbivore.setEnergyTrans(config.herbivoreEnergyTrans());
                herbivore.setNaturalDeathRate(config.herbivoreNaturalDeathRate());
                herbivore.setReproRate(config.herbivoreReproRate());
                herbivore.setSpawnEnergyCost(config.herbivoreSpawnEnergyCost());
                herbivore.setSenseRadius(config.herbivoreSenseRadius());
                herbivore.setHungerThreshold(config.herbivoreHungerThreshold());
                world.addLiving(herbivore);
            }

            for (int i = 0; i < config.initialCarnivores(); i++) {
                Position p = config.randomEmptyPosition(world);
                if (p == null) {
                    break;
                }
                Carnivore carnivore = new Carnivore(config.carnivoreEnergy(), p, config.carnivoreHungerThreshold());
                carnivore.setEnergyTrans(config.carnivoreEnergyTrans());
                carnivore.setNaturalDeathRate(config.carnivoreNaturalDeathRate());
                carnivore.setReproRate(config.carnivoreReproRate());
                carnivore.setSpawnEnergyCost(config.carnivoreSpawnEnergyCost());
                carnivore.setSenseRadius(config.carnivoreSenseRadius());
                world.addLiving(carnivore);
            }

            return world;
        }
    }
}
