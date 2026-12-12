"""Tiny HTTP client for the backend's admin ingestion API."""
from __future__ import annotations

import os

import requests


class BackendClient:
    def __init__(self, base_url: str | None = None, admin_key: str | None = None, timeout: int = 300):
        self.base_url = (base_url or os.getenv("BACKEND_URL", "http://localhost:8080")).rstrip("/")
        self.admin_key = admin_key or os.getenv("ADMIN_API_KEY", "change-me-locally")
        self.timeout = timeout

    def ingest(self, payload: dict) -> dict:
        r = requests.post(f"{self.base_url}/api/admin/ingest", json=payload,
                          headers={"X-Admin-Key": self.admin_key}, timeout=self.timeout)
        if r.status_code == 401:
            raise SystemExit("401 Unauthorized: ADMIN_API_KEY does not match the backend's schemesathi.admin-api-key")
        if r.status_code >= 500:
            raise SystemExit(f"{r.status_code} from backend: {r.text}\n"
                             "The full reason is in the backend console. Most common cause: "
                             "OPENAI_API_KEY in .env is missing, wrong, or has no credit.")
        r.raise_for_status()
        return r.json()

    def delete_document(self, document_key: str) -> dict:
        r = requests.delete(f"{self.base_url}/api/admin/documents/{document_key}",
                            headers={"X-Admin-Key": self.admin_key}, timeout=self.timeout)
        r.raise_for_status()
        return r.json()

    def chat(self, question: str, language: str | None = None, scheme_code: str | None = None) -> dict:
        body = {"question": question}
        if language:
            body["language"] = language
        if scheme_code:
            body["schemeCode"] = scheme_code
        r = requests.post(f"{self.base_url}/api/chat", json=body, timeout=self.timeout)
        r.raise_for_status()
        return r.json()
