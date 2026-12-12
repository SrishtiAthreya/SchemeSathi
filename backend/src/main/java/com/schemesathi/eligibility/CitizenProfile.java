package com.schemesathi.eligibility;

/**
 * What the citizen tells us about themselves. Every field is optional:
 * missing answers produce NEED_MORE_INFO instead of a wrong "yes" or "no".
 *
 * @param gender       FEMALE / MALE / OTHER
 * @param occupation   FARMER / STUDENT / SALARIED / SELF_EMPLOYED / UNEMPLOYED / OTHER
 * @param state        upper-case state name with underscores, e.g. MAHARASHTRA, UTTAR_PRADESH
 * @param annualIncome family income per year in rupees
 */
public record CitizenProfile(
        Integer age,
        String gender,
        String occupation,
        String state,
        Long annualIncome
) {
}
