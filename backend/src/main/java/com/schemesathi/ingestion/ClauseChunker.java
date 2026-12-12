package com.schemesathi.ingestion;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Splits clause text into embedding-sized chunks.
 *
 * <p>Strategy: one clause = one chunk whenever it fits. Only long clauses are split, on
 * sentence boundaries (English ". ? !" and the Devanagari danda "।"), and consecutive
 * parts share {@code overlapSentences} sentences so that a fact sitting on a boundary
 * still appears whole in at least one chunk. Every part keeps the clause id, which is
 * what makes clause-level citations possible.</p>
 */
public class ClauseChunker {

    /** A sentence = text up to and including a terminator, or the trailing remainder. */
    private static final Pattern SENTENCE = Pattern.compile("[^.!?।]+(?:[.!?।]+|$)");

    private final int maxChars;
    private final int overlapSentences;

    public ClauseChunker(int maxChars, int overlapSentences) {
        if (maxChars < 100) throw new IllegalArgumentException("maxChars must be >= 100");
        if (overlapSentences < 0) throw new IllegalArgumentException("overlapSentences must be >= 0");
        this.maxChars = maxChars;
        this.overlapSentences = overlapSentences;
    }

    public List<String> chunk(String text) {
        String clean = normaliseWhitespace(text);
        if (clean.isEmpty()) {
            return List.of();
        }
        if (clean.length() <= maxChars) {
            return List.of(clean);
        }

        List<String> sentences = splitSentences(clean);
        List<String> chunks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        int currentLen = 0;

        for (String sentence : sentences) {
            // A single monster sentence (tables, lists without punctuation): hard-wrap it.
            if (sentence.length() > maxChars) {
                if (!current.isEmpty()) {
                    chunks.add(String.join(" ", current));
                    current.clear();
                    currentLen = 0;
                }
                chunks.addAll(hardWrap(sentence));
                continue;
            }
            if (currentLen + sentence.length() + 1 > maxChars && !current.isEmpty()) {
                chunks.add(String.join(" ", current));
                List<String> overlap = new ArrayList<>(
                        current.subList(Math.max(0, current.size() - overlapSentences), current.size()));
                current = overlap;
                currentLen = overlap.stream().mapToInt(s -> s.length() + 1).sum();
                // If the overlap alone would make the next chunk too long, drop it.
                if (currentLen + sentence.length() + 1 > maxChars) {
                    current.clear();
                    currentLen = 0;
                }
            }
            current.add(sentence);
            currentLen += sentence.length() + 1;
        }
        if (!current.isEmpty()) {
            chunks.add(String.join(" ", current));
        }
        return chunks;
    }

    static List<String> splitSentences(String text) {
        List<String> out = new ArrayList<>();
        Matcher m = SENTENCE.matcher(text);
        while (m.find()) {
            String s = m.group().trim();
            if (!s.isEmpty()) {
                out.add(s);
            }
        }
        return out;
    }

    private List<String> hardWrap(String s) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        while (start < s.length()) {
            int end = Math.min(s.length(), start + maxChars);
            if (end < s.length()) {
                int space = s.lastIndexOf(' ', end);
                if (space > start + maxChars / 2) {
                    end = space;
                }
            }
            parts.add(s.substring(start, end).trim());
            start = end;
        }
        return parts;
    }

    static String normaliseWhitespace(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").trim();
    }
}
