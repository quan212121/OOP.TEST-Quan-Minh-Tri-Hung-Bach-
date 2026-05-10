package ecosystem.world;

import ecosystem.core.Living;
import ecosystem.core.Position;
import ecosystem.core.WorldObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

public class World {
    private final int width;
    private final int height;
    private final Random random;
    private final List<Living> livings = new ArrayList<>();
    private final List<WorldObserver> observers = new ArrayList<>();

    public World(int width, int height) {
        this(width, height, new Random());
    }

    public World(int width, int height, Random random) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        this.width = width;
        this.height = height;
        this.random = Objects.requireNonNull(random, "random");
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Random getRandom() {
        return random;
    }

    public List<Living> getLivings() {
        return Collections.unmodifiableList(livings);
    }

    public void addLiving(Living living) {
        Objects.requireNonNull(living, "living");
        if (!isWithinBounds(living.getPosition())) {
            throw new IllegalArgumentException("Living position out of bounds: " + living.getPosition());
        }
        if (!isCellEmpty(living.getPosition())) {
            throw new IllegalArgumentException("Cell already occupied: " + living.getPosition());
        }
        livings.add(living);
        notifyObservers();
    }

    public void removeLiving(Living living) {
        if (livings.remove(living)) {
            notifyObservers();
        }
    }

    public boolean isWithinBounds(Position position) {
        return position.getX() >= 0 && position.getX() < width && position.getY() >= 0 && position.getY() < height;
    }

    public Optional<Living> getLivingAt(Position position) {
        for (Living living : livings) {
            if (living.getPosition().equals(position)) {
                return Optional.of(living);
            }
        }
        return Optional.empty();
    }

    public boolean isCellEmpty(Position position) {
        return getLivingAt(position).isEmpty();
    }

    public void addObserver(WorldObserver observer) {
        observers.add(Objects.requireNonNull(observer, "observer"));
    }

    public void removeObserver(WorldObserver observer) {
        observers.remove(observer);
    }

    public void update() {
        List<Living> snapshot = new ArrayList<>(livings);
        for (Living living : snapshot) {
            if (!livings.contains(living)) {
                continue;
            }
            living.update(this);
            if (living.isDead() || random.nextDouble() < Math.max(0.0, living.getNaturalDeathRate())) {
                livings.remove(living);
            } else if (living.canReproduce() && random.nextDouble() < Math.max(0.0, living.getReproRate())) {
                Living child = living.spawn(this);
                if (child != null && isWithinBounds(child.getPosition()) && isCellEmpty(child.getPosition())) {
                    livings.add(child);
                }
            }
        }
        notifyObservers();
    }

    private void notifyObservers() {
        for (WorldObserver observer : new ArrayList<>(observers)) {
            observer.onWorldUpdated(this);
        }
    }
}
