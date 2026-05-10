package ecosystem.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int distanceTo(Position other) {
        Objects.requireNonNull(other, "other");
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    public List<Position> adjacentCells(int width, int height) {
        List<Position> result = new ArrayList<>(4);
        if (x > 0) {
            result.add(new Position(x - 1, y));
        }
        if (x < width - 1) {
            result.add(new Position(x + 1, y));
        }
        if (y > 0) {
            result.add(new Position(x, y - 1));
        }
        if (y < height - 1) {
            result.add(new Position(x, y + 1));
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position position)) {
            return false;
        }
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Position{x=" + x + ", y=" + y + '}';
    }
}
