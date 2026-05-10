package ecosystem.core;

import ecosystem.world.World;

public interface Reproducible {
    Living spawn(World world);

    boolean canReproduce();
}
