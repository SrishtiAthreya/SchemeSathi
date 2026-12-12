"""Small RAG evaluation: does the assistant cite the right scheme, in the right language?

    python evaluate.py                 # uses eval/questions.yaml
    python evaluate.py --verbose       # also prints answers

Metrics
  retrieval hit  : at least one citation comes from the expected scheme
  grounded       : the answer has citations at all (for answerable questions)
  language match : the backend answered in the expected language
  refusal ok     : for unanswerable questions, the assistant said "not found" (grounded == false)

Run this after every change to chunking, prompts, top-k or the embedding model, and compare.
"""
from __future__ import annotations

import argparse
from pathlib import Path

import yaml

from schemesathi_ingest.client import BackendClient
from schemesathi_ingest.env import load_dotenv

DEFAULT = Path(__file__).resolve().parent / "eval" / "questions.yaml"


def main() -> None:
    load_dotenv()
    ap = argparse.ArgumentParser()
    ap.add_argument("--file", type=Path, default=DEFAULT)
    ap.add_argument("--verbose", action="store_true")
    args = ap.parse_args()

    cases = yaml.safe_load(args.file.read_text(encoding="utf-8"))
    client = BackendClient()
    answerable = hits = grounded = lang_ok = 0
    unanswerable = refusals = 0

    for case in cases:
        res = client.chat(case["question"])
        cited = {c["schemeCode"] for c in res.get("citations", [])}
        lang = (res.get("language") or "").lower()
        expected_lang = case["language"].lower()
        lang_ok += lang == expected_lang

        if case.get("expect_scheme"):
            answerable += 1
            hit = case["expect_scheme"] in cited
            hits += hit
            grounded += bool(res.get("grounded"))
            mark = "OK " if hit else "MISS"
        else:
            unanswerable += 1
            refused = not res.get("grounded")
            refusals += refused
            mark = "OK " if refused else "HALLUCINATION?"

        print(f"[{mark}] ({expected_lang}->{lang}) {case['question']}")
        if args.verbose:
            print("      search:", res.get("searchQuery"))
            print("      cited :", ", ".join(f"{c['schemeCode']} §{c['clauseId']}" for c in res.get("citations", [])))
            print("      answer:", res.get("answer", "").replace("\n", " ")[:300])

    total = len(cases)
    print("\n--- summary ---")
    if answerable:
        print(f"retrieval hit   : {hits}/{answerable} = {hits / answerable:.0%}")
        print(f"grounded        : {grounded}/{answerable} = {grounded / answerable:.0%}")
    if unanswerable:
        print(f"refusal ok      : {refusals}/{unanswerable} = {refusals / unanswerable:.0%}")
    print(f"language match  : {lang_ok}/{total} = {lang_ok / total:.0%}")


if __name__ == "__main__":
    main()
