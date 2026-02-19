package io.bootify.my_tp.rest;

import io.bootify.my_tp.model.DepartementDTO;
import io.bootify.my_tp.service.DepartementService;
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
@RequestMapping(value = "/api/departements", produces = MediaType.APPLICATION_JSON_VALUE)
public class DepartementResource {

    private final DepartementService departementService;

    public DepartementResource(final DepartementService departementService) {
        this.departementService = departementService;
    }

    @GetMapping
    public ResponseEntity<List<DepartementDTO>> getAllDepartements() {
        return ResponseEntity.ok(departementService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartementDTO> getDepartement(@PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(departementService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createDepartement(
            @RequestBody @Valid final DepartementDTO departementDTO) {
        final Long createdId = departementService.create(departementDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateDepartement(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final DepartementDTO departementDTO) {
        departementService.update(id, departementDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteDepartement(@PathVariable(name = "id") final Long id) {
        departementService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
