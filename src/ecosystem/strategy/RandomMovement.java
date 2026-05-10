package ecosystem.strategy;

import ecosystem.core.MovementStrategy;
import ecosystem.core.Position;
import ecosystem.model.Animal;
import ecosystem.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomMovement implements MovementStrategy {
    @Override
    public void execute(Animal animal, World world) {
        Position current = animal.getPosition();
        List<Position> candidates = new ArrayList<>();
        for (Position next : current.adjacentCells(world.getWidth(), world.getHeight())) {
            if (world.isCellEmpty(next)) {
                candidates.add(next);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        Random random = world.getRandom();
        Position chosen = candidates.get(random.nextInt(candidates.size()));
        animal.setPosition(chosen);
        animal.setEnergy(animal.getEnergy() - 1);
    }
}
