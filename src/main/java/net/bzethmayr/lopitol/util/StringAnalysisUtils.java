package net.bzethmayr.lopitol.util;

import net.zethmayr.fungu.Fork;
import net.zethmayr.fungu.ForkFactory;
import net.zethmayr.fungu.core.ExceptionFactory;

import java.util.List;
import java.util.stream.IntStream;

import static java.lang.Integer.min;
import static net.zethmayr.fungu.Fork.testingTop;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseStaticsOnly;
import static net.zethmayr.fungu.core.ExceptionFactory.impossibleBecause;

public final class StringAnalysisUtils {
    private static final String DEFAULT_UNUSED_SEPARATOR = String.copyValueOf(new char[]{7});

    private StringAnalysisUtils() {
        throw becauseStaticsOnly();
    }

    public static int[] zFunction(final String basis) {
        final int n = basis.codePointCount(0, basis.length());
        final int[] z = new int[n];
        int left = 0, right = 0;
        for (int i = 1; i < n; i++) {
            if (i < right) {
                z[i] = min(right - i, z[i - left]);
            }
            while (i + z[i] < n && basis.codePointAt(z[i]) == basis.codePointAt(i + z[i])) {
                z[i]++;
            }
            if (i + z[i] > right) {
                left = i;
                right = i + z[i];
            }
        }
        return z;
    }

    public static String maximumPrefix(final String prefix, final String suffix) {
        return maximumPrefix(prefix, suffix, DEFAULT_UNUSED_SEPARATOR);
    }

    public static String maximumPrefix(final String prefix, final String suffix, final String separator) {
        final String basis = suffix + separator + prefix;
        final int[] z = zFunction(basis);
        int offset = suffix.length() + separator.length();
        int overlap = 0;

        for (int i = offset; i < z.length; i++) {
            int remaining = z.length - i;
            if (z[i] == remaining) overlap = remaining;
        }

        return prefix.substring(0, prefix.length() - overlap);
    }
}
