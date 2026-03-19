package net.bzethmayr.lopitol.types.demographics;

import java.util.stream.IntStream;

public enum CommonNameSenses implements NameSense {
    WESTERN_SECULAR("given", "first", "middle", "family", "last") {
        @Override
        public int[] useParts(String[] parts, String usage) {
            return switch (usage) {
                case "given", "first" -> parts.length > 0
                        ? new int[]{0}
                        : null;
                case "middle" -> parts.length > 2
                        ? IntStream.rangeClosed(1, parts.length - 2).toArray()
                        : null;
                case "family", "last" -> parts.length > 1
                        ? new int[]{parts.length - 1}
                        : null;
                default -> null;
            };
        }
    },
    EASTERN("family", "given") {
        @Override
        public int[] useParts(String[] parts, String usage) {
            return switch (usage) {
                case "family" -> parts.length > 0
                        ? new int[]{0}
                        : null;
                case "given" -> parts.length > 1
                        ? IntStream.rangeClosed(1, parts.length - 1).toArray()
                        : null;
                default -> null;
            };
        }
    },
    CORPORATE {
        @Override
        public int[] useParts(String[] parts, String usage) {
            return IntStream.range(0, parts.length).toArray();
        }
        @Override
        public int orderParts(String left, String right) {
            return 1;
        }
    };

    private final String[] partOrder;

    CommonNameSenses(final String... partOrder) {
        this.partOrder = partOrder;
    }

    public int orderParts(final String left, final String right) {
        final int leftPos = IntStream.range(0, partOrder.length)
                .filter(x -> left.equals(partOrder[x]))
                .findFirst()
                .orElse(Integer.MIN_VALUE);
        final int rightPos = IntStream.range(0, partOrder.length)
                .filter(x -> right.equals(partOrder[x]))
                .findFirst()
                .orElse(Integer.MAX_VALUE);
        return Integer.compare(leftPos, rightPos);
    }
}
