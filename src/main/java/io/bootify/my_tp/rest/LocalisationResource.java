package io.bootify.my_tp.rest;

import io.bootify.my_tp.model.LocalisationDTO;
import io.bootify.my_tp.service.LocalisationService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/api/localisations", produces = MediaType.APPLICATION_JSON_VALUE)
public class LocalisationResource {

    private final LocalisationService localisationService;

    public LocalisationResource(final LocalisationService localisationService) {
        this.localisationService = localisationService;
    }

    @GetMapping
    public ResponseEntity<List<LocalisationDTO>> getAllLocalisations() {
        return ResponseEntity.ok(localisationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocalisationDTO> getLocalisation(
            @PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(localisationService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createLocalisation(
            @RequestBody @Valid final LocalisationDTO localisationDTO) {
        final Long createdId = localisationService.create(localisationDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateLocalisation(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final LocalisationDTO localisationDTO) {
        localisationService.update(id, localisationDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteLocalisation(@PathVariable(name = "id") final Long id) {
        localisationService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
