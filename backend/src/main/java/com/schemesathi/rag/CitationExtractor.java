package com.schemesathi.rag;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the [S1], [S2]... markers the model put in its answer.
 *
 * <p>We give each retrieved clause a marker in the prompt and ask the model to cite them.
 * After the answer comes back we (1) keep only markers that really exist, so the model
 * cannot invent a source, and (2) return the list of sources it actually used, in order.</p>
 */
public class CitationExtractor {

    /** Matches [S1] and also grouped forms like [S1, S3] or [S1][S2]. */
    private static final Pattern GROUP = Pattern.compile("\\[(S\\d+(?:\\s*,\\s*S\\d+)*)]");
    private static final Pattern SINGLE = Pattern.compile("S(\\d+)");

    public record Result(String answer, List<Integer> usedSources) {
    }

    /**
     * @param answer      raw model output
     * @param sourceCount how many sources were in the prompt (valid markers are 1..sourceCount)
     */
    public Result extract(String answer, int sourceCount) {
        if (answer == null) {
            return new Result("", List.of());
        }
        Set<Integer> used = new LinkedHashSet<>();
        StringBuilder out = new StringBuilder();
        Matcher group = GROUP.matcher(answer);
        while (group.find()) {
            List<String> valid = new ArrayList<>();
            Matcher single = SINGLE.matcher(group.group(1));
            while (single.find()) {
                int n = Integer.parseInt(single.group(1));
                if (n >= 1 && n <= sourceCount) {
                    used.add(n);
                    valid.add("S" + n);
                }
            }
            String replacement = valid.isEmpty() ? "" : "[" + String.join(", ", valid) + "]";
            group.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        group.appendTail(out);
        String cleaned = out.toString().replaceAll("[ \\t]+([.,;:।])", "$1").replaceAll("[ \\t]{2,}", " ").trim();
        return new Result(cleaned, List.copyOf(used));
    }
}
