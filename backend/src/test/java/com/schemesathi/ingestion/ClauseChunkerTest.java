package com.schemesathi.ingestion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClauseChunkerTest {

    @Test
    void shortClauseStaysOneChunk() {
        ClauseChunker chunker = new ClauseChunker(200, 1);
        assertThat(chunker.chunk("  Benefit is   Rs 6000 per year.\n Paid in three instalments. "))
                .containsExactly("Benefit is Rs 6000 per year. Paid in three instalments.");
    }

    @Test
    void blankTextGivesNoChunks() {
        assertThat(new ClauseChunker(200, 1).chunk("   ")).isEmpty();
    }

    @Test
    void longClauseSplitsOnSentencesWithOverlap() {
        ClauseChunker chunker = new ClauseChunker(120, 1);
        String a = "Applicant must be a resident here.";   // 34 chars
        String b = "Applicant must be aged 21 or more.";   // 34
        String c = "Family income must be under limit.";   // 34
        String d = "Apply online or at the CSC centre.";   // 34
        List<String> chunks = chunker.chunk(String.join(" ", a, b, c, d));

        assertThat(chunks).containsExactly(String.join(" ", a, b, c), String.join(" ", c, d));
        // Overlap: sentence c appears in both chunks, so a fact on the boundary is never cut in half.
        assertThat(chunks).allSatisfy(ch -> assertThat(ch.length()).isLessThanOrEqualTo(120));
    }

    @Test
    void overlapIsDroppedWhenItWouldOverflow() {
        ClauseChunker chunker = new ClauseChunker(100, 1);
        String s1 = "Sentence one talks about the age limit of the scheme.";
        String s2 = "Sentence two talks about the income limit for the family.";
        List<String> chunks = chunker.chunk(s1 + " " + s2);
        assertThat(chunks).containsExactly(s1, s2);
    }

    @Test
    void splitsOnDevanagariDanda() {
        List<String> sentences = ClauseChunker.splitSentences("लाभ ₹1500 प्रति माह है। आवेदन ऑनलाइन करें।");
        assertThat(sentences).containsExactly("लाभ ₹1500 प्रति माह है।", "आवेदन ऑनलाइन करें।");
    }

    @Test
    void hardWrapsAnUnpunctuatedWall() {
        ClauseChunker chunker = new ClauseChunker(100, 0);
        String wall = "word ".repeat(80).trim(); // 399 chars, no full stop
        List<String> chunks = chunker.chunk(wall);
        assertThat(chunks).hasSizeGreaterThanOrEqualTo(4);
        assertThat(chunks).allSatisfy(c -> assertThat(c.length()).isLessThanOrEqualTo(100));
    }

    @Test
    void rejectsSillyConfig() {
        assertThatThrownBy(() -> new ClauseChunker(10, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
