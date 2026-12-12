package com.schemesathi.scheme;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/schemes")
public class SchemeController {

    private final SchemeService service;

    public SchemeController(SchemeService service) {
        this.service = service;
    }

    @GetMapping
    public List<SchemeDto> list() {
        return service.list();
    }

    @GetMapping("/{code}")
    public SchemeDto get(@PathVariable String code) {
        return service.get(code);
    }
}
