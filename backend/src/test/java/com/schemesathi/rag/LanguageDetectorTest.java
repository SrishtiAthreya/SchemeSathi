package com.schemesathi.rag;

import com.schemesathi.common.Language;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LanguageDetectorTest {

    private final LanguageDetector detector = new LanguageDetector();

    @Test
    void english() {
        assertThat(detector.detect("Who is eligible for PM-KISAN?")).isEqualTo(Language.EN);
    }

    @Test
    void hindi() {
        assertThat(detector.detect("क्या मुझे पीएम किसान योजना का पैसा मिलेगा?")).isEqualTo(Language.HI);
    }

    @Test
    void marathi() {
        assertThat(detector.detect("लाडकी बहीण योजनेसाठी कोणती कागदपत्रे लागतात?")).isEqualTo(Language.MR);
        assertThat(detector.detect("मला या योजनेचा लाभ मिळेल का?")).isEqualTo(Language.MR);
    }

    @Test
    void mostlyEnglishWithOneHindiWordIsEnglish() {
        assertThat(detector.detect("What is the income limit for योजना?")).isEqualTo(Language.EN);
    }

    @Test
    void blankDefaultsToEnglish() {
        assertThat(detector.detect("  ")).isEqualTo(Language.EN);
    }
}
