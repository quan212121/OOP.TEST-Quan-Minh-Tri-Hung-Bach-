package ecosystem.core;

import ecosystem.world.World;

public interface WorldObserver {
    void onWorldUpdated(World world);
}
