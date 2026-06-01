package net.bzethmayr.lopitol.declarations;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.*;

class PathTrieTest implements TestsWithPaths {

    @Test
    void insertAndContains_singleSegment() {
        final PathTrie<String> trie = new PathTrie<>();
        trie.insert(List.of("foo"), "bar");
        assertTrue(trie.contains(List.of("foo")));
        assertFalse(trie.contains(List.of("bar")));
    }

    @Test
    void insertAndContains_multiSegment() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertTrue(trie.contains(PATH_170_315_A));
        assertTrue(trie.contains(PATH_170_315_A_1));
        assertFalse(trie.contains(List.of("170", "315", "(a)", "(999)")));
    }

    @Test
    void contains_falseForPartialPath() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertTrue(trie.contains(List.of("170")));
        assertFalse(trie.contains(List.of("170", "315", "(b)")));
    }

    @Test
    void children_returnsDirectChildren() {
        final PathTrie<String> trie = trieWithSpecPaths();
        final Set<String> kids = trie.children(PATH_170_315_A_1);
        assertThat(kids, containsInAnyOrder("(i)", "(ii)"));
    }

    @Test
    void children_emptyForUnknownPath() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertTrue(trie.children(List.of("nonexistent")).isEmpty());
    }

    @Test
    void children_emptyForLeaf() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertTrue(trie.children(PATH_170_315_A_1_I).isEmpty());
    }

    @Test
    void valuesAt_returnsValues() {
        final PathTrie<String> trie = trieWithSpecPaths();
        final Set<String> vals = trie.valuesAt(PATH_170_315_A);
        assertEquals(Set.of("170.315(a)"), vals);
    }

    @Test
    void valuesAt_emptyForUnknownPath() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertTrue(trie.valuesAt(List.of("x", "y")).isEmpty());
    }

    @Test
    void insert_duplicatePathAccumulatesValues() {
        final PathTrie<String> trie = new PathTrie<>();
        final List<String> path = List.of("a");
        trie.insert(path, "v1");
        trie.insert(path, "v2");
        assertEquals(Set.of("v1", "v2"), trie.valuesAt(path));
    }

    @Test
    void valuesDescendant_includesAllDescendantValues() {
        final PathTrie<String> trie = trieWithSpecPaths();
        final Set<String> all = trie.valuesDescendant(PATH_170_315_A);
        assertThat(all, containsInAnyOrder(
                "170.315(a)", "170.315(a)(1)",
                "170.315(a)(1)(i)", "170.315(a)(1)(ii)",
                "170.315(a)(9)", "170.315(a)(9)(ii)(B)",
                "170.315(a)(9)(ii)(B)(1)"
        ));
    }

    @Test
    void valuesDescendant_emptyForUnknownPath() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertTrue(trie.valuesDescendant(List.of("x")).isEmpty());
    }

    @Test
    void allPaths_returnsAllTerminalPaths() {
        final PathTrie<String> trie = trieWithSpecPaths();
        final var paths = trie.allPaths().toList();
        assertEquals(7, paths.size());
        assertTrue(paths.contains(PATH_170_315_A));
        assertTrue(paths.contains(PATH_170_315_A_1_I));
        assertTrue(paths.contains(PATH_170_315_A_1_II));
        assertTrue(paths.contains(PATH_170_315_A_9));
        assertTrue(paths.contains(PATH_170_315_A_9_II_B_1));
    }

    @Test
    void navigate_returnsNullForUnknown() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertNull(trie.navigate(List.of("x")));
    }

    @Test
    void navigate_returnsNodeForKnownPath() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertNotNull(trie.navigate(PATH_170_315_A));
    }

    @Test
    void childAlphabet_rootIsNumeric() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertEquals(RangeAlphabet.NUMERIC, trie.childAlphabet(List.of()));
    }

    @Test
    void childAlphabet_atPartLevelIsNumeric() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertEquals(RangeAlphabet.NUMERIC, trie.childAlphabet(List.of("170")));
    }

    @Test
    void childAlphabet_atLetterLevelIsAlphaLower() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertEquals(RangeAlphabet.ALPHA_LOWER, trie.childAlphabet(List.of("170", "315")));
    }

    @Test
    void childAlphabet_atNumberLevelIsNumeric() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertEquals(RangeAlphabet.NUMERIC, trie.childAlphabet(PATH_170_315_A));
    }

    @Test
    void childAlphabet_atRomanLevelIsRomanLower() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertEquals(RangeAlphabet.ROMAN_LOWER, trie.childAlphabet(PATH_170_315_A_1));
    }

    @Test
    void childAlphabet_returnsNullForUnknown() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertNull(trie.childAlphabet(List.of("x")));
    }

    @Test
    void childAlphabet_returnsNullForLeaf() {
        final PathTrie<String> trie = trieWithSpecPaths();
        assertNull(trie.childAlphabet(PATH_170_315_A_9_II_B_1));
    }

    @Test
    void allPaths_returnsPathsInInsertionOrder() {
        final PathTrie<String> trie = trieWithSpecPaths();
        final var paths = trie.allPaths().toList();
        assertEquals(7, paths.size());
        assertThat(paths, contains(
                PATH_170_315_A,
                PATH_170_315_A_1,
                PATH_170_315_A_1_I,
                PATH_170_315_A_1_II,
                PATH_170_315_A_9,
                PATH_170_315_A_9_II_B,
                PATH_170_315_A_9_II_B_1
        ));
    }
}
