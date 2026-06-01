package net.bzethmayr.lopitol.declarations;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Character.isDigit;

public enum RangeAlphabet {
    NUMERIC {
        @Override
        public List<String> expand(final String start, final String end) {
            final int from = Integer.parseInt(start);
            final int to = Integer.parseInt(end);
            final List<String> result = new ArrayList<>();
            for (int i = from; i <= to; i++) {
                result.add("(" + i + ")");
            }
            return result;
        }

        @Override
        boolean matches(final String raw) {
            return raw.chars().allMatch(Character::isDigit);
        }
    },
    ALPHA_LOWER {
        @Override
        public List<String> expand(final String start, final String end) {
            return expandAlpha(start.charAt(0), end.charAt(0), false);
        }

        @Override
        boolean matches(final String raw) {
            return raw.length() == 1 && isAlphaLower(raw.charAt(0));
        }
    },
    ALPHA_UPPER {
        @Override
        public List<String> expand(final String start, final String end) {
            return expandAlpha(start.charAt(0), end.charAt(0), true);
        }

        @Override
        boolean matches(final String raw) {
            return raw.length() == 1 && isAlphaUpper(raw.charAt(0));
        }
    },
    ROMAN_LOWER {
        @Override
        public List<String> expand(final String start, final String end) {
            return expandRoman(romanValue(start), romanValue(end), false);
        }

        @Override
        boolean matches(final String raw) {
            return isRoman(raw) && raw.chars().allMatch(Character::isLowerCase);
        }
    },
    ROMAN_UPPER {
        @Override
        public List<String> expand(final String start, final String end) {
            return expandRoman(romanValue(start), romanValue(end), true);
        }

        @Override
        boolean matches(final String raw) {
            return isRoman(raw) && raw.chars().allMatch(Character::isUpperCase);
        }
    };

    public abstract List<String> expand(String start, String end);

    abstract boolean matches(String raw);

    public static RangeAlphabet detect(final String start, final String end) {
        for (final RangeAlphabet alpha : values()) {
            if (alpha.matches(start) && alpha.matches(end)) {
                if (alpha == NUMERIC || alpha == ALPHA_LOWER || alpha == ALPHA_UPPER) {
                    return alpha;
                }
                if (romanValue(start) < romanValue(end)) {
                    return alpha;
                }
            }
        }
        throw new IllegalArgumentException(
                "Cannot detect alphabet for range: " + start + " - " + end);
    }

    public static RangeAlphabet detect(final String segment) {
        final String inner = segment.startsWith("(") && segment.endsWith(")")
                ? segment.substring(1, segment.length() - 1)
                : segment;
        if (inner.isEmpty()) return null;
        if (NUMERIC.matches(inner)) return NUMERIC;
        if (ROMAN_LOWER.matches(inner)) return ROMAN_LOWER;
        if (ROMAN_UPPER.matches(inner)) return ROMAN_UPPER;
        if (ALPHA_LOWER.matches(inner)) return ALPHA_LOWER;
        if (ALPHA_UPPER.matches(inner)) return ALPHA_UPPER;
        return null;
    }

    private static List<String> expandAlpha(final char from, final char to, final boolean upper) {
        final List<String> result = new ArrayList<>();
        for (char c = from; c <= to; c++) {
            result.add("(" + c + ")");
        }
        return result;
    }

    private static List<String> expandRoman(final int from, final int to, final boolean upper) {
        final List<String> result = new ArrayList<>();
        for (int i = from; i <= to; i++) {
            result.add("(" + toRoman(i, upper) + ")");
        }
        return result;
    }

    private static boolean isAlphaLower(final char c) {
        return 'a' <= c && c <= 'z';
    }

    private static boolean isAlphaUpper(final char c) {
        return 'A' <= c && c <= 'Z';
    }

    private static final String ROMAN_CHARS = "ivxlcdmIVXLCDM";

    private static boolean isRoman(final String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (ROMAN_CHARS.indexOf(s.charAt(i)) < 0) return false;
        }
        return true;
    }

    static int romanValue(final String s) {
        final String lower = s.toLowerCase();
        int total = 0;
        int prev = 0;
        for (int i = lower.length() - 1; i >= 0; i--) {
            final int cur = ROMAN_VALUES.get(lower.charAt(i));
            total += cur < prev ? -cur : cur;
            prev = cur;
        }
        return total;
    }

    private static String toRoman(final int n, final boolean upper) {
        final StringBuilder sb = new StringBuilder();
        int remaining = n;
        for (final var entry : ROMAN_SYMBOLS) {
            while (remaining >= entry.value()) {
                sb.append(entry.symbol());
                remaining -= entry.value();
            }
        }
        final String result = sb.toString();
        return upper ? result : result.toLowerCase();
    }

    private static final java.util.Map<Character, Integer> ROMAN_VALUES = java.util.Map.of(
            'i', 1, 'v', 5, 'x', 10, 'l', 50, 'c', 100, 'd', 500, 'm', 1000
    );

    private static final List<RomanSymbol> ROMAN_SYMBOLS = List.of(
            new RomanSymbol("M", 1000),
            new RomanSymbol("CM", 900),
            new RomanSymbol("D", 500),
            new RomanSymbol("CD", 400),
            new RomanSymbol("C", 100),
            new RomanSymbol("XC", 90),
            new RomanSymbol("L", 50),
            new RomanSymbol("XL", 40),
            new RomanSymbol("X", 10),
            new RomanSymbol("IX", 9),
            new RomanSymbol("V", 5),
            new RomanSymbol("IV", 4),
            new RomanSymbol("I", 1)
    );

    private record RomanSymbol(String symbol, int value) {}
}
