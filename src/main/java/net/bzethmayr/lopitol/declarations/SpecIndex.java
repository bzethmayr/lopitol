package net.bzethmayr.lopitol.declarations;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import static java.nio.charset.StandardCharsets.UTF_8;

public class SpecIndex {

    private static final Pattern SEGMENT = Pattern.compile("\\([^)]+\\)|\\d+");

    record SpecEntry(String label, boolean reserved) {}

    private final PathTrie<SpecEntry> trie;

    SpecIndex(final PathTrie<SpecEntry> trie) {
        this.trie = trie;
    }

    public RangeQuery normalizeQuery(final RangeQuery query) {
        final List<RangeAlphabet> adjusted = new ArrayList<>();
        boolean changed = false;
        for (int i = 0; i < query.alphabets().size(); i++) {
            final RangeAlphabet qAlpha = query.alphabets().get(i);
            if (qAlpha != null) {
                final RangeAlphabet trieAlpha = trie.childAlphabet(query.segments().subList(0, i));
                if (trieAlpha != null && trieAlpha != qAlpha && sameFamily(qAlpha, trieAlpha)) {
                    adjusted.add(trieAlpha);
                    changed = true;
                    continue;
                }
            }
            adjusted.add(qAlpha);
        }
        return changed ? new RangeQuery(query, adjusted) : query;
    }

    private static boolean sameFamily(final RangeAlphabet a, final RangeAlphabet b) {
        if (a == RangeAlphabet.NUMERIC) return b == RangeAlphabet.NUMERIC;
        final boolean aRoman = a == RangeAlphabet.ROMAN_LOWER || a == RangeAlphabet.ROMAN_UPPER;
        final boolean bRoman = b == RangeAlphabet.ROMAN_LOWER || b == RangeAlphabet.ROMAN_UPPER;
        if (aRoman) return bRoman;
        final boolean aAlpha = a == RangeAlphabet.ALPHA_LOWER || a == RangeAlphabet.ALPHA_UPPER;
        final boolean bAlpha = b == RangeAlphabet.ALPHA_LOWER || b == RangeAlphabet.ALPHA_UPPER;
        if (aAlpha) return bAlpha;
        return false;
    }

    public boolean isValid(final RangeQuery query) {
        final RangeQuery normalized = normalizeQuery(query);
        return normalized.expand().allMatch(trie::contains);
    }

    public boolean contains(final List<String> segments) {
        return trie.contains(segments);
    }

    public Set<String> children(final List<String> segments) {
        return trie.children(segments);
    }

    public List<String> suggest(final List<String> segments) {
        for (int i = segments.size(); i >= 0; i--) {
            final Set<String> kids = trie.children(segments.subList(0, i));
            if (!kids.isEmpty()) {
                final List<String> result = new ArrayList<>(kids);
                result.sort(String::compareTo);
                return result;
            }
        }
        return List.of();
    }

    public static SpecIndex load(final InputStream jsonInput) throws IOException {
        final String content = new String(jsonInput.readAllBytes(), UTF_8);
        final PathTrie<SpecEntry> trie = new PathTrie<>();
        parseFlatEntries(content, trie);
        return new SpecIndex(trie);
    }

    public static SpecIndex build(final Path jsonFile, final List<Path> htmlFiles) throws IOException {
        final PathTrie<SpecEntry> trie = new PathTrie<>();

        final String json = Files.readString(jsonFile, UTF_8);
        walkJson(json, 0, json.length(), trie);

        for (final Path html : htmlFiles) {
            for (final Element el : Jsoup.parse(html.toFile(), "UTF-8").select("[data-title]")) {
                final String dt = Jsoup.parse(el.attr("data-title")).text();
                final List<String> segments = parseDataTitle(dt);
                trie.insert(segments, new SpecEntry(dt, false));
            }
        }

        return new SpecIndex(trie);
    }

    private static List<String> parseDataTitle(final String dt) {
        final List<String> segments = new ArrayList<>();
        final Matcher m = SEGMENT.matcher(dt);
        while (m.find()) {
            segments.add(m.group());
        }
        return segments;
    }

    private static void walkJson(final String json, int pos, final int end, final PathTrie<SpecEntry> trie) {
        while (pos < end) {
            pos = skipWhitespace(json, pos);
            if (pos >= end || json.charAt(pos) != '{') break;

            final int objEnd = findMatchingClose(json, pos, '{', '}');
            final String obj = json.substring(pos, objEnd + 1);

            final String type = extractString(obj, "type");
            final String identifier = extractString(obj, "identifier");
            final String label = extractString(obj, "label");
            final boolean reserved = extractBoolean(obj, "reserved");

            if (("part".equals(type) || "section".equals(type)) && identifier != null) {
                final String[] parts = identifier.split("\\.");
                final List<String> path = Arrays.asList(parts);
                trie.insert(path, new SpecEntry(label != null ? label : identifier, reserved));
            }

            final int childStart = obj.indexOf("\"children\"");
            if (childStart >= 0) {
                final int arrStart = obj.indexOf('[', childStart);
                if (arrStart >= 0) {
                    final int arrEnd = findMatchingClose(obj, arrStart, '[', ']');
                    walkJson(obj, arrStart + 1, arrEnd, trie);
                }
            }

            pos = objEnd + 1;
        }
    }

    private static boolean extractBoolean(final String obj, final String key) {
        return obj.contains("\"" + key + "\": true");
    }

    private static String extractString(final String obj, final String key) {
        final String search = "\"" + key + "\": \"";
        final int start = obj.indexOf(search);
        if (start < 0) return null;
        final int valueStart = start + search.length();
        final int end = obj.indexOf('"', valueStart);
        return end >= 0 ? obj.substring(valueStart, end) : null;
    }

    private static int skipWhitespace(final String s, int pos) {
        while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        return pos;
    }

    private static int findMatchingClose(final String s, int openPos, final char open, final char close) {
        int depth = 0;
        boolean inString = false;
        for (int i = openPos; i < s.length(); i++) {
            final char c = s.charAt(i);
            if (inString) {
                if (c == '"') inString = false;
                continue;
            }
            if (c == '"') { inString = true; continue; }
            if (c == open) depth++;
            if (c == close) {
                depth--;
                if (depth == 0) return i;
            }
        }
        return s.length() - 1;
    }

    private static void parseFlatEntries(final String content, final PathTrie<SpecEntry> trie) {
        int i = content.indexOf('{');
        while (i >= 0) {
            final int end = findMatchingClose(content, i, '{', '}');
            final String entry = content.substring(i, end + 1);
            final List<String> path = extractPath(entry);
            final String label = extractString(entry, "label");
            final boolean reserved = extractBoolean(entry, "reserved");
            if (path != null && !path.isEmpty()) {
                trie.insert(path, new SpecEntry(label != null ? label : String.join(" ", path), reserved));
                final String childAlphaStr = extractString(entry, "childAlphabet");
                if (childAlphaStr != null) {
                    trie.setChildAlphabet(path, RangeAlphabet.valueOf(childAlphaStr));
                }
            }
            i = content.indexOf('{', end + 1);
        }
    }

    private static List<String> extractPath(final String entry) {
        final int start = entry.indexOf("\"path\": [");
        if (start < 0) return null;
        final int arrStart = entry.indexOf('[', start);
        final int arrEnd = findMatchingClose(entry, arrStart, '[', ']');
        final String arr = entry.substring(arrStart + 1, arrEnd);
        final List<String> path = new ArrayList<>();
        final Matcher m = Pattern.compile("\"([^\"]*)\"").matcher(arr);
        while (m.find()) {
            path.add(m.group(1));
        }
        return path;
    }

    public static void main(final String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Usage: SpecIndex <json-file> <html-file>... <output-file>");
            System.exit(1);
        }
        final Path jsonFile = Path.of(args[0]);
        final List<Path> htmlFiles = new ArrayList<>();
        for (int i = 1; i < args.length - 1; i++) {
            htmlFiles.add(Path.of(args[i]));
        }
        final Path outputFile = Path.of(args[args.length - 1]);

        final SpecIndex index = build(jsonFile, htmlFiles);

        final StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        final boolean[] first = {true};
        index.trie.allPaths().forEach(path -> {
            if (!first[0]) sb.append(",\n");
            first[0] = false;
            sb.append("  {\"path\":[");
            for (int i = 0; i < path.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append('"').append(escape(path.get(i))).append('"');
            }
            final SpecEntry entry = index.trie.valuesAt(path).stream().findFirst().orElse(null);
            final String lbl = entry != null ? entry.label() : "";
            final boolean reserved = entry != null && entry.reserved();
            sb.append("],\"label\":\"").append(escape(lbl)).append("\",\"reserved\":").append(reserved);
            final RangeAlphabet childAlpha = index.trie.childAlphabet(path);
            if (childAlpha != null) {
                sb.append(",\"childAlphabet\":\"").append(childAlpha.name()).append("\"");
            }
            sb.append("}");
        });
        sb.append("\n]\n");

        Files.writeString(outputFile, sb.toString(), UTF_8);
    }

    private static String escape(final String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
