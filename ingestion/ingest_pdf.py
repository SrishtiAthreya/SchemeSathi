"""Ingest one official scheme PDF.

    python ingest_pdf.py --manifest manifests/pm_kisan.yaml --pdf path/to/guidelines.pdf
    python ingest_pdf.py --manifest ... --pdf ... --dry-run   # just print the clauses

The manifest (YAML) holds what a PDF can't reliably tell us: the scheme code, names in three
languages, and the eligibility rules used by the "Find schemes for me" feature.
"""
from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

import yaml

from schemesathi_ingest.clause_splitter import split_into_clauses
from schemesathi_ingest.client import BackendClient
from schemesathi_ingest.env import load_dotenv
from schemesathi_ingest.pdf_extract import extract_pages


def main() -> int:
    load_dotenv()
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--manifest", required=True, type=Path)
    ap.add_argument("--pdf", required=True, type=Path)
    ap.add_argument("--dry-run", action="store_true", help="print clauses as JSON, do not call the backend")
    args = ap.parse_args()

    manifest = yaml.safe_load(args.manifest.read_text(encoding="utf-8"))
    pages = extract_pages(args.pdf)
    if not any(p.text for p in pages):
        print("No text found. Is this a scanned PDF? Run OCR first (see pdf_extract.py).", file=sys.stderr)
        return 1

    clauses = split_into_clauses(pages)
    payload = {
        "scheme": manifest["scheme"],
        "document": manifest["document"],
        "clauses": [c.to_dict() for c in clauses],
    }

    if args.dry_run:
        print(json.dumps(payload, ensure_ascii=False, indent=2))
        print(f"\n{len(clauses)} clauses from {len(pages)} pages", file=sys.stderr)
        return 0

    result = BackendClient().ingest(payload)
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
