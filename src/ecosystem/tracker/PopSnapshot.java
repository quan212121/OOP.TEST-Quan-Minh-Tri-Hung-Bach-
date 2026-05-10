package ecosystem.tracker;

public record PopSnapshot(
        int tick,
        int plants,
        int herbivores,
        int carnivores
) {
    public int total() {
        return plants + herbivores + carnivores;
    }
}
