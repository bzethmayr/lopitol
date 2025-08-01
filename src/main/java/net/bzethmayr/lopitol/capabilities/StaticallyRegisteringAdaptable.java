package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;

import static net.bzethmayr.lopitol.capabilities.AdapterRegistry.adaptRegistered;
import static net.bzethmayr.lopitol.capabilities.RebindingAdapterRegistry.*;
import static net.zethmayr.fungu.core.SuppressionConstants.CONSUMER_CHECKS;

/**
 * A base class for {@link Adaptable}s that can
 * afford to give up their base class and
 * are assumed to register during static initialization.
 * <p>
 * Note that registering during initialization imposes a significant constraint -
 * when a target class is unknown to the source, as in an open architecture,
 * the target class will not yet necessarily have registered.
 * This is accounted for here by calling {@link Class#forName(String)} -
 * which can cause significant issues when dealing with nonstandard classloader schemes.
 * This also prevents most reasonable means of customizing argument checking / binding.
 * @param <A>
 */
@StealMe
public abstract class StaticallyRegisteringAdaptable<A extends StaticallyRegisteringAdaptable<A>> implements Adaptable<A> {

    private enum StaticRegistry implements AdapterRegistry {
        ONLY {
            private final AdapterRegistry wrapped = new RebindingAdapterRegistry(new ConcurrentAdapterRegistry(),
                    rejectExcessArguments(), checkTypes(), rejectMissingArguments());

            @Override
            public <A extends Adaptable<A>, R> void registerTypeAdaptation(
                    Type source, Type target, Adaptation<A, R> adapts) {
                wrapped.registerTypeAdaptation(source, target, adapts);
            }

            @Override
            public <A extends Adaptable<A>, R> Adaptation<A, R> findTypeAdaptation(Type source, Type target, Object... arguments) {
                if (target instanceof Class) {
                    try {
                        Class.forName(((Class<?>)target).getName()); // undesirable - forces target class initialization
                        /*
                         * Referring to the class does NOT run static initializers.
                         * Referring to a class MEMBER does run them.
                         * We can't really expect target classes to have been initialized...
                         * We'd still really rather declare adaptations nearer target than source,
                         * for openness of architecture.
                         */
                    } catch (ClassNotFoundException nf) {
                        return null;
                    }
                }
                return wrapped.findTypeAdaptation(source, target, arguments);
            }
        }
    }

    public static AdapterRegistry getRegistry() {
        return StaticRegistry.ONLY;
    }

    @Override
    @SuppressWarnings(CONSUMER_CHECKS)
    public <R> R adaptTo(final Class<R> target, final Object... arguments) {
        return adaptRegistered((A) this, getRegistry(), target, arguments);
    }

    @Override
    @SuppressWarnings(CONSUMER_CHECKS)
    public <R> R adaptTo(final TypeToken<R> target, final Object... arguments) {
        return adaptRegistered((A) this, getRegistry(), target, arguments);
    }

}
