package net.bzethmayr.lopitol.types.demographics;

import net.bzethmayr.lopitol.declarations.Citation;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Citation("170.207(a)(1)")
@Citation("p-170.315(a)(12)")
public interface NamesPerson {
    Pattern SPLITTER = Pattern.compile("\\s+");

    String fullName();
    String namePart(final int index);
    String namePart(final String usage);

    static String[] splitPart(final String namePart) {
        if (Objects.isNull(namePart)) {
            return new String[0];
        }
        return SPLITTER.split(namePart.trim());
    }

    static Stream<String> cleanPart(final String... splits) {
        return Stream.of(splits)
                .filter(Objects::nonNull)
                .filter(Predicate.not(String::isBlank));
    }

    static String joinPart(final String... splits) {
        return cleanPart(splits)
                .collect(joining(" "));
    }

    static String normalPart(final String namePart) {
        return joinPart(splitPart(namePart));
    }
}
