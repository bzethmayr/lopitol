package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.types.meta.TypeToken;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static net.bzethmayr.lopitol.capabilities.Adaptable.nary;
import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.TestConstants.EXPECTED;
import static net.zethmayr.fungu.test.TestConstants.NOT_EVEN_WRONG;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class StaticallyRegisteringAdaptableTest {

    private static class TestRoot extends StaticallyRegisteringAdaptable<TestRoot> {
        static {
            getRegistry().registerAdaptation(TestRoot.class, String.class, nary(x -> "/"));
        }

        private enum Roots {
            ONLY {
                private final AtomicReference<TestRoot> lazy = new AtomicReference<>();

                TestRoot get() {
                    return lazy.updateAndGet(r -> r == null ? new TestRoot() : r);
                }
            };
            abstract TestRoot get();
        }

        public static TestRoot getRoot() {
            return Roots.ONLY.get();
        }
    }

    private static class TestTrunk extends StaticallyRegisteringAdaptable<TestTrunk> {
        private static final Map<String, TestTrunk> NAMED_TRUNKS = new HashMap<>();
        static {
            getRegistry().registerAdaptation(TestRoot.class, TestTrunk.class, nary((s, a) ->
                    NAMED_TRUNKS.computeIfAbsent((String) a[0], TestTrunk::new), String.class));
            getRegistry().registerAdaptation(TestTrunk.class, TestRoot.class, x -> TestRoot.getRoot());
            getRegistry().registerAdaptation(TestTrunk.class, String.class,  t -> TestRoot.getRoot().adaptTo(String.class) +  t.name);
            getRegistry().registerAdaptation(TestTrunk.class, new TypeToken.TypeReference<>() {
                }, t -> List.of(TestRoot.getRoot().adaptTo(String.class), t.name));
        }
        private final String name;
        private TestTrunk(final String name) {
            this.name = name;
        }
    }

    @Test
    void adaptTo_fromRoot_toString_returnsRootSymbol() {
        final TestRoot underTest = TestRoot.getRoot();

        assertThat(underTest.adaptTo(String.class), is("/"));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenName_returnsNamedTrunk() {
        final TestRoot underTest = TestRoot.getRoot();

        final TestTrunk result = underTest.adaptTo(TestTrunk.class, EXPECTED);

        assertThat(result, allOf(
                instanceOf(TestTrunk.class),
                has(t -> t.name, EXPECTED),
                has(t -> t.adaptTo(String.class), "/" + EXPECTED)
        ));
    }

    @Test
    void adaptTo_fromTrunk_toRoot_returnsRoot() {
        final TestTrunk underTest = new TestTrunk(EXPECTED);

        final TestRoot result = underTest.adaptTo(TestRoot.class);

        assertThat(result, sameInstance(TestRoot.getRoot()));
    }

//    @Test
//    void adaptTo_fromRoot_toTrunk_givenNothing_whenUnchecked_throwsAbe() {
//        final TestRoot underTest = TestRoot.getRoot();
//
//        assertThrows(ArrayIndexOutOfBoundsException.class, () -> underTest.adaptTo(TestTrunk.class));
//    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenNothing_whenChecked_throwsIae() {
        final TestRoot underTest = TestRoot.getRoot();

        assertThrows(IllegalArgumentException.class, () -> underTest.adaptTo(TestTrunk.class));
    }

//    @Test
//    void adaptTo_fromRoot_toTrunk_givenObject_whenUnchecked_throwsCce() {
//        final TestRoot underTest = TestRoot.getRoot();
//
//        assertThrows(ClassCastException.class, () -> underTest.adaptTo(TestTrunk.class, NOT_EVEN_WRONG));
//    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_whenChecked_throwsIae() {
        final TestRoot underTest = TestRoot.getRoot();

        assertThrows(IllegalArgumentException.class, () -> underTest.adaptTo(TestTrunk.class, NOT_EVEN_WRONG));
    }

    @Test
    void adaptTo_fromTrunk_toStringList_returnsList() {
        final TestTrunk underTest = new TestTrunk(EXPECTED);

    }
}
