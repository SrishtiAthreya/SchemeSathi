package com.schemesathi.scheme;

import com.schemesathi.common.Language;
import com.schemesathi.eligibility.EligibilityRules;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "scheme")
public class Scheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_hi")
    private String nameHi;

    @Column(name = "name_mr")
    private String nameMr;

    @Column(name = "summary_en", columnDefinition = "text")
    private String summaryEn;

    private String ministry;
    private String category;
    private String state;

    @Column(name = "official_url", length = 512)
    private String officialUrl;

    @Column(name = "min_age")
    private Integer minAge;

    @Column(name = "max_age")
    private Integer maxAge;

    @Column(name = "max_annual_income")
    private Long maxAnnualIncome;

    @Convert(converter = StringSetConverter.class)
    @Column(name = "allowed_genders")
    private Set<String> allowedGenders = new HashSet<>();

    @Convert(converter = StringSetConverter.class)
    @Column(name = "allowed_occupations", length = 512)
    private Set<String> allowedOccupations = new HashSet<>();

    @Convert(converter = StringSetConverter.class)
    @Column(name = "allowed_states", length = 512)
    private Set<String> allowedStates = new HashSet<>();

    @Column(name = "requires_verification", nullable = false)
    private boolean requiresVerification;

    @Column(name = "verification_note", columnDefinition = "text")
    private String verificationNote;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected Scheme() {
    }

    public Scheme(String code) {
        this.code = code;
    }

    @PrePersist
    void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    /** Pure-Java view of the eligibility columns, used by {@link com.schemesathi.eligibility.EligibilityEvaluator}. */
    public EligibilityRules eligibilityRules() {
        return new EligibilityRules(minAge, maxAge, maxAnnualIncome,
                Set.copyOf(allowedGenders), Set.copyOf(allowedOccupations), Set.copyOf(allowedStates),
                requiresVerification, verificationNote);
    }

    public String displayName(Language language) {
        if (language == Language.HI && nameHi != null) return nameHi;
        if (language == Language.MR && nameMr != null) return nameMr;
        return nameEn;
    }

    // --- getters / setters ---------------------------------------------------

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public String getNameHi() { return nameHi; }
    public void setNameHi(String nameHi) { this.nameHi = nameHi; }
    public String getNameMr() { return nameMr; }
    public void setNameMr(String nameMr) { this.nameMr = nameMr; }
    public String getSummaryEn() { return summaryEn; }
    public void setSummaryEn(String summaryEn) { this.summaryEn = summaryEn; }
    public String getMinistry() { return ministry; }
    public void setMinistry(String ministry) { this.ministry = ministry; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getOfficialUrl() { return officialUrl; }
    public void setOfficialUrl(String officialUrl) { this.officialUrl = officialUrl; }
    public Integer getMinAge() { return minAge; }
    public void setMinAge(Integer minAge) { this.minAge = minAge; }
    public Integer getMaxAge() { return maxAge; }
    public void setMaxAge(Integer maxAge) { this.maxAge = maxAge; }
    public Long getMaxAnnualIncome() { return maxAnnualIncome; }
    public void setMaxAnnualIncome(Long maxAnnualIncome) { this.maxAnnualIncome = maxAnnualIncome; }
    public Set<String> getAllowedGenders() { return allowedGenders; }
    public void setAllowedGenders(Set<String> v) { this.allowedGenders = v == null ? new HashSet<>() : new HashSet<>(v); }
    public Set<String> getAllowedOccupations() { return allowedOccupations; }
    public void setAllowedOccupations(Set<String> v) { this.allowedOccupations = v == null ? new HashSet<>() : new HashSet<>(v); }
    public Set<String> getAllowedStates() { return allowedStates; }
    public void setAllowedStates(Set<String> v) { this.allowedStates = v == null ? new HashSet<>() : new HashSet<>(v); }
    public boolean isRequiresVerification() { return requiresVerification; }
    public void setRequiresVerification(boolean requiresVerification) { this.requiresVerification = requiresVerification; }
    public String getVerificationNote() { return verificationNote; }
    public void setVerificationNote(String verificationNote) { this.verificationNote = verificationNote; }
}
