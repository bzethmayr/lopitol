package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.declarations.StealMe;

@StealMe
public interface DynamicallyRegisteringAdaptable<A extends DynamicallyRegisteringAdaptable<A>> extends Adaptable<A> {
    void setAdapterRegistry(final AdapterRegistry registry);
    AdapterRegistry getAdapterRegistry();
}
