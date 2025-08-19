package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.zethmayr.fungu.core.SuppressionConstants.ACTUALLY_CHECKED;
import static net.zethmayr.fungu.core.TypeHelper.allows;
import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.TestConstants.EXPECTED;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * This approach is available, but easily leads to circular references.
 * It has some benefit of simplicity,
 * detriments of unpredictable branch depth, arguable clutter, lack of introspectability,
 * and reduced interoperability.
 */
class AdHocAdaptableTest implements TestsAdaptable {
    /*
     * Note circular references between classes since no registry is present to break cycle
     */
    TestRoot root;

    private static class TestRoot implements Adaptable<TestRoot> {
        private final Map<String, TestTrunk> namedTrunks = new HashMap<>();

        @Override
        @SuppressWarnings(ACTUALLY_CHECKED)
        public <T> T adaptTo(final Class<T> target, final Object... arguments) {
            if (allows(String.class, target)) {
                return (T) "/";
            } else if (allows(TestTrunk.class, target)) {
                return (T) namedTrunks.computeIfAbsent((String) arguments[0], s -> new TestTrunk(s, this));
            }
            return null;
        }
    }

    private record TestTrunk(String name, TestRoot root) implements Adaptable<TestTrunk> {
        @Override
        @SuppressWarnings(ACTUALLY_CHECKED)
        public <T> T adaptTo(final Class<T> target, final Object... arguments) {
            if (allows(String.class, target)) {
                return (T) (root.adaptTo(String.class) + name);
            } else if (allows(TestRoot.class, target)) {
                return (T) root;
            }
            return null;
        }
    }

    @BeforeEach
    void setUpUnderTest() {
        root = new TestRoot();
    }

    @Test
    void adaptTo_toObject_returnsNull() {
        assertThat(root, hasNoObjectAdaptation());
    }

    @Test
    void adaptTo_fromRoot_toString_whenAdHoc_returnsString() {

        assertThat(root, adaptsToRootSymbol());
    }

    @Test
    void adaptTo_fromRoot_toStringToken_whenAdHoc_returnsNull() {
        /*
         * both because we didn't implement that overload,
         * and we aren't using a registered variant that would look up as a type.
         */

        assertThat(root, adaptsToNull(new TypeReference<String>() {}));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenString_whenAdHoc_returnsTrunk() {

        final TestTrunk result = root.adaptTo(TestTrunk.class, EXPECTED);

        assertThat(result, allOf(
                has(TestTrunk::name, EXPECTED),
                adaptsTo(String.class, is("/" + EXPECTED))
        ));
    }

    @Test
    void adaptTo_fromNowhere_toClass_returnsNull() {
        final Nowhere underTest = new Nowhere();

        assertThat(underTest, allOf(
                adaptsToNull(String.class), adaptsToNull(new TypeReference<String>() {})
        ));
    }
}
