package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import static net.zethmayr.fungu.CoalescenceHelper.coalesced;

public class IdentityAdapterRegistry implements AdapterRegistry<IdentityAdapterRegistry>, DynamicallyRegisteringAdaptable<IdentityAdapterRegistry> {

    private final AdapterRegistry<?> wrapped;

    public IdentityAdapterRegistry(final AdapterRegistry<?> wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public AdapterRegistry<?> getAdapterRegistry() {
        return wrapped;
    }

    @Override
    public <S extends Adaptable<S>, T> void registerAdaptation(TypeToken<S> source, TypeToken<T> target, Adaptation<S, T> adapts) {
        wrapped.registerAdaptation(source, target, adapts);
    }

    @Override
    public <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(TypeToken<S> source, TypeToken<T> target, Object... arguments) {
        return coalesced(
                () -> wrapped.findAdaptation(source, target, arguments),
                () -> maybeWrapInIdentityTransform(source, target, arguments)
        );
    }

    private <S extends Adaptable<S>, T> Adaptation<S, T> maybeWrapInIdentityTransform(TypeToken<S> source, TypeToken<T> target, Object... arguments) {
        return null;
    }
}
