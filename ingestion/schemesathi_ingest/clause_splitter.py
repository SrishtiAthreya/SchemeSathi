"""Step 2 of ingestion: cut page text into numbered clauses.

Scheme guidelines are written as numbered clauses ("3. Eligibility", "3.1 ...", "4.2 ...").
Keeping that numbering is what lets the assistant say "see clause 4.2 on page 5" instead of
"somewhere in the PDF". Sub-points like "(a)", "(i)" stay inside their parent clause because
they rarely make sense alone ("(ii) income tax payers" means nothing without "Exclusions:").

If a document has no numbering at all, we fall back to paragraph clauses "P<page>.<n>".
"""
from __future__ import annotations

import re
from dataclasses import asdict, dataclass

from .pdf_extract import Page

# Devanagari digits -> ASCII so "३.२" is treated like "3.2".
_DEVANAGARI_DIGITS = str.maketrans("०१२३४५६७८९", "0123456789")

# "3", "3.2", "3.2.1" optionally followed by "." or ")" then a title/text.
# Max 3 levels and the number must be short, to avoid matching amounts like "6000 per year".
_NUMBERED = re.compile(r"^(?P<id>\d{1,2}(?:\.\d{1,2}){0,2})[.)]?\s+(?P<rest>\S.*)$")
# "Clause 5", "Section 4", "Annexure-I", "Annexure II"
_NAMED = re.compile(r"^(?P<id>(?:clause|section|para|paragraph)\s+\d+(?:\.\d+)*|annexure[\s-]*[ivx\d]+)\b[.:)\-–]?\s*(?P<rest>.*)$",
                    re.IGNORECASE)

MAX_HEADING_LEN = 90
MAX_HEADING_WORDS = 10


@dataclass
class Clause:
    clauseId: str
    heading: str | None
    page: int
    text: str

    def to_dict(self) -> dict:
        return asdict(self)


def split_into_clauses(pages: list[Page]) -> list[Clause]:
    clauses: list[Clause] = []
    current: Clause | None = None
    preamble: list[str] = []
    preamble_page = pages[0].number if pages else 1
    last_top: int | None = None  # last top-level clause number seen ("5" for 5, 5.1, 5.3.2 ...)

    for page in pages:
        for line in page.text.split("\n"):
            line = line.strip()
            if not line:
                continue
            match = _match_heading(line)
            if match and current and _is_inner_list_item(match[0], last_top):
                # "1.", "2." steps inside clause 9.6 are part of 9.6, not new clauses 1 and 2.
                match = None
            if match:
                last_top = _update_top(match[0], last_top)
                if current:
                    clauses.append(current)
                clause_id, rest = match
                heading, body = _split_heading(rest)
                current = Clause(clauseId=clause_id, heading=heading, page=page.number, text=body)
            elif current:
                if not current.text and current.heading and _continues_sentence(current.heading, line):
                    # The "heading" was really the first line of a sentence wrapped onto the next
                    # line ("4.1 The following ... shall not be" / "eligible for benefit ...").
                    current.text, current.heading = current.heading, None
                current.text = f"{current.text} {line}".strip()
            else:
                preamble.append(line)
    if current:
        clauses.append(current)

    if not clauses:
        return paragraph_clauses(pages)

    if preamble:
        clauses.insert(0, Clause("Preamble", None, preamble_page, " ".join(preamble)))

    # A heading-only clause ("3. Eligibility" followed directly by "3.1 ...") carries no text of
    # its own; give it its heading as text so it isn't empty, it'll still be useful for search.
    clauses = _fold_heading_only_clauses(clauses)
    for c in clauses:
        if not c.text:
            c.text = c.heading or c.clauseId
    return _dedupe_ids(clauses)


def _fold_heading_only_clauses(clauses: list[Clause]) -> list[Clause]:
    """'4. Exclusions' with no text of its own, followed by 4.1, 4.2 ...: drop clause 4 and give its
    title to the sub-clauses that have no heading. An empty clause would only waste a search slot,
    while 'Clause 4.1 (Exclusions)' is easier to find and to read in a citation."""
    out: list[Clause] = []
    for i, c in enumerate(clauses):
        children = [d for d in clauses[i + 1:] if d.clauseId.startswith(c.clauseId + ".")]
        if not c.text and c.heading and children:
            for d in children:
                if not d.heading:
                    d.heading = c.heading
            continue
        out.append(c)
    return out


def paragraph_clauses(pages: list[Page]) -> list[Clause]:
    out: list[Clause] = []
    for page in pages:
        for i, para in enumerate(p for p in re.split(r"\n\s*\n", page.text) if p.strip()):
            out.append(Clause(f"P{page.number}.{i + 1}", None, page.number, " ".join(para.split())))
    return out


def _match_heading(line: str) -> tuple[str, str] | None:
    normalised = line.translate(_DEVANAGARI_DIGITS)
    m = _NUMBERED.match(normalised)
    if m:
        rest = m.group("rest")
        # "2024 onwards ..." / "15 days ..." -> a number at line start, not a clause number.
        if re.match(r"^(days?|months?|years?|lakh|crore|per|%|rs\.?|₹)", rest, re.IGNORECASE):
            return None
        return m.group("id"), rest
    m = _NAMED.match(normalised)
    if m:
        return re.sub(r"\s+", " ", m.group("id")).strip(), m.group("rest")
    return None


def _split_heading(rest: str) -> tuple[str | None, str]:
    """'Eligibility: All landholding farmers...' -> ('Eligibility', 'All landholding farmers...')."""
    rest = rest.strip()
    m = re.match(r"^([^:.।]{2,%d})[:–—-]\s+(.*)$" % MAX_HEADING_LEN, rest)
    if m:
        return m.group(1).strip(), m.group(2).strip()
    # Short line with no sentence punctuation = a pure heading ("Eligibility", "Exclusion criteria").
    # Real headings are a few words; a long line is a sentence that wrapped onto the next line.
    if (len(rest) <= MAX_HEADING_LEN and len(rest.split()) <= MAX_HEADING_WORDS
            and not re.search(r"[.।?,;]$", rest)):
        return rest, ""
    return None, rest


_SENTENCE_GLUE = {"the", "a", "an", "of", "to", "for", "and", "or", "in", "on", "be", "by", "with",
                  "shall", "will", "is", "are", "who", "which", "that", "under", "as", "from"}


def _is_inner_list_item(clause_id: str, last_top: int | None) -> bool:
    """A bare number that goes backwards (e.g. '1' after clause 9.x) is a sub-step, not a clause."""
    if last_top is None or not clause_id.isdigit():
        return False
    return int(clause_id) <= last_top


def _update_top(clause_id: str, last_top: int | None) -> int | None:
    head = clause_id.split(".", 1)[0]
    if head.isdigit():
        return int(head)
    return None  # Annexure / Section etc.: numbering may legitimately restart after it


def _continues_sentence(heading: str, next_line: str) -> bool:
    """True if `next_line` reads as the continuation of `heading` rather than its body."""
    first = next_line[:1]
    if first.isalpha() and first.islower():
        return True
    last_word = heading.rsplit(" ", 1)[-1].lower()
    return last_word in _SENTENCE_GLUE


def _dedupe_ids(clauses: list[Clause]) -> list[Clause]:
    """PDFs sometimes restart numbering (e.g. in an annexure). Make ids unique: 1, 1~2, 1~3."""
    seen: dict[str, int] = {}
    for c in clauses:
        n = seen.get(c.clauseId, 0) + 1
        seen[c.clauseId] = n
        if n > 1:
            c.clauseId = f"{c.clauseId}~{n}"
    return clauses
