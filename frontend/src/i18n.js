// UI strings in the three supported languages. Keys missing in hi/mr fall back to en.
export const LANGUAGES = [
  { code: 'en', label: 'English' },
  { code: 'hi', label: 'हिन्दी' },
  { code: 'mr', label: 'मराठी' },
]

const STRINGS = {
  en: {
    tagline: 'Ask about government schemes in your language',
    tabAsk: 'Ask a question',
    tabFind: 'Find schemes for me',
    placeholder: 'e.g. Who can get PM-KISAN money?',
    send: 'Ask',
    thinking: 'Reading the scheme documents…',
    allSchemes: 'All schemes',
    sources: 'Sources',
    clause: 'Clause',
    page: 'page',
    part: 'part',
    of: 'of',
    notGrounded: 'No matching clause found in the documents.',
    examples: 'Try asking',
    ex1: 'How much money does a farmer get under PM-KISAN?',
    ex2: 'Is a pre-existing disease covered in Ayushman Bharat?',
    ex3: 'What documents are needed for Majhi Ladki Bahin?',
    age: 'Age',
    gender: 'Gender',
    occupation: 'Occupation',
    state: 'State',
    income: 'Family income per year (₹)',
    any: 'Prefer not to say',
    female: 'Female', male: 'Male', other: 'Other',
    farmer: 'Farmer', student: 'Student', salaried: 'Salaried', selfEmployed: 'Self-employed',
    unemployed: 'Unemployed', occOther: 'Other',
    check: 'Check schemes',
    LIKELY_ELIGIBLE: 'Likely eligible',
    NEED_MORE_INFO: 'Possibly eligible – needs more info',
    NOT_ELIGIBLE: 'Not eligible',
    noMatches: 'No schemes matched. Try filling in more details.',
    askAbout: 'Ask about this scheme',
    official: 'Official site',
    error: 'Something went wrong',
    disclaimerFind: 'This is an automatic check of the main rules. Final eligibility is decided by the department.',
  },
  hi: {
    tagline: 'सरकारी योजनाओं के बारे में अपनी भाषा में पूछें',
    tabAsk: 'सवाल पूछें',
    tabFind: 'मेरे लिए योजनाएँ खोजें',
    placeholder: 'जैसे: पीएम किसान का पैसा किसे मिलता है?',
    send: 'पूछें',
    thinking: 'योजना के दस्तावेज़ पढ़ रहे हैं…',
    allSchemes: 'सभी योजनाएँ',
    sources: 'स्रोत',
    clause: 'खंड',
    page: 'पृष्ठ',
    part: 'भाग',
    of: '/',
    notGrounded: 'दस्तावेज़ों में मेल खाता खंड नहीं मिला।',
    examples: 'ऐसे पूछकर देखें',
    ex1: 'पीएम किसान में किसान को कितना पैसा मिलता है?',
    ex2: 'क्या आयुष्मान भारत में पुरानी बीमारी कवर होती है?',
    ex3: 'लाडकी बहिन योजना के लिए कौन से कागज़ चाहिए?',
    age: 'उम्र',
    gender: 'लिंग',
    occupation: 'काम / पेशा',
    state: 'राज्य',
    income: 'परिवार की सालाना आय (₹)',
    any: 'नहीं बताना चाहते',
    female: 'महिला', male: 'पुरुष', other: 'अन्य',
    farmer: 'किसान', student: 'विद्यार्थी', salaried: 'नौकरीपेशा', selfEmployed: 'स्वरोज़गार',
    unemployed: 'बेरोज़गार', occOther: 'अन्य',
    check: 'योजनाएँ देखें',
    LIKELY_ELIGIBLE: 'संभवतः पात्र',
    NEED_MORE_INFO: 'शायद पात्र – और जानकारी चाहिए',
    NOT_ELIGIBLE: 'पात्र नहीं',
    noMatches: 'कोई योजना नहीं मिली। और जानकारी भरकर देखें।',
    askAbout: 'इस योजना के बारे में पूछें',
    official: 'आधिकारिक साइट',
    error: 'कुछ गड़बड़ हो गई',
    disclaimerFind: 'यह मुख्य नियमों की स्वचालित जाँच है। अंतिम पात्रता विभाग तय करता है।',
  },
  mr: {
    tagline: 'सरकारी योजनांबद्दल आपल्या भाषेत विचारा',
    tabAsk: 'प्रश्न विचारा',
    tabFind: 'माझ्यासाठी योजना शोधा',
    placeholder: 'उदा. पीएम किसानचे पैसे कोणाला मिळतात?',
    send: 'विचारा',
    thinking: 'योजनेची कागदपत्रे वाचत आहोत…',
    allSchemes: 'सर्व योजना',
    sources: 'स्रोत',
    clause: 'कलम',
    page: 'पान',
    part: 'भाग',
    of: '/',
    notGrounded: 'कागदपत्रांमध्ये जुळणारे कलम सापडले नाही.',
    examples: 'असे विचारून पहा',
    ex1: 'पीएम किसान योजनेत शेतकऱ्याला किती पैसे मिळतात?',
    ex2: 'आयुष्मान भारतमध्ये आधीचा आजार कव्हर होतो का?',
    ex3: 'लाडकी बहीण योजनेसाठी कोणती कागदपत्रे लागतात?',
    age: 'वय',
    gender: 'लिंग',
    occupation: 'व्यवसाय',
    state: 'राज्य',
    income: 'कुटुंबाचे वार्षिक उत्पन्न (₹)',
    any: 'सांगायचे नाही',
    female: 'स्त्री', male: 'पुरुष', other: 'इतर',
    farmer: 'शेतकरी', student: 'विद्यार्थी', salaried: 'नोकरदार', selfEmployed: 'स्वयंरोजगार',
    unemployed: 'बेरोजगार', occOther: 'इतर',
    check: 'योजना तपासा',
    LIKELY_ELIGIBLE: 'बहुधा पात्र',
    NEED_MORE_INFO: 'कदाचित पात्र – अधिक माहिती हवी',
    NOT_ELIGIBLE: 'पात्र नाही',
    noMatches: 'कोणतीही योजना जुळली नाही. अधिक माहिती भरून पहा.',
    askAbout: 'या योजनेबद्दल विचारा',
    official: 'अधिकृत संकेतस्थळ',
    error: 'काहीतरी चुकले',
    disclaimerFind: 'ही मुख्य नियमांची स्वयंचलित तपासणी आहे. अंतिम पात्रता विभाग ठरवतो.',
  },
}

// Eligibility reason codes from the backend -> short localized text.
const REASONS = {
  en: {
    AGE_OK: 'Age is within the limit', AGE_TOO_LOW: 'Below the minimum age', AGE_TOO_HIGH: 'Above the maximum age',
    AGE_MISSING: 'Age needed', INCOME_OK: 'Income is within the limit', INCOME_TOO_HIGH: 'Income is above the limit',
    INCOME_MISSING: 'Family income needed', GENDER_OK: 'Gender matches', GENDER_MISMATCH: 'Scheme is for a different gender',
    GENDER_MISSING: 'Gender needed', OCCUPATION_OK: 'Occupation matches', OCCUPATION_MISMATCH: 'Scheme is for a different occupation',
    OCCUPATION_MISSING: 'Occupation needed', STATE_OK: 'State matches', STATE_MISMATCH: 'Scheme is for another state',
    STATE_MISSING: 'State needed', NEEDS_VERIFICATION: 'Needs document verification',
  },
  hi: {
    AGE_OK: 'उम्र सीमा के अंदर है', AGE_TOO_LOW: 'न्यूनतम उम्र से कम', AGE_TOO_HIGH: 'अधिकतम उम्र से ज़्यादा',
    AGE_MISSING: 'उम्र बताएँ', INCOME_OK: 'आय सीमा के अंदर है', INCOME_TOO_HIGH: 'आय सीमा से ज़्यादा है',
    INCOME_MISSING: 'परिवार की आय बताएँ', GENDER_OK: 'लिंग मेल खाता है', GENDER_MISMATCH: 'योजना दूसरे लिंग के लिए है',
    GENDER_MISSING: 'लिंग बताएँ', OCCUPATION_OK: 'पेशा मेल खाता है', OCCUPATION_MISMATCH: 'योजना दूसरे पेशे के लिए है',
    OCCUPATION_MISSING: 'पेशा बताएँ', STATE_OK: 'राज्य मेल खाता है', STATE_MISMATCH: 'योजना दूसरे राज्य के लिए है',
    STATE_MISSING: 'राज्य बताएँ', NEEDS_VERIFICATION: 'दस्तावेज़ जाँच ज़रूरी',
  },
  mr: {
    AGE_OK: 'वय मर्यादेत आहे', AGE_TOO_LOW: 'किमान वयापेक्षा कमी', AGE_TOO_HIGH: 'कमाल वयापेक्षा जास्त',
    AGE_MISSING: 'वय सांगा', INCOME_OK: 'उत्पन्न मर्यादेत आहे', INCOME_TOO_HIGH: 'उत्पन्न मर्यादेपेक्षा जास्त',
    INCOME_MISSING: 'कुटुंबाचे उत्पन्न सांगा', GENDER_OK: 'लिंग जुळते', GENDER_MISMATCH: 'योजना वेगळ्या लिंगासाठी आहे',
    GENDER_MISSING: 'लिंग सांगा', OCCUPATION_OK: 'व्यवसाय जुळतो', OCCUPATION_MISMATCH: 'योजना वेगळ्या व्यवसायासाठी आहे',
    OCCUPATION_MISSING: 'व्यवसाय सांगा', STATE_OK: 'राज्य जुळते', STATE_MISMATCH: 'योजना दुसऱ्या राज्यासाठी आहे',
    STATE_MISSING: 'राज्य सांगा', NEEDS_VERIFICATION: 'कागदपत्र पडताळणी आवश्यक',
  },
}

export function t(lang, key) {
  return STRINGS[lang]?.[key] ?? STRINGS.en[key] ?? key
}

export function reasonText(lang, code) {
  return REASONS[lang]?.[code] ?? REASONS.en[code] ?? code
}

export function schemeName(lang, s) {
  if (lang === 'hi' && s.nameHi) return s.nameHi
  if (lang === 'mr' && s.nameMr) return s.nameMr
  return s.nameEn ?? s.schemeName
}

export const STATES = [
  'ANDHRA_PRADESH', 'ASSAM', 'BIHAR', 'CHHATTISGARH', 'DELHI', 'GOA', 'GUJARAT', 'HARYANA',
  'HIMACHAL_PRADESH', 'JHARKHAND', 'KARNATAKA', 'KERALA', 'MADHYA_PRADESH', 'MAHARASHTRA',
  'ODISHA', 'PUNJAB', 'RAJASTHAN', 'TAMIL_NADU', 'TELANGANA', 'UTTAR_PRADESH', 'UTTARAKHAND',
  'WEST_BENGAL',
]
