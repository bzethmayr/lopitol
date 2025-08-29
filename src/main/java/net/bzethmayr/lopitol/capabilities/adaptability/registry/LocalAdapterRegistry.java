package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import java.util.HashMap;

/**
 * A non-thread-safe adapter registry
 * implemented over hashmaps.
 */
public final class LocalAdapterRegistry extends MappingAdapterRegistry<LocalAdapterRegistry> {
    /**
     * Creates an adapter registry
     * without thread-safety.
     */
    public LocalAdapterRegistry() {
        super(HashMap::new, HashMap::new);
    }
}
