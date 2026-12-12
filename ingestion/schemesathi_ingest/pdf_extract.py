"""Step 1 of ingestion: get clean text out of a PDF, page by page.

Government PDFs are messy: running headers/footers on every page, words broken with a
hyphen at line ends, page numbers floating around. We clean the obvious noise here so
the clause splitter sees mostly real content.

Note: scanned PDFs (images of paper) contain no text layer. For those, run OCR first
(e.g. `ocrmypdf --language eng+hin+mar in.pdf out.pdf`) and ingest the OCR'd file.
"""
from __future__ import annotations

import re
from collections import Counter
from dataclasses import dataclass
from pathlib import Path

from pypdf import PdfReader


@dataclass
class Page:
    number: int  # 1-based
    text: str


_PAGE_NUMBER = re.compile(r"^\s*(page\s*)?\d+\s*(of\s*\d+)?\s*$", re.IGNORECASE)
_HYPHEN_BREAK = re.compile(r"(\w)-\n(\w)")


def extract_pages(pdf_path: str | Path) -> list[Page]:
    reader = PdfReader(str(pdf_path))
    raw = [(i + 1, page.extract_text() or "") for i, page in enumerate(reader.pages)]
    repeated = _repeated_lines([text for _, text in raw])
    return [Page(number=n, text=clean_page_text(text, repeated)) for n, text in raw]


def clean_page_text(text: str, drop_lines: set[str] | None = None) -> str:
    drop_lines = drop_lines or set()
    text = text.replace(" ", " ").replace("\r", "")
    text = _HYPHEN_BREAK.sub(r"\1\2", text)
    kept = []
    for line in text.split("\n"):
        stripped = line.strip()
        if not stripped:
            kept.append("")
            continue
        if _PAGE_NUMBER.match(stripped) or stripped in drop_lines:
            continue
        kept.append(re.sub(r"[ \t]+", " ", stripped))
    # Collapse 3+ blank lines into one paragraph break.
    return re.sub(r"\n{3,}", "\n\n", "\n".join(kept)).strip()


def _repeated_lines(pages: list[str], min_share: float = 0.6) -> set[str]:
    """Lines that appear on most pages are headers/footers (e.g. 'Ministry of Agriculture')."""
    if len(pages) < 3:
        return set()
    counts: Counter[str] = Counter()
    for text in pages:
        counts.update({line.strip() for line in text.split("\n") if 0 < len(line.strip()) < 120})
    return {line for line, c in counts.items() if c / len(pages) >= min_share}
