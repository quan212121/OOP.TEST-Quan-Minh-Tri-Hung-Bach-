package ecosystem.core;

public interface Predator {
    double getHungerThreshold();

    Class<? extends Living> getPreyType();
}
