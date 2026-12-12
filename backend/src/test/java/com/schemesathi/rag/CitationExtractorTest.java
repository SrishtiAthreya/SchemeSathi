package com.schemesathi.rag;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CitationExtractorTest {

    private final CitationExtractor extractor = new CitationExtractor();

    @Test
    void collectsMarkersInOrderOfFirstUse() {
        var r = extractor.extract("You get ₹6000 a year [S2]. It is paid in 3 parts [S1, S2].", 3);
        assertThat(r.usedSources()).containsExactly(2, 1);
        assertThat(r.answer()).isEqualTo("You get ₹6000 a year [S2]. It is paid in 3 parts [S1, S2].");
    }

    @Test
    void dropsInventedMarkers() {
        var r = extractor.extract("Fact one [S1]. Made-up fact [S9]. Mixed [S2, S7].", 2);
        assertThat(r.usedSources()).containsExactly(1, 2);
        assertThat(r.answer()).isEqualTo("Fact one [S1]. Made-up fact. Mixed [S2].");
    }

    @Test
    void handlesNoCitations() {
        var r = extractor.extract("No sources here.", 3);
        assertThat(r.usedSources()).isEmpty();
        assertThat(r.answer()).isEqualTo("No sources here.");
    }

    @Test
    void worksWithDevanagariText() {
        var r = extractor.extract("हर महीने ₹1500 मिलते हैं [S1]।", 1);
        assertThat(r.usedSources()).containsExactly(1);
    }
}
