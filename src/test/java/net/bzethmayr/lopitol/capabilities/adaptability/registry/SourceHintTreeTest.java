package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ResolvingAdapterRegistry.SourceHint;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ResolvingAdapterRegistry.SourceHintTree;
import org.junit.jupiter.api.Test;

import static net.zethmayr.fungu.test.MatcherFactory.has;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class SourceHintTreeTest {

    private final SourceHintTree underTest = new SourceHintTree();

    @Test
    void get_givenObject_returnsNotAdaptable() {

        assertThat(underTest.get(Object.class),
                instanceOf(SourceHint.NotAdaptable.class));
    }

    @Test
    void get_givenAdaptableQQ_returnsIsAdaptable() {

        assertThat(underTest.get(Adaptable.class),
                instanceOf(SourceHint.IsAdaptable.class));
    }

    @Test
    void get_givenAdapterRegistry_returnsSoleUpBranch() {

        final SourceHint result = underTest.get(AdapterRegistry.class);

        assertThat(result, has(SourceHint::getUpBranches, arrayContaining(
                AdapterRegistry.class)));
    }

    @Test
    void get_givenDerivedAdapterRegistry_returnsOrderedUpBranches() {

        final SourceHint result = underTest.get(ConcurrentAdapterRegistry.class);

        assertThat(result, has(SourceHint::getUpBranches, arrayContaining(
                ConcurrentAdapterRegistry.class, MappingAdapterRegistry.class, AdapterRegistry.class)));
    }
}
