package ecosystem.core;

import java.util.Map;

public interface Observable {
    String getDisplayInfo();

    String getSpeciesName();

    Map<String, Object> getStats();
}
