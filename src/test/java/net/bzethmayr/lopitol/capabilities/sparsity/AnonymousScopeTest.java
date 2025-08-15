package net.bzethmayr.lopitol.capabilities.sparsity;

import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * In MUMPS, each line defines a separate scope.
 */
public class AnonymousScopeTest {

    /**
     * It is generally not advised to test language features,
     * but this feature being rather fringe,
     * it seems salutary to demonstrate it.
     */
    @Test
    void anonymousScope_isConfinedToSelf() {
        final String immutable = "I am in method scope";
        final String mutable = "I am initialized in method scope";

        {
            // Neither of the above can be shadowed in an anonymous block
            final String blockImmutable = "I am in anonymous block scope";
            String blockMutable = "I am initialized in anonymous block scope";
            Stream.of(blockImmutable, blockMutable)
                    .forEach(s -> assertThat(s, allOf(
                           containsString("anonymous block"),
                           not(containsString("method"))
                    )));
        }

        final String blockImmutable = "I am newly declared in method scope";
        String blockMutable = "I am newly initialized in method scope";

        Stream.of(immutable, mutable, blockImmutable, blockMutable)
                .forEach(s -> assertThat(s, allOf(
                        containsString("method"),
                        not(containsString("anonymous block"))
                )));
    }
}
