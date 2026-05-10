package ecosystem.core;

import ecosystem.model.Animal;
import ecosystem.world.World;

public interface MovementStrategy {
    void execute(Animal animal, World world);
}
