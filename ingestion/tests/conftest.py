import sys
from pathlib import Path

# Make `schemesathi_ingest` importable when running `pytest` from the ingestion folder.
sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
