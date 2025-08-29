package net.bzethmayr.lopitol.capabilities.adaptability.extension;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder.*;
import static net.zethmayr.fungu.test.TestConstants.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ParameterRebinderTest {

    private static class TestSource implements Adaptable<TestSource> {
    }

    private TestSource source;
    private Object[] arguments = new Object[0];

    @BeforeEach
    void setUpSource() {
        source = new TestSource();
    }

    private Adaptation<TestSource, String> targetReturns(final String expected) {
        final Adaptation<TestSource, String> target = mock();
        doReturn(expected).when(target).apply(any(), any());
        return target;
    }

    @Test
    void rebinds_givenNoRebinders_passesUnaltered() {
        final Adaptation<TestSource, String> target = targetReturns(SHIBBOLETH);
        final Adaptation<TestSource, String> underTest = rebinds(target);
        final Object[] arguments = new Object[]{EXPECTED};

        assertThat(underTest.apply(source, arguments), is(SHIBBOLETH));

        verify(target).apply(source, arguments);
    }

    @Test
    void rebinds_givenRebinderReturnsNull_returnsNop() {
        final Adaptation<TestSource, String> target = targetReturns(UNEXPECTED);
        final Adaptation<TestSource, String> underTest = rebinds(target, (t, a) -> null);

        assertThat(underTest.apply(source, arguments), nullValue());

        verify(target).getParameterTypes();
        verifyNoMoreInteractions(target);
    }

    @Test
    void rejectExcessArguments_givenEmpty_returnsEmpty() {

        assertThat(rejectExcessArguments().apply(new Class<?>[0], new Object[0]), emptyArray());
    }

    @Test
    void rejectExcessArguments_givenTooMany_throws() {

        final IllegalArgumentException result = assertThrows(IllegalArgumentException.class, () ->
                rejectExcessArguments().apply(new Class<?>[0], new Object[1]));

        assertThat(result.getMessage(), allOf(
                containsString("Extra values"),
                containsString("null")
        ));
    }

    @Test
    void silentlyCheckTypes_givenTypeMismatch_returnsNull() {

        assertNull(silentlyCheckTypes().apply(new Class<?>[]{String.class}, new Object[]{0}));
    }

    @Test
    void silentlyCheckTypes_givenTypeMatch_returnsArguments() {
        final Object[] arguments = {EXPECTED};

        assertThat(silentlyCheckTypes().apply(new Class<?>[]{String.class}, arguments), sameInstance(arguments));
    }

    @Test
    void loudlyCheckTypes_givenTypeMismatch_throws() {
        final Object[] arguments = {1};
        final Class<?>[] types = {String.class};

        final IllegalArgumentException result = assertThrows(IllegalArgumentException.class,
                () -> loudlyCheckTypes().apply(types, arguments));

        assertThat(result.getMessage(), allOf(
                containsString("Cannot fulfill 0:"),
                containsString("class java.lang.String"),
                containsString("with 1")
        ));
    }

    @Test
    void silenceNullArguments_givenNullArgument_returnsNull() {
        final Object[] arguments = new Object[1];
        final Class<?>[] types = {};

        assertNull(silenceNullArguments().apply(types, arguments));
    }
}
