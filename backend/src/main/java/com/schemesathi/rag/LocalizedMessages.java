package com.schemesathi.rag;

import com.schemesathi.common.Language;

/** Fixed replies that must not depend on the LLM. */
public final class LocalizedMessages {

    private LocalizedMessages() {
    }

    public static String notFound(Language language) {
        return switch (language) {
            case HI -> "मुझे यह जानकारी मेरे पास मौजूद योजना दस्तावेज़ों में नहीं मिली। कृपया योजना का आधिकारिक पोर्टल देखें "
                    + "या अपने नज़दीकी कॉमन सर्विस सेंटर (CSC) पर पूछें।";
            case MR -> "माझ्याकडे असलेल्या योजना दस्तऐवजांमध्ये ही माहिती मिळाली नाही. कृपया योजनेचे अधिकृत पोर्टल पहा "
                    + "किंवा जवळच्या आपले सरकार सेवा केंद्र / CSC मध्ये विचारा.";
            case EN -> "I couldn't find this in the scheme documents I have. Please check the scheme's official "
                    + "portal or ask at your nearest Common Service Centre (CSC).";
        };
    }

    public static String disclaimer(Language language) {
        return switch (language) {
            case HI -> "यह जानकारी केवल मार्गदर्शन के लिए है। अंतिम पात्रता संबंधित विभाग तय करता है।";
            case MR -> "ही माहिती फक्त मार्गदर्शनासाठी आहे. अंतिम पात्रता संबंधित विभाग ठरवतो.";
            case EN -> "This is guidance only. Final eligibility is decided by the department.";
        };
    }
}
