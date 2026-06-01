package net.bzethmayr.lopitol.declarations;

import org.hamcrest.Matcher;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

import static net.zethmayr.fungu.test.MatcherFactory.has;
import static org.hamcrest.Matchers.describedAs;
import static org.hamcrest.Matchers.is;

public interface TestsWithPaths {
    List<String> PATH_170_315_A = List.of("170", "315", "(a)");
    List<String> PATH_170_315_A_1 = List.of("170", "315", "(a)", "(1)");
    List<String> PATH_170_315_A_1_I = List.of("170", "315", "(a)", "(1)", "(i)");
    List<String> PATH_170_315_A_1_II = List.of("170", "315", "(a)", "(1)", "(ii)");
    List<String> PATH_170_315_A_9 = List.of("170", "315", "(a)", "(9)");
    List<String> PATH_170_315_A_9_II_B = List.of("170", "315", "(a)", "(9)", "(ii)", "(B)");
    List<String> PATH_170_315_A_9_II_B_1 = List.of("170", "315", "(a)", "(9)", "(ii)", "(B)", "(1)");

    default PathTrie<String> trieWithSpecPaths() {
        final PathTrie<String> trie = new PathTrie<>();
        trie.insert(PATH_170_315_A, "170.315(a)");
        trie.insert(PATH_170_315_A_1, "170.315(a)(1)");
        trie.insert(PATH_170_315_A_1_I, "170.315(a)(1)(i)");
        trie.insert(PATH_170_315_A_1_II, "170.315(a)(1)(ii)");
        trie.insert(PATH_170_315_A_9, "170.315(a)(9)");
        trie.insert(PATH_170_315_A_9_II_B, "170.315(a)(9)(ii)(B)");
        trie.insert(PATH_170_315_A_9_II_B_1, "170.315(a)(9)(ii)(B)(1)");
        return trie;
    }

    default <V> Matcher<PathTrie<V>> containsPath(final List<String> path) {
        return has(
                (Function<PathTrie<V>, Boolean>) t -> t.contains(path),
                describedAs("contains " + path, is(true))
        );
    }

    default <V> Matcher<PathTrie<V>> hasValuesAt(final List<String> path, final Matcher<? super Set<V>> expectation) {
        return has(
                (Function<PathTrie<V>, Set<V>>) t -> t.valuesAt(path),
                describedAs("valuesAt " + path, expectation)
        );
    }

    default <V> Matcher<PathTrie<V>> hasChildren(final List<String> path, final Matcher<? super Set<String>> expectation) {
        return has(
                (Function<PathTrie<V>, Set<String>>) t -> t.children(path),
                describedAs("children of " + path, expectation)
        );
    }
}
