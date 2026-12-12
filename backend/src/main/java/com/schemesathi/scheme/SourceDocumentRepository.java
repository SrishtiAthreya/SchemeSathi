package com.schemesathi.scheme;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SourceDocumentRepository extends JpaRepository<SourceDocument, Long> {
    Optional<SourceDocument> findByDocumentKey(String documentKey);

    List<SourceDocument> findBySchemeId(Long schemeId);
}
