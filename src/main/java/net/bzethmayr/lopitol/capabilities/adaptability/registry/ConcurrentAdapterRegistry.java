package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.declarations.StealMe;

import java.util.concurrent.ConcurrentHashMap;

/**
 * An adapter registry implemented
 * over concurrent maps.
 */
@StealMe
public final class ConcurrentAdapterRegistry extends MappingAdapterRegistry<ConcurrentAdapterRegistry> {
    /**
     * Creates a new registry
     * over concurrent maps.
     */
    public ConcurrentAdapterRegistry() {
        super(ConcurrentHashMap::new, ConcurrentHashMap::new);
    }
}
