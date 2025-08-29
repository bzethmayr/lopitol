package net.bzethmayr.lopitol.capabilities.adaptability.extension;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Implementation;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ConcurrentAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ListsAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.RebindingAdapterRegistry;
import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.zethmayr.fungu.throwing.Result;

import java.util.Optional;
import java.util.function.Supplier;

import static net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry.adaptRegistered;
import static net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder.loudlyCheckTypes;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;
import static net.zethmayr.fungu.throwing.ResultFactory.evaluateThrowing;

/**
 * A base class for {@link Adaptable}s that
 * can afford to give up their base class and
 * are assumed to register during static initialization.
 * <p>
 * Note that registering during initialization imposes a significant constraint -
 * when a target class is unknown to the source, as in an open architecture,
 * the target class will not yet necessarily have registered.
 * This is accounted for here by calling {@link Class#forName(String)} -
 * which can cause significant issues when dealing with nonstandard classloader schemes.
 * So that argument checks and injection can be customized,
 * only null-transparent type-checking is performed by default.
 * <p>
 * This is probably not generally suitable for APIs but could be useful in more minimal applications.
 * @param <S> the adaptable type.
 */
@StealMe
@Implementation
public abstract class StaticallyRegisteringAdaptable<S extends StaticallyRegisteringAdaptable<S>> implements Adaptable<S> {
    /**
     * The registry used for lookups and available for registrations by extensions.
     * This is the same instance as returned from {@link #getAdapterRegistry()}.
     */
    protected static final AdapterRegistry<?> ADAPTER_REGISTRY = getAdapterRegistry();

    private enum Implementation implements DynamicallyRegisteringAdaptable<Implementation>, AdapterRegistry<Implementation> {
        /**
         * Initial binding here is minimal safety-checks only.
         */
        ONLY(new RebindingAdapterRegistry(new ConcurrentAdapterRegistry(), loudlyCheckTypes()));

        Implementation(final AdapterRegistry<?> hold) {
            this.held = hold;
            this.registerSelfAdaptation(ListsAdapterRegistry.class, Adaptable.noArgs(s ->
                    held.adaptTo(ListsAdapterRegistry.class)));
        }
        final AdapterRegistry<?> held;

        @Override
        public AdapterRegistry<?> getAdapterRegistry() {
            return this;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <S extends Adaptable<S>, T> void registerAdaptation(TypeToken<S> source, TypeToken<T> target, Adaptation<S, T> adapts) {
            /*
             * We do not force loading the target class here, as it could very easily lead to a cycle.
             */
            held.registerAdaptation(source, target, adapts);
        }

        /**
         * Statically loads the target class and then looks for adaptations.
         * @param classFinder means of identifying a loadable class
         * @param lookup the actual adaptation lookup
         * @return an adaptation, or null
         * @param <S> the source type
         * @param <T> the target type
         */
        private <S extends Adaptable<S>, T> Adaptation<S, T>  checkAndFindAdaptation(
                final Supplier<Class<?>> classFinder,
                final Supplier<Adaptation<S, T>> lookup
        )  {
            return Optional.of(evaluateThrowing(() -> Class.forName(classFinder.get().getName())))
                    .map(Result::getResult)
                    .map(x -> lookup.get())
                    .orElse(null);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(TypeToken<S> source, TypeToken<T> target, Object... arguments) {
            return checkAndFindAdaptation(
                    () -> TypeToken.reifiableFromToken(target),
                    () -> held.findAdaptation(source, target, arguments)
            );
        }
    }

    /**
     * Returns the registry used by instances of this class.
     * Exposed to allow extension from outside.
     * @return the static registry.
     */
    public static AdapterRegistry<?> getAdapterRegistry() {
        return Implementation.ONLY.getAdapterRegistry();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Uses the static registry from {@link #getAdapterRegistry()}
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    public <T> T adaptTo(final TypeToken<T> target, final Object... arguments) {
        return adaptRegistered((S) this, ADAPTER_REGISTRY, target, arguments);
    }
}
