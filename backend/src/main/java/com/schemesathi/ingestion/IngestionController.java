package com.schemesathi.ingestion;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Admin-only (X-Admin-Key header, see WebConfig). Called by the Python pipeline. */
@RestController
@RequestMapping("/api/admin")
public class IngestionController {

    private final IngestionService service;

    public IngestionController(IngestionService service) {
        this.service = service;
    }

    @PostMapping("/ingest")
    public IngestResponse ingest(@Valid @RequestBody IngestRequest request) {
        return service.ingest(request);
    }

    @DeleteMapping("/documents/{documentKey}")
    public Map<String, Object> delete(@PathVariable String documentKey) {
        return Map.of("documentKey", documentKey, "removedChunks", service.deleteDocument(documentKey));
    }
}
