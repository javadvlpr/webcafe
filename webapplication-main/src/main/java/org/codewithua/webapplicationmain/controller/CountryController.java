package org.codewithua.webapplicationmain.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.payload.CountryDTO;
import org.codewithua.webapplicationmain.service.CountryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/countries")
@RequiredArgsConstructor
public class CountryController {
    private final CountryService service;

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(description = "Add new country")
    @PostMapping("/add")
    public ResponseEntity<CountryDTO> create(@Valid @RequestBody CountryDTO dto) {
        CountryDTO created = service.save(dto);
        return ResponseEntity.created(URI.create("/add" + created.getId()))
                .body(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(description = "Update country")
    @PutMapping("/{id}")
    public ResponseEntity<CountryDTO> update(@PathVariable Long id, @Valid @RequestBody CountryDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(description = "Delete country")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(description = "Get country by id")
    @GetMapping("/{id}")
    public ResponseEntity<CountryDTO> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(description = "Get all countries")
    @GetMapping
    public ResponseEntity<List<CountryDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
}
