package net.bzethmayr.lopitol.declarations;

import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class PathTrie<V> {

    private final Node<V> root = new Node<>();

    static class Node<V> {
        final Map<String, Node<V>> children = new LinkedHashMap<>();
        final Set<V> values = new HashSet<>();
        RangeAlphabet childAlphabet;
    }

    public void insert(final List<String> segments, final V value) {
        Node<V> node = root;
        for (final String segment : segments) {
            final Node<V> child = node.children.computeIfAbsent(segment, k -> new Node<>());
            if (node.childAlphabet == null) {
                node.childAlphabet = RangeAlphabet.detect(segment);
            }
            node = child;
        }
        node.values.add(value);
    }

    public Node<V> navigate(final List<String> segments) {
        Node<V> node = root;
        for (final String segment : segments) {
            node = node.children.get(segment);
            if (node == null) return null;
        }
        return node;
    }

    public boolean contains(final List<String> segments) {
        return navigate(segments) != null;
    }

    public Set<String> children(final List<String> segments) {
        final Node<V> node = navigate(segments);
        return node != null ? node.children.keySet() : Set.of();
    }

    public RangeAlphabet childAlphabet(final List<String> segments) {
        final Node<V> node = navigate(segments);
        return node != null ? node.childAlphabet : null;
    }

    public void setChildAlphabet(final List<String> segments, final RangeAlphabet alphabet) {
        final Node<V> node = navigate(segments);
        if (node != null) {
            node.childAlphabet = alphabet;
        }
    }

    public Set<V> valuesAt(final List<String> segments) {
        final Node<V> node = navigate(segments);
        return node != null ? Set.copyOf(node.values) : Set.of();
    }

    public Set<V> valuesDescendant(final List<String> segments) {
        final Node<V> start = navigate(segments);
        if (start == null) return Set.of();
        final Set<V> all = new HashSet<>(start.values);
        collectValues(start, all);
        return all;
    }

    private void collectValues(final Node<V> node, final Set<V> acc) {
        for (final Node<V> child : node.children.values()) {
            acc.addAll(child.values);
            collectValues(child, acc);
        }
    }

    public Stream<List<String>> allPaths() {
        final Stream.Builder<List<String>> builder = Stream.builder();
        walk(root, List.of(), builder);
        return builder.build();
    }

    private void walk(final Node<V> node, final List<String> prefix, final Stream.Builder<List<String>> builder) {
        if (!node.values.isEmpty()) {
            builder.add(prefix);
        }
        for (final Map.Entry<String, Node<V>> entry : node.children.entrySet()) {
            final List<String> next = new java.util.ArrayList<>(prefix);
            next.add(entry.getKey());
            walk(entry.getValue(), next, builder);
        }
    }
}
