package com.schemesathi.scheme;

import com.schemesathi.common.NotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SchemeService {

    private final SchemeRepository schemes;
    private final SourceDocumentRepository documents;

    public SchemeService(SchemeRepository schemes, SourceDocumentRepository documents) {
        this.schemes = schemes;
        this.documents = documents;
    }

    public List<SchemeDto> list() {
        return schemes.findAll(Sort.by("nameEn")).stream()
                .map(s -> SchemeDto.from(s, documents.findBySchemeId(s.getId())))
                .toList();
    }

    public SchemeDto get(String code) {
        Scheme s = schemes.findByCode(code)
                .orElseThrow(() -> new NotFoundException("No scheme with code " + code));
        return SchemeDto.from(s, documents.findBySchemeId(s.getId()));
    }

    public List<Scheme> findAllEntities() {
        return schemes.findAll(Sort.by("nameEn"));
    }
}
