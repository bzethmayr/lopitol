package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.zethmayr.fungu.throwing.Result;

import java.util.Optional;
import java.util.function.Supplier;

import static net.bzethmayr.lopitol.capabilities.adaptability.AdapterRegistry.adaptRegistered;
import static net.bzethmayr.lopitol.capabilities.adaptability.ParameterRebinder.*;
import static net.zethmayr.fungu.core.SupplierFactory.from;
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
 * So that argument checking injection can be customized,
 * only null-transparent type-checking is performed by default.
 * <p>
 * This is probably not generally suitable for APIs but could be useful in more minimal applications.
 * @param <A> the adaptable type.
 */
@StealMe
public abstract class StaticallyRegisteringAdaptable<A extends StaticallyRegisteringAdaptable<A>> implements Adaptable<A> {

    private enum Implementation implements AdapterRegistry {
        /**
         * Initial binding here is minimal safety-checks only.
         */
        ONLY(new RebindingAdapterRegistry(new ConcurrentAdapterRegistry(), loudlyCheckTypes()));

        Implementation(final AdapterRegistry hold) {
            this.held = hold;
        }
        final AdapterRegistry held;

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> void registerAdaptation(TypeToken<A> source, TypeToken<R> target, Adaptation<A, R> adapts) {
            held.registerAdaptation(source, target, adapts);
        }

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> void registerAdaptation(Class<A> source, TypeToken<R> target, Adaptation<A, R> adapts) {
            held.registerAdaptation(source, target, adapts);
        }

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> void registerAdaptation(TypeToken<A> source, Class<R> target, Adaptation<A, R> adapts) {
            held.registerAdaptation(source, target, adapts);
        }

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> void registerAdaptation(Class<A> source, Class<R> target, Adaptation<A, R> adapts) {
            held.registerAdaptation(source, target, adapts);
        }

        /**
         * Statically loads the target class and then looks for adaptations.
         * @param classFinder means of identifying a loadable class
         * @param lookup the actual adaptation lookup
         * @return an adaptation, or null
         * @param <A> the source type
         * @param <R> the target type
         */
        private <A extends Adaptable<A>, R> Adaptation<A, R>  checkAndFindAdaptation(
                final Supplier<Class<?>> classFinder,
                final Supplier<Adaptation<A, R>> lookup
        )  {
            return Optional.of(evaluateThrowing(() -> Class.forName(classFinder.get().getName())))
                    .map(Result::getResult)
                    .map(x -> lookup.get())
                    .orElse(null);
        }

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(TypeToken<A> source, TypeToken<R> target, Object... arguments) {
            return checkAndFindAdaptation(
                    () -> TypeToken.reifiableFromToken(target),
                    () -> held.findAdaptation(source, target, arguments)
            );
        }

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(Class<A> source, TypeToken<R> target, Object... arguments) {
            return checkAndFindAdaptation(
                    () -> TypeToken.reifiableFromToken(target),
                    () -> held.findAdaptation(source, target, arguments)
            );
        }

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(TypeToken<A> source, Class<R> target, Object... arguments) {
            return checkAndFindAdaptation(
                    from(target),
                    () -> held.findAdaptation(source, target, arguments)
            );
        }

        /**
         * {@inheritDoc}
         * <p>
         * Delegated at interface level because this implementation cannot extend a base class.
         */
        @Override
        public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(Class<A> source, Class<R> target, Object... arguments) {
            return checkAndFindAdaptation(
                    from(target),
                    () -> held.findAdaptation(source, target, arguments)
            );
        }
    }

    /**
     * Returns the registry used by instances of this class.
     * @return a static registry.
     */
    public static AdapterRegistry getAdapterRegistry() {
        return Implementation.ONLY;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Uses the static registry from {@link #getAdapterRegistry()}
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    public <R> R adaptTo(final Class<R> target, final Object... arguments) {
        return adaptRegistered((A) this, getAdapterRegistry(), target, arguments);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Uses the static registry from {@link #getAdapterRegistry()}
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    public <R> R adaptTo(final TypeToken<R> target, final Object... arguments) {
        return adaptRegistered((A) this, getAdapterRegistry(), target, arguments);
    }
}
