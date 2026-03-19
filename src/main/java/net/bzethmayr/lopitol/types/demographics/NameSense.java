package net.bzethmayr.lopitol.types.demographics;

public interface NameSense {
    int[] NO_PARTS = new int[0];
    static int[] noParts() {
        return NO_PARTS;
    }
    int[] useParts(final String[] parts, final String usage);

    static void reverseParts(final int[] parts) {
        final int n = parts.length;
        int swap;
        for (int lo = 0; lo < n / 2; lo++) {
            final int hi = n - lo - 1;
            swap = parts[lo];
            parts[lo] = parts[hi];
            parts[hi] = swap;
        }
    }

    /**
     * @see Comparable#compareTo(Object) 
     * @param left the left-side part name
     * @param right the right-side part name
     * @return the left-relative ordering
     */
    int orderParts(final String left, final String right);
    
    default NameSense reparameterize(final int[] parameters) {
        return this;
    }
}
