package io.bootify.my_tp.rest;

import io.bootify.my_tp.model.EmployesDTO;
import io.bootify.my_tp.service.EmployesService;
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
@RequestMapping(value = "/api/employess", produces = MediaType.APPLICATION_JSON_VALUE)
public class EmployesResource {

    private final EmployesService employesService;

    public EmployesResource(final EmployesService employesService) {
        this.employesService = employesService;
    }

    @GetMapping
    public ResponseEntity<List<EmployesDTO>> getAllEmployess() {
        return ResponseEntity.ok(employesService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployesDTO> getEmployes(@PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(employesService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createEmployes(@RequestBody @Valid final EmployesDTO employesDTO) {
        final Long createdId = employesService.create(employesDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateEmployes(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final EmployesDTO employesDTO) {
        employesService.update(id, employesDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteEmployes(@PathVariable(name = "id") final Long id) {
        employesService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
