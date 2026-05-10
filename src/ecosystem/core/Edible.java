package ecosystem.core;

public interface Edible {
    int getNutritionalValue();

    boolean isEdibleBy(Living consumer);
}
