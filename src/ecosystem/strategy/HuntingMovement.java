package ecosystem.strategy;

import ecosystem.core.Edible;
import ecosystem.core.Living;
import ecosystem.core.MovementStrategy;
import ecosystem.core.Position;
import ecosystem.model.Animal;
import ecosystem.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HuntingMovement implements MovementStrategy {
    @Override
    public void execute(Animal animal, World world) {
        Position current = animal.getPosition();
        Living nearestTarget = findNearestTarget(animal, world);
        if (nearestTarget == null) {
            new RandomMovement().execute(animal, world);
            return;
        }

        Position targetPosition = nearestTarget.getPosition();
        Position next = chooseNextStepTowards(current, targetPosition, animal, world);
        if (next == null) {
            new RandomMovement().execute(animal, world);
            return;
        }

        animal.setPosition(next);
        animal.setEnergy(animal.getEnergy() - 1);
    }

    private Living findNearestTarget(Animal animal, World world) {
        int senseRadius = animal.getSenseRadius();
        if (senseRadius <= 0) {
            return null;
        }

        Position current = animal.getPosition();
        Living nearest = null;
        int bestDistance = Integer.MAX_VALUE;

        for (Living living : world.getLivings()) {
            if (living == animal) {
                continue;
            }
            if (!(living instanceof Edible edible)) {
                continue;
            }
            if (!edible.isEdibleBy(animal)) {
                continue;
            }

            int distance = current.distanceTo(living.getPosition());
            if (distance > senseRadius) {
                continue;
            }
            if (distance < bestDistance) {
                bestDistance = distance;
                nearest = living;
            }
        }

        return nearest;
    }

    private Position chooseNextStepTowards(Position current, Position target, Animal animal, World world) {
        int currentDistance = current.distanceTo(target);
        List<Position> improving = new ArrayList<>();

        for (Position candidate : current.adjacentCells(world.getWidth(), world.getHeight())) {
            int candidateDistance = candidate.distanceTo(target);
            if (candidateDistance > currentDistance) {
                continue;
            }

            if (world.isCellEmpty(candidate)) {
                improving.add(candidate);
                continue;
            }

            Optional<Living> occupant = world.getLivingAt(candidate);
            if (occupant.isEmpty() || occupant.get() == animal) {
                continue;
            }
            if (occupant.get() instanceof Edible edible && edible.isEdibleBy(animal)) {
                improving.add(candidate);
            }
        }

        if (improving.isEmpty()) {
            return null;
        }

        Position best = improving.get(0);
        int bestDistance = best.distanceTo(target);
        for (int i = 1; i < improving.size(); i++) {
            Position candidate = improving.get(i);
            int distance = candidate.distanceTo(target);
            if (distance < bestDistance) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }
}
