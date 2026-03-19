package net.bzethmayr.lopitol.types.demographics;

import net.zethmayr.fungu.Fork;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static net.bzethmayr.lopitol.types.demographics.CommonNameSenses.CORPORATE;
import static net.bzethmayr.lopitol.types.demographics.CommonNameSenses.WESTERN_SECULAR;
import static net.bzethmayr.lopitol.types.demographics.NameSense.reverseParts;
import static net.zethmayr.fungu.ForkFactory.over;

public record PersonName(String[] parsedName, NameSense... interpretations)
        implements NamesPerson {

    public static PersonName fromFullName(final PersonName fullName) {
        return new PersonName(
                NamesPerson.cleanPart(fullName.parsedName).toArray(String[]::new),
                fullName.interpretations);
    }

    public static PersonName fromFullName(final String fullName, final NameSense... interpretations) {
        return new PersonName(NamesPerson.splitPart(fullName), interpretations);
    }

    public static PersonName fromFullName(final String fullName) {
        return fromFullName(fullName, NamesPerson.splitPart(fullName).length > 1 ? WESTERN_SECULAR : CORPORATE);
    }

    public PersonName reNamed(final String[] parsedName) {
        return new PersonName(parsedName, interpretations);
    }

    public PersonName reNamed(final String fullName) {
        return fromFullName(fullName, interpretations);
    }

    public PersonName reInterpreted(final NameSense... interpretations) {
        return new PersonName(parsedName, interpretations);
    }

    public PersonName preInterpreted(final NameSense... interpretations) {
        return new PersonName(parsedName, Stream.concat(
                Stream.of(interpretations),
                Stream.of(this.interpretations)
        ).toArray(NameSense[]::new));
    }

    public PersonName postInterpreted(final NameSense... interpretations) {
        return new PersonName(parsedName, Stream.concat(
                Stream.of(this.interpretations),
                Stream.of(interpretations)
        ).toArray(NameSense[]::new));
    }

    @Override
    public String fullName() {
        return NamesPerson.joinPart(parsedName);
    }

    @Override
    public String namePart(int index) {
        return -1 < index && index < parsedName.length
                ? parsedName[index]
                : null;
    }

    @Override
    public String namePart(String usage) {
        final Fork<NameSense, int[]> found = Stream.of(interpretations)
                .map(over(ns -> ns.useParts(parsedName, usage)))
                .filter(f -> f.bottom() != null)
                .findFirst()
                .orElse(null);
        if (found == null) {
            return null;
        }
        final int order = found.top().orderParts(usage, usage);
        final int[] components = found.bottom();
        if (order != 0) {
            Arrays.sort(components);
        }
        if (order < 0) {
            reverseParts(components);
        }
        return NamesPerson.joinPart(IntStream.of(components).mapToObj(this::namePart).toArray(String[]::new));
    }
}
