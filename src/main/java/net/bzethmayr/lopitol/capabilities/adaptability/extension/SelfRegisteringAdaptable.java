package net.bzethmayr.lopitol.capabilities.adaptability.extension;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Implementation;

/**
 * Describes {@link Adaptable adaptable}s that
 * know some or all of their own adaptations.
 * <p>
 * An implementation problem with this one is that we need to arrange to minimize the calls to this method -
 * even if we were to give up the base class, we need to leave {@link #registerAdaptations()} uncoupled,
 * since it should be called with either equal or lesser frequency than any given instance lifespan.
 * <p>
 * This makes the most sense in the context of a framework and/or application container,
 * but poses significant difficulties when not in control of instance lifecycle.
 * @param <S> the adaptable type
 */
@Implementation
public interface SelfRegisteringAdaptable<S extends SelfRegisteringAdaptable<S>> extends DynamicallyRegisteringAdaptable<S> {

    /**
     * Indicates that this instance should register all adaptations it knows about from its own type.
     * This is presumed to only need to happen once, and to be called by the application or container.
     * For singleton / service instances, this might correspond to initialization.
     */
    void registerAdaptations();

}
