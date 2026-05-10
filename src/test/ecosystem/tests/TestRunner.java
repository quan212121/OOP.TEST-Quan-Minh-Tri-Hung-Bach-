package ecosystem.tests;

import ecosystem.core.Position;
import ecosystem.model.Carnivore;
import ecosystem.model.Herbivore;
import ecosystem.model.Plant;
import ecosystem.strategy.HuntingMovement;
import ecosystem.strategy.RandomMovement;
import ecosystem.world.World;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class TestRunner {
    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        Result r;

        r = run("PositionTest.distanceTo", TestRunner::testPositionDistanceTo);
        passed += r.passed;
        failed += r.failed;

        r = run("PositionTest.adjacentCells", TestRunner::testPositionAdjacentCells);
        passed += r.passed;
        failed += r.failed;

        r = run("RandomMovementTest.movesOnlyToEmptyAdjacent", TestRunner::testRandomMovementMovesOnlyToEmptyAdjacent);
        passed += r.passed;
        failed += r.failed;

        r = run("RandomMovementTest.staysWithinBounds", TestRunner::testRandomMovementStaysWithinBounds);
        passed += r.passed;
        failed += r.failed;

        r = run("HuntingMovementTest.movesTowardNearestEdible", TestRunner::testHuntingMovementMovesTowardNearestEdible);
        passed += r.passed;
        failed += r.failed;

        r = run("HuntingMovementTest.fallbackToRandomWhenNoPrey", TestRunner::testHuntingMovementFallbackToRandomWhenNoPrey);
        passed += r.passed;
        failed += r.failed;

        r = run("HerbivoreTest.senseFiltersEdible", TestRunner::testHerbivoreSenseFiltersEdible);
        passed += r.passed;
        failed += r.failed;

        r = run("CarnivoreTest.preyTypeAndStrategySwitch", TestRunner::testCarnivorePreyTypeAndStrategySwitch);
        passed += r.passed;
        failed += r.failed;

        r = run("EatingTest.herbivoreEatsAdjacentPlant", TestRunner::testHerbivoreEatsAdjacentPlant);
        passed += r.passed;
        failed += r.failed;

        r = run("EatingTest.carnivoreEatsAdjacentHerbivore", TestRunner::testCarnivoreEatsAdjacentHerbivore);
        passed += r.passed;
        failed += r.failed;

        r = run("BalanceTest.findStableInitialPopulation", TestRunner::testFindStableInitialPopulation);
        passed += r.passed;
        failed += r.failed;

        r = run("SimulationSmokeTest.noCollisionsWithinBounds", TestRunner::testSimulationNoCollisionsWithinBounds);
        passed += r.passed;
        failed += r.failed;

        r = run("CustomInitTest.plants500_herb15_carn2", TestRunner::testCustomInitPlants500Herb15Carn2);
        passed += r.passed;
        failed += r.failed;

        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static Result run(String name, Runnable test) {
        try {
            test.run();
            System.out.println("[PASS] " + name);
            return new Result(1, 0);
        } catch (AssertionError e) {
            System.out.println("[FAIL] " + name + " -> " + e.getMessage());
            return new Result(0, 1);
        } catch (Exception e) {
            System.out.println("[ERROR] " + name + " -> " + e);
            return new Result(0, 1);
        }
    }

    private record Result(int passed, int failed) {}

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) {
            return;
        }
        if (expected != null && expected.equals(actual)) {
            return;
        }
        throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
    }

    private static void assertNotEquals(Object notExpected, Object actual, String message) {
        if (notExpected == null && actual != null) {
            return;
        }
        if (notExpected != null && !notExpected.equals(actual)) {
            return;
        }
        throw new AssertionError(message + " (notExpected=" + notExpected + ", actual=" + actual + ")");
    }

    private static void testPositionDistanceTo() {
        Position a = new Position(0, 0);
        Position b = new Position(3, 4);
        assertEquals(7, a.distanceTo(b), "distanceTo should be Manhattan distance");
        assertEquals(7, b.distanceTo(a), "distanceTo should be symmetric");
        assertEquals(0, a.distanceTo(new Position(0, 0)), "distanceTo same point should be 0");
    }

    private static void testPositionAdjacentCells() {
        List<Position> center = new Position(1, 1).adjacentCells(3, 3);
        assertEquals(4, center.size(), "center should have 4 adjacent cells");
        assertTrue(center.contains(new Position(0, 1)), "center adjacent should contain left");
        assertTrue(center.contains(new Position(2, 1)), "center adjacent should contain right");
        assertTrue(center.contains(new Position(1, 0)), "center adjacent should contain up");
        assertTrue(center.contains(new Position(1, 2)), "center adjacent should contain down");

        List<Position> corner = new Position(0, 0).adjacentCells(3, 3);
        assertEquals(2, corner.size(), "corner should have 2 adjacent cells");
        assertTrue(corner.contains(new Position(1, 0)), "corner adjacent should contain right");
        assertTrue(corner.contains(new Position(0, 1)), "corner adjacent should contain down");
    }

    private static void testRandomMovementMovesOnlyToEmptyAdjacent() {
        World world = new World(3, 3, new Random(1));
        Herbivore mover = new Herbivore(10, new Position(1, 1), 1);
        mover.setSenseRadius(2);
        world.addLiving(mover);

        world.addLiving(new Plant(5, new Position(0, 1), 1));
        world.addLiving(new Plant(5, new Position(2, 1), 1));
        world.addLiving(new Plant(5, new Position(1, 0), 1));

        Position before = mover.getPosition();
        new RandomMovement().execute(mover, world);
        Position after = mover.getPosition();

        assertNotEquals(before, after, "RandomMovement should move when there is at least one empty adjacent cell");
        assertEquals(new Position(1, 2), after, "RandomMovement should pick the only empty adjacent cell");
        assertTrue(world.isWithinBounds(after), "RandomMovement should stay within bounds");
    }

    private static void testRandomMovementStaysWithinBounds() {
        World world = new World(2, 2, new Random(2));
        Herbivore mover = new Herbivore(10, new Position(0, 0), 1);
        mover.setSenseRadius(2);
        world.addLiving(mover);

        world.addLiving(new Plant(5, new Position(1, 0), 1));

        new RandomMovement().execute(mover, world);
        Position after = mover.getPosition();
        assertTrue(world.isWithinBounds(after), "RandomMovement should not move out of bounds");
    }

    private static void testHuntingMovementMovesTowardNearestEdible() {
        World world = new World(5, 5, new Random(0));
        Carnivore hunter = new Carnivore(5, new Position(2, 2), 10);
        hunter.setSenseRadius(10);
        hunter.setEnergyTrans(1);
        world.addLiving(hunter);

        Herbivore preyNear = new Herbivore(5, new Position(2, 4), 1);
        Herbivore preyFar = new Herbivore(5, new Position(4, 4), 1);
        world.addLiving(preyNear);
        world.addLiving(preyFar);

        new HuntingMovement().execute(hunter, world);
        assertEquals(new Position(2, 3), hunter.getPosition(), "HuntingMovement should move one step closer to nearest edible");
        assertTrue(world.isWithinBounds(hunter.getPosition()), "HuntingMovement should stay within bounds");
    }

    private static void testHuntingMovementFallbackToRandomWhenNoPrey() {
        World world = new World(3, 3, new Random(1));
        Carnivore hunter = new Carnivore(5, new Position(1, 1), 10);
        hunter.setSenseRadius(2);
        world.addLiving(hunter);

        world.addLiving(new Plant(5, new Position(0, 1), 1));
        world.addLiving(new Plant(5, new Position(2, 1), 1));
        world.addLiving(new Plant(5, new Position(1, 0), 1));

        new HuntingMovement().execute(hunter, world);
        assertEquals(new Position(1, 2), hunter.getPosition(), "HuntingMovement should fallback to RandomMovement when no prey exists");
    }

    private static void testHerbivoreSenseFiltersEdible() {
        World world = new World(7, 7, new Random(0));

        TestHerbivore herbivore = new TestHerbivore(10, new Position(3, 3), 1);
        herbivore.setSenseRadius(10);
        world.addLiving(herbivore);

        Plant plant = new Plant(5, new Position(3, 5), 2);
        world.addLiving(plant);

        Herbivore otherHerbivore = new Herbivore(5, new Position(4, 3), 1);
        world.addLiving(otherHerbivore);

        List<?> sensed = herbivore.sensePublic(world);
        assertEquals(1, sensed.size(), "Herbivore should only sense edible targets for itself");
        assertTrue(sensed.contains(plant), "Herbivore should sense plant as edible");
        assertTrue(!sensed.contains(otherHerbivore), "Herbivore should not sense another herbivore as edible");
    }

    private static void testCarnivorePreyTypeAndStrategySwitch() {
        World world = new World(3, 3, new Random(0));
        TestCarnivore carnivore = new TestCarnivore(100, new Position(1, 1), 50);
        carnivore.setSenseRadius(5);
        world.addLiving(carnivore);

        assertEquals(Herbivore.class, carnivore.getPreyType(), "Carnivore prey type should be Herbivore.class");

        carnivore.setEnergy(100);
        carnivore.updateStrategy(world);
        assertEquals(RandomMovement.class, carnivore.getMovementStrategy().getClass(), "Carnivore should use RandomMovement when not hungry");

        carnivore.setEnergy(0);
        carnivore.updateStrategy(world);
        assertEquals(HuntingMovement.class, carnivore.getMovementStrategy().getClass(), "Carnivore should use HuntingMovement when hungry");
    }

    private static void testHerbivoreEatsAdjacentPlant() {
        World world = new World(3, 3, new Random(0));
        TestHerbivore herbivore = new TestHerbivore(10, new Position(1, 1), 2);
        herbivore.setEnergyTrans(1);
        world.addLiving(herbivore);

        Plant plant = new Plant(10, new Position(1, 2), 5);
        world.addLiving(plant);

        double beforeEnergy = herbivore.getEnergy();
        herbivore.tryEatPublic(world);

        assertEquals(true, world.getLivings().stream().noneMatch(l -> l == plant), "Plant should be removed after being eaten");
        assertTrue(herbivore.getEnergy() > beforeEnergy, "Herbivore energy should increase after eating plant");
    }

    private static void testCarnivoreEatsAdjacentHerbivore() {
        World world = new World(3, 3, new Random(0));
        TestCarnivore carnivore = new TestCarnivore(10, new Position(1, 1), 50);
        carnivore.setEnergyTrans(1);
        world.addLiving(carnivore);

        Herbivore prey = new Herbivore(10, new Position(1, 2), 7);
        world.addLiving(prey);

        double beforeEnergy = carnivore.getEnergy();
        carnivore.tryEatPublic(world);

        assertEquals(true, world.getLivings().stream().noneMatch(l -> l == prey), "Herbivore should be removed after being eaten");
        assertTrue(carnivore.getEnergy() > beforeEnergy, "Carnivore energy should increase after eating herbivore");
    }

    private static void testFindStableInitialPopulation() {
        List<BalanceResult> top = findTopPopulationConfigs(5);
        assertTrue(!top.isEmpty(), "Should find population configurations from the sweep");
        for (int i = 0; i < top.size(); i++) {
            BalanceResult r = top.get(i);
            System.out.println(
                    "Top#" + (i + 1) +
                            " init(plants=" + r.initialPlants +
                            ", herbivores=" + r.initialHerbivores +
                            ", carnivores=" + r.initialCarnivores +
                            ") -> end(plants=" + r.finalPlants +
                            ", herbivores=" + r.finalHerbivores +
                            ", carnivores=" + r.finalCarnivores +
                            ", total=" + r.finalTotal +
                            "), herbivoreExtinctTick=" + r.herbivoreExtinctTick +
                            ", maxTotal=" + r.maxTotal
            );
        }
    }

    private static List<BalanceResult> findTopPopulationConfigs(int limit) {
        int width = 20;
        int height = 20;
        int capacity = width * height;
        int ticks = 120;

        List<BalanceResult> top = new java.util.ArrayList<>();
        for (int plants = 150; plants <= 250; plants += 25) {
            for (int herbivores = 10; herbivores <= 40; herbivores += 5) {
                for (int carnivores = 0; carnivores <= 10; carnivores += 2) {
                    BalanceResult result = simulate(width, height, ticks, plants, herbivores, carnivores, capacity);
                    insertTop(top, result, limit);
                }
            }
        }
        return top;
    }

    private static void insertTop(List<BalanceResult> top, BalanceResult candidate, int limit) {
        int index = 0;
        while (index < top.size() && top.get(index).score >= candidate.score) {
            index++;
        }
        top.add(index, candidate);
        while (top.size() > limit) {
            top.remove(top.size() - 1);
        }
    }

    private static void testSimulationNoCollisionsWithinBounds() {
        World world = new World(15, 15, new Random(77));
        int capacity = world.getWidth() * world.getHeight();

        for (int i = 0; i < 60; i++) {
            Position p = randomEmptyPosition(world);
            if (p == null) {
                break;
            }
            Plant plant = new Plant(20, p, 6);
            plant.setEnergyTrans(1);
            plant.setNaturalDeathRate(0.0001);
            plant.setReproRate(0.2);
            plant.setSpawnEnergyCost(4);
            world.addLiving(plant);
        }

        for (int i = 0; i < 10; i++) {
            Position p = randomEmptyPosition(world);
            if (p == null) {
                break;
            }
            Herbivore herbivore = new Herbivore(60, p, 10);
            herbivore.setEnergyTrans(1);
            herbivore.setNaturalDeathRate(0.001);
            herbivore.setReproRate(0.03);
            herbivore.setSpawnEnergyCost(35);
            herbivore.setSenseRadius(6);
            herbivore.setHungerThreshold(55);
            world.addLiving(herbivore);
        }

        for (int i = 0; i < 3; i++) {
            Position p = randomEmptyPosition(world);
            if (p == null) {
                break;
            }
            Carnivore carnivore = new Carnivore(70, p, 50);
            carnivore.setEnergyTrans(1);
            carnivore.setNaturalDeathRate(0.001);
            carnivore.setReproRate(0.01);
            carnivore.setSpawnEnergyCost(60);
            carnivore.setSenseRadius(8);
            world.addLiving(carnivore);
        }

        for (int t = 0; t < 150; t++) {
            world.update();
            assertTrue(world.getLivings().size() <= capacity, "World population should not exceed grid capacity");
            java.util.HashSet<Position> seen = new java.util.HashSet<>();
            for (var living : world.getLivings()) {
                assertTrue(world.isWithinBounds(living.getPosition()), "All livings must stay within bounds");
                assertTrue(seen.add(living.getPosition()), "No two livings should occupy the same cell");
            }
        }
    }

    private static void testCustomInitPlants500Herb15Carn2() {
        int width = 35;
        int height = 35;
        int ticks = 200;
        int plants = 500;
        int herbivores = 15;
        int carnivores = 2;
        int capacity = width * height;

        BalanceResult result = simulate(width, height, ticks, plants, herbivores, carnivores, capacity);
        System.out.println(
                "Custom init(plants=" + plants +
                        ", herbivores=" + herbivores +
                        ", carnivores=" + carnivores +
                        ") world=" + width + "x" + height +
                        " ticks=" + ticks +
                        " -> end(plants=" + result.finalPlants +
                        ", herbivores=" + result.finalHerbivores +
                        ", carnivores=" + result.finalCarnivores +
                        ", total=" + result.finalTotal +
                        "), herbivoreExtinctTick=" + result.herbivoreExtinctTick +
                        ", maxTotal=" + result.maxTotal
        );
        assertTrue(result.maxTotal <= capacity, "Population should never exceed grid capacity");
    }

    private static BalanceResult simulate(int width, int height, int ticks, int initialPlants, int initialHerbivores, int initialCarnivores, int capacity) {
        World world = new World(width, height, new Random(123));

        int plantNutrition = 6;
        int herbivoreNutrition = 12;

        for (int i = 0; i < initialPlants; i++) {
            Position p = randomEmptyPosition(world);
            if (p == null) {
                break;
            }
            Plant plant = new Plant(25, p, plantNutrition);
            plant.setEnergyTrans(1);
            plant.setNaturalDeathRate(0.0001);
            plant.setReproRate(0.3);
            plant.setSpawnEnergyCost(4);
            world.addLiving(plant);
        }

        for (int i = 0; i < initialHerbivores; i++) {
            Position p = randomEmptyPosition(world);
            if (p == null) {
                break;
            }
            Herbivore herbivore = new Herbivore(60, p, herbivoreNutrition);
            herbivore.setEnergyTrans(1);
            herbivore.setNaturalDeathRate(0.0008);
            herbivore.setReproRate(0.05);
            herbivore.setSpawnEnergyCost(40);
            herbivore.setSenseRadius(8);
            herbivore.setHungerThreshold(58);
            world.addLiving(herbivore);
        }

        for (int i = 0; i < initialCarnivores; i++) {
            Position p = randomEmptyPosition(world);
            if (p == null) {
                break;
            }
            Carnivore carnivore = new Carnivore(70, p, 50);
            carnivore.setEnergyTrans(1);
            carnivore.setNaturalDeathRate(0.001);
            carnivore.setReproRate(0.02);
            carnivore.setSpawnEnergyCost(60);
            carnivore.setSenseRadius(6);
            world.addLiving(carnivore);
        }

        int herbivoreExtinctTick = -1;
        int maxTotal = world.getLivings().size();

        for (int t = 0; t < ticks; t++) {
            world.update();
            int total = world.getLivings().size();
            if (total == 0) {
                herbivoreExtinctTick = herbivoreExtinctTick == -1 ? t : herbivoreExtinctTick;
                return new BalanceResult(false, 0, ticks, initialPlants, initialHerbivores, initialCarnivores, 0, 0, 0, 0, capacity, herbivoreExtinctTick, maxTotal);
            }
            if (total > capacity) {
                return new BalanceResult(false, 0, ticks, initialPlants, initialHerbivores, initialCarnivores, 0, 0, 0, total, capacity, herbivoreExtinctTick, Math.max(maxTotal, total));
            }
            maxTotal = Math.max(maxTotal, total);

            Map<String, Integer> stepCounts = countBySpecies(world);
            int stepHerbivores = stepCounts.getOrDefault("Herbivore", 0);
            if (stepHerbivores == 0 && herbivoreExtinctTick == -1) {
                herbivoreExtinctTick = t;
            }
        }

        Map<String, Integer> counts = countBySpecies(world);
        int plants = counts.getOrDefault("Plant", 0);
        int herbivores = counts.getOrDefault("Herbivore", 0);
        int carnivores = counts.getOrDefault("Carnivore", 0);
        int total = plants + herbivores + carnivores;

        boolean stableHerbivores = herbivoreExtinctTick == -1 || herbivoreExtinctTick >= ticks / 5;
        boolean stable = plants > 0 && stableHerbivores;
        int targetTotal = (int) (capacity * 0.35);
        int survivalScore = stableHerbivores ? ticks : Math.max(0, herbivoreExtinctTick);
        int densityScore = Math.max(0, targetTotal - Math.abs(total - targetTotal));
        int score = survivalScore + densityScore + (plants > 0 ? 50 : 0);

        return new BalanceResult(stable, score, ticks, initialPlants, initialHerbivores, initialCarnivores, plants, herbivores, carnivores, total, capacity, herbivoreExtinctTick, maxTotal);
    }

    private static Map<String, Integer> countBySpecies(World world) {
        Map<String, Integer> counts = new java.util.HashMap<>();
        for (var living : world.getLivings()) {
            String species = living.getSpeciesName();
            counts.put(species, counts.getOrDefault(species, 0) + 1);
        }
        return counts;
    }

    private static Position randomEmptyPosition(World world) {
        Random random = world.getRandom();
        int attempts = world.getWidth() * world.getHeight() * 2;
        for (int i = 0; i < attempts; i++) {
            Position p = new Position(random.nextInt(world.getWidth()), random.nextInt(world.getHeight()));
            if (world.isCellEmpty(p)) {
                return p;
            }
        }
        return null;
    }

    private record BalanceResult(
            boolean stable,
            int score,
            int ticks,
            int initialPlants,
            int initialHerbivores,
            int initialCarnivores,
            int finalPlants,
            int finalHerbivores,
            int finalCarnivores,
            int finalTotal,
            int capacity,
            int herbivoreExtinctTick,
            int maxTotal
    ) {}

    private static final class TestCarnivore extends Carnivore {
        private TestCarnivore(double energy, Position position, double hungerThreshold) {
            super(energy, position, hungerThreshold);
        }

        private void updateStrategy(World world) {
            updateMovementStrategy(world);
        }

        private void tryEatPublic(World world) {
            tryEat(world);
        }
    }

    private static final class TestHerbivore extends Herbivore {
        private TestHerbivore(double energy, Position position, int nutritionalValue) {
            super(energy, position, nutritionalValue);
        }

        private List<?> sensePublic(World world) {
            return sense(world);
        }

        private void tryEatPublic(World world) {
            tryEat(world);
        }
    }
}
