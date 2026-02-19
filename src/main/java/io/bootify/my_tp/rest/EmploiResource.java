package io.bootify.my_tp.rest;

import io.bootify.my_tp.model.EmploiDTO;
import io.bootify.my_tp.service.EmploiService;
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
@RequestMapping(value = "/api/emplois", produces = MediaType.APPLICATION_JSON_VALUE)
public class EmploiResource {

    private final EmploiService emploiService;

    public EmploiResource(final EmploiService emploiService) {
        this.emploiService = emploiService;
    }

    @GetMapping
    public ResponseEntity<List<EmploiDTO>> getAllEmplois() {
        return ResponseEntity.ok(emploiService.findAll());
    }

    @GetMapping("/{idJob}")
    public ResponseEntity<EmploiDTO> getEmploi(@PathVariable(name = "idJob") final Long idJob) {
        return ResponseEntity.ok(emploiService.get(idJob));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createEmploi(@RequestBody @Valid final EmploiDTO emploiDTO) {
        final Long createdIdJob = emploiService.create(emploiDTO);
        return new ResponseEntity<>(createdIdJob, HttpStatus.CREATED);
    }

    @PutMapping("/{idJob}")
    public ResponseEntity<Long> updateEmploi(@PathVariable(name = "idJob") final Long idJob,
            @RequestBody @Valid final EmploiDTO emploiDTO) {
        emploiService.update(idJob, emploiDTO);
        return ResponseEntity.ok(idJob);
    }

    @DeleteMapping("/{idJob}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteEmploi(@PathVariable(name = "idJob") final Long idJob) {
        emploiService.delete(idJob);
        return ResponseEntity.noContent().build();
    }

}
