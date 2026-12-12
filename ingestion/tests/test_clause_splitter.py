from schemesathi_ingest.clause_splitter import split_into_clauses
from schemesathi_ingest.pdf_extract import Page, clean_page_text


def test_numbered_clauses_keep_ids_headings_and_pages():
    pages = [
        Page(1, "PM-KISAN Guidelines\n1. Objective: Income support to farmers.\n2. Benefit\nRs 6000 per year in three\ninstalments."),
        Page(2, "3. Exclusions: The following are not eligible:\n(i) institutional landholders;\n(ii) income tax payers."),
    ]
    clauses = split_into_clauses(pages)
    ids = [c.clauseId for c in clauses]
    assert ids == ["Preamble", "1", "2", "3"]

    objective = clauses[1]
    assert objective.heading == "Objective"
    assert objective.text == "Income support to farmers."

    benefit = clauses[2]
    assert benefit.heading == "Benefit"
    assert benefit.text == "Rs 6000 per year in three instalments."

    exclusions = clauses[3]
    assert exclusions.page == 2
    assert "(ii) income tax payers." in exclusions.text  # sub-points stay with parent


def test_amount_at_line_start_is_not_a_clause_number():
    pages = [Page(1, "1. Benefit: The amount is\n15 days after admission the bill is settled.")]
    clauses = split_into_clauses(pages)
    assert [c.clauseId for c in clauses] == ["1"]


def test_devanagari_numbers_are_recognised():
    pages = [Page(1, "३. पात्रता: महिला महाराष्ट्राची रहिवासी असावी.")]
    clauses = split_into_clauses(pages)
    assert clauses[0].clauseId == "3"
    assert clauses[0].heading == "पात्रता"


def test_annexure_and_duplicate_ids():
    pages = [Page(1, "1. Scope\nText one.\nAnnexure-I\n1. Form fields\nName and address.")]
    ids = [c.clauseId for c in split_into_clauses(pages)]
    assert ids == ["1", "Annexure-I", "1~2"]


def test_unnumbered_document_falls_back_to_paragraphs():
    pages = [Page(4, "First paragraph text.\n\nSecond paragraph text.")]
    ids = [c.clauseId for c in split_into_clauses(pages)]
    assert ids == ["P4.1", "P4.2"]


def test_clean_page_text_removes_page_numbers_and_hyphen_breaks():
    raw = "Eligi-\nbility of farmers\nPage 3 of 10\n\n\n\nNext"
    assert clean_page_text(raw) == "Eligibility of farmers\n\nNext"


def test_wrapped_sentence_is_not_mistaken_for_a_heading():
    pages = [Page(2, "4.1 The following categories of beneficiaries of higher economic status shall not be\n"
                     "eligible for benefit under the scheme: (a) All Institutional Land holders.")]
    c = split_into_clauses(pages)[0]
    assert c.clauseId == "4.1"
    assert c.heading is None
    assert c.text.startswith("The following categories of beneficiaries")
    assert "shall not be eligible for benefit" in c.text


def test_short_wrapped_line_ending_in_glue_word_is_text():
    pages = [Page(1, "5. Benefits will be given to\nAll farmer families owning land.")]
    c = split_into_clauses(pages)[0]
    assert c.heading is None
    assert c.text == "Benefits will be given to All farmer families owning land."


def test_real_heading_followed_by_capitalised_body_stays_heading():
    pages = [Page(1, "3. Eligibility\nAll landholding farmer families are eligible.")]
    c = split_into_clauses(pages)[0]
    assert c.heading == "Eligibility"
    assert c.text == "All landholding farmer families are eligible."


def test_numbered_steps_inside_a_clause_stay_in_that_clause():
    pages = [Page(9, "9.6 Records preparation process:\n1. Admins are identified.\n2. Lists are verified.\n10. Modalities\n10.1 Money is sent.")]
    ids = [c.clauseId for c in split_into_clauses(pages)]
    assert ids == ["9.6", "10.1"]  # "10. Modalities" is heading-only, folded into 10.1
    first = split_into_clauses(pages)[0]
    assert "1. Admins are identified. 2. Lists are verified." in first.text


def test_heading_only_parent_is_folded_into_its_sub_clauses():
    pages = [Page(2, "4. Exclusions\n4.1 Income tax payers are excluded.\n4.2 Exclusion criteria: Self-declaration is taken.\n5. Benefit\nRs 6000 per year.")]
    clauses = split_into_clauses(pages)
    assert [c.clauseId for c in clauses] == ["4.1", "4.2", "5"]
    assert clauses[0].heading == "Exclusions"
    assert clauses[1].heading == "Exclusion criteria"   # own heading is kept
    assert clauses[2].heading == "Benefit"              # no sub-clauses: stays as it is
