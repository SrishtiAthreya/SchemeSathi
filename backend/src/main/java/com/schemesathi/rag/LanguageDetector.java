package com.schemesathi.rag;

import com.schemesathi.common.Language;

import java.util.Set;

/**
 * Cheap, offline guess of the question's language.
 *
 * <p>English vs Devanagari is easy (look at the script). Hindi vs Marathi is harder because
 * both use Devanagari, so we count common function words that are typical of each language.
 * The user can always override this by choosing a language in the UI.</p>
 */
public class LanguageDetector {

    private static final Set<String> MARATHI_MARKERS = Set.of(
            "आहे", "आहेत", "आहेका", "काय", "मला", "माझे", "माझी", "माझा", "आम्ही", "तुम्ही",
            "नाही", "कसे", "कसा", "कशी", "कोणत्या", "कोणती", "कोणते", "साठी", "करावा", "करावे",
            "मिळेल", "मिळते", "शकतो", "शकते", "होईल", "पाहिजे", "आणि", "किंवा", "योजनेसाठी", "योजनेचा");

    private static final Set<String> HINDI_MARKERS = Set.of(
            "है", "हैं", "क्या", "मुझे", "मेरा", "मेरी", "मेरे", "हम", "आप", "नहीं", "कैसे",
            "कौन", "कौनसी", "किस", "लिए", "करना", "करें", "मिलेगा", "मिलता", "सकता", "सकती",
            "होगा", "चाहिए", "और", "या", "का", "की", "के", "में", "योजना");

    public Language detect(String text) {
        if (text == null || text.isBlank()) {
            return Language.EN;
        }
        long devanagari = text.codePoints().filter(LanguageDetector::isDevanagari).count();
        long letters = text.codePoints().filter(Character::isLetter).count();
        if (letters == 0 || devanagari * 2 < letters) {
            return Language.EN;
        }

        int marathi = 0;
        int hindi = 0;
        for (String raw : text.split("[\\s,.?!।:;()\"'-]+")) {
            if (raw.isEmpty()) continue;
            if (MARATHI_MARKERS.contains(raw)) marathi++;
            if (HINDI_MARKERS.contains(raw)) hindi++;
            // Marathi often glues postpositions onto nouns: "योजनेसाठी", "शेतकऱ्यांना"
            if (raw.endsWith("साठी") || raw.endsWith("ांना") || raw.endsWith("ाचा") || raw.endsWith("ाची")) marathi++;
        }
        return marathi > hindi ? Language.MR : Language.HI;
    }

    private static boolean isDevanagari(int cp) {
        return cp >= 0x0900 && cp <= 0x097F;
    }
}
