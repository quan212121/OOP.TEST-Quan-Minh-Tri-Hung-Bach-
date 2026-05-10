package ecosystem.model;

import ecosystem.core.Edible;
import ecosystem.core.Living;
import ecosystem.core.MovementStrategy;
import ecosystem.core.Position;
import ecosystem.core.Predator;
import ecosystem.strategy.HuntingMovement;
import ecosystem.strategy.RandomMovement;
import ecosystem.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class Animal extends Living {
    protected int senseRadius;
    protected MovementStrategy movementStrategy;

    protected Animal(double energy, Position position) {
        super(energy, position);
        this.movementStrategy = new RandomMovement();
    }

    public int getSenseRadius() {
        return senseRadius;
    }

    public void setSenseRadius(int senseRadius) {
        this.senseRadius = Math.max(0, senseRadius);
    }

    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }

    public void setMovementStrategy(MovementStrategy movementStrategy) {
        this.movementStrategy = movementStrategy;
    }

    public void move(World world) {
        if (movementStrategy == null) {
            return;
        }
        movementStrategy.execute(this, world);
    }

    protected void updateMovementStrategy(World world) {
        if (this instanceof Predator predator) {
            if (energy < predator.getHungerThreshold()) {
                movementStrategy = new HuntingMovement();
            } else {
                movementStrategy = new RandomMovement();
            }
        } else {
            movementStrategy = new RandomMovement();
        }
    }

    protected List<Edible> sense(World world) {
        List<Edible> candidates = new ArrayList<>();
        if (senseRadius <= 0) {
            return candidates;
        }

        for (Living living : world.getLivings()) {
            if (living == this) {
                continue;
            }
            if (!(living instanceof Edible edible)) {
                continue;
            }
            if (position.distanceTo(living.getPosition()) > senseRadius) {
                continue;
            }
            if (!edible.isEdibleBy(this)) {
                continue;
            }
            candidates.add(edible);
        }
        return candidates;
    }

    protected void tryEat(World world) {
        Optional<Living> occupant = world.getLivingAt(position);
        if (occupant.isEmpty()) {
            return;
        }
        Living living = occupant.get();
        if (living == this) {
            return;
        }
        if (!(living instanceof Edible edible)) {
            return;
        }
        if (!edible.isEdibleBy(this)) {
            return;
        }

        world.removeLiving(living);
        energy += edible.getNutritionalValue() * Math.max(0.0, energyTrans);
    }

    @Override
    public void update(World world) {
        updateMovementStrategy(world);
        move(world);
        tryEat(world);
    }
}
