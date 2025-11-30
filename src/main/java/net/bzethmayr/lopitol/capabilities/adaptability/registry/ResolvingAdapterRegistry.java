package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Implementation;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static net.bzethmayr.lopitol.types.meta.TypeToken.reifiableFromToken;
import static net.zethmayr.fungu.CoalescenceHelper.coalesced;
import static net.zethmayr.fungu.UponHelper.upon;
import static net.zethmayr.fungu.core.ExceptionFactory.illegalBecause;

/**
 * An adapter registry that can
 * walk inheritance trees to find adaptations.
 */
public final class ResolvingAdapterRegistry implements AdapterRegistry<ResolvingAdapterRegistry>, DynamicallyRegisteringAdaptable<ResolvingAdapterRegistry> {

    private final AdapterRegistry<?> wrapped;
    private final ListsAdapterRegistry listing;
    private final SourceHintTree hints = new SourceHintTree();

    /**
     * No-op adaptation cached when conflicting resolutions are encountered.
     * @param ambiguity multiple possible adaptations
     * @param <S> the source type
     * @param <T> the target type
     */
    public record AmbiguousAdaptation<S extends Adaptable<S>, T>(Collection<Adaptation<S, T>> ambiguity) implements Adaptation<S, T> {

        @Override
        public Class<?>[] getParameterTypes() {
            return new Class[0];
        }

        @Override
        public T apply(S s, Object[] objects) {
            return null;
        }
    }

    @Override
    public AdapterRegistry<?> getAdapterRegistry() {
        return this;
    }

    @Override
    public <S extends Adaptable<S>, T> void registerAdaptation(TypeToken<S> source, TypeToken<T> target, Adaptation<S, T> adapts) {
        wrapped.registerAdaptation(source, target, adapts);
    }

    /**
     * {@inheritDoc}
     * This implementation will look for a less-ambiguous type match.
     */
    @Override
    public <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(
            final TypeToken<S> source, final TypeToken<T> target, Object... arguments) {
        return coalesced(
                () -> wrapped.findAdaptation(source, target),
                () -> {
                    final LinkedList<Adaptation<S, T>> found = new LinkedList<>();
                    final Class<?>[] sourcePath = hints.get(reifiableFromToken(source)).getUpBranches();
                    final Consumer<Adaptation<S, T>> memoizer = memoizeFor(source, target);
                    TypeToken<S> sourceCursor = source;
                    for (Class<?> pathClass : sourcePath) {
                        sourceCursor = (TypeToken<S>) sourceCursor.asSupertype(pathClass);
                        final Collection<Type> targets = listing.getTargetsFrom(sourceCursor);
                        for (final Type candidate : targets) {
                            final TypeToken<?> token = TypeToken.from(candidate);
                            if (target.isAssignableFrom(token)) {
                                Optional.ofNullable(wrapped.findAdaptation(sourceCursor, (TypeToken<T>) token))
                                        .ifPresent(found::add);
                            }
                        }
                        if (found.size() == 1) {
                            return upon(found.getFirst(), memoizer);
                        }
                        if (!found.isEmpty()) {
                            return upon(new AmbiguousAdaptation<>(found), memoizer);
                        }
                    }
                    return Adaptable.noArgs(s -> null);
                }
        );
    }

    private <S extends Adaptable<S>, T> Consumer<Adaptation<S, T>> memoizeFor(final TypeToken<S> source, final TypeToken<T> target) {
        return a -> wrapped.registerAdaptation(source, target, a);
    }

    private static boolean isAdaptableImplementation(final Class<?> type) {
        return type.equals(Adaptable.class) || type.isAnnotationPresent(Implementation.class);
    }

    /**
     * Calculates paths from sources to {@link Adaptable}.
     */
    static final class SourceHintTree extends ClassValue<SourceHint> {
        protected SourceHint computeValue(final Class<?> type) {
            if (isAdaptableImplementation(type)) {
                return new SourceHint.IsAdaptable();
            } else if (type.equals(Object.class)) {
                return new SourceHint.NotAdaptable();
            } else {
                return SourceHint.combine(
                        type,
                        Stream.concat(Stream.of(type.getInterfaces()), Stream.of(type.getSuperclass()))
                                .filter(Objects::nonNull)
                                .distinct()
                                .map(this::get)
                                .toArray(SourceHint[]::new)
                );
            }
        }
    }

    static abstract sealed class SourceHint {

        abstract Class<?>[] getUpBranches();

        static SourceHint combine(final Class<?> cursor, final SourceHint... parentHints) {
            final LinkedList<Class<?>> upBranches = new LinkedList<>();
            Stream.of(parentHints)
                    .flatMap(h -> Stream.of(h.getUpBranches()))
                    .distinct()
                    .forEach(upBranches::add);
            if (!upBranches.isEmpty()) {
                upBranches.addFirst(cursor);
            }
            upBranches.removeIf(ResolvingAdapterRegistry::isAdaptableImplementation);
            return upBranches.isEmpty()
                    ? new NotAdaptable()
                    : new AdaptableUpBranch(upBranches.toArray(Class[]::new));
        }

        static final class NotAdaptable extends SourceHint {
            private static final Class<?>[] NONE = {};

            @Override
            Class<?>[] getUpBranches() {
                return NONE;
            }
        }

        static final class AdaptableUpBranch extends SourceHint {
            private final Class<?>[] upBranches;

            AdaptableUpBranch(final Class<?>... upBranches) {
                this.upBranches = upBranches;
            }

            @Override
            Class<?>[] getUpBranches() {
                return upBranches;
            }
        }

        static final class IsAdaptable extends SourceHint {
            private static final Class<?>[] STOP = { Adaptable.class };

            @Override
            Class<?>[] getUpBranches() {
                return STOP;
            }
        }
    }

    public ResolvingAdapterRegistry(final AdapterRegistry<?> wrapped) {
        this.wrapped = wrapped;
        this.listing = Optional.ofNullable(wrapped.adaptTo(ListsAdapterRegistry.class))
                .orElseThrow(illegalBecause("%s does not support listing", wrapped));
    }
}
