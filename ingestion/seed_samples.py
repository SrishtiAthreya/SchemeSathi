"""Load the sample scheme documents in ../sample_data into the backend.

    python seed_samples.py

Each JSON file already has the exact shape of the /api/admin/ingest payload, so this is the
quickest way to get a working knowledge base without downloading any PDFs.
"""
from __future__ import annotations

import json
from pathlib import Path

from schemesathi_ingest.client import BackendClient
from schemesathi_ingest.env import load_dotenv

SAMPLE_DIR = Path(__file__).resolve().parent.parent / "sample_data"


def main() -> None:
    load_dotenv()
    client = BackendClient()
    files = sorted(SAMPLE_DIR.glob("*.json"))
    if not files:
        raise SystemExit(f"No sample files in {SAMPLE_DIR}")
    for f in files:
        payload = json.loads(f.read_text(encoding="utf-8"))
        payload.pop("_note", None)
        result = client.ingest(payload)
        print(f"{f.name:40s} -> {result['clauses']} clauses, {result['chunks']} chunks "
              f"(replaced {result['replacedChunks']})")


if __name__ == "__main__":
    main()
