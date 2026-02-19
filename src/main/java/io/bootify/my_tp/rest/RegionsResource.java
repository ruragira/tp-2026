package io.bootify.my_tp.rest;

import io.bootify.my_tp.model.RegionsDTO;
import io.bootify.my_tp.service.RegionsService;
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
@RequestMapping(value = "/api/regionss", produces = MediaType.APPLICATION_JSON_VALUE)
public class RegionsResource {

    private final RegionsService regionsService;

    public RegionsResource(final RegionsService regionsService) {
        this.regionsService = regionsService;
    }

    @GetMapping
    public ResponseEntity<List<RegionsDTO>> getAllRegionss() {
        return ResponseEntity.ok(regionsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegionsDTO> getRegions(@PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(regionsService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createRegions(@RequestBody @Valid final RegionsDTO regionsDTO) {
        final Long createdId = regionsService.create(regionsDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateRegions(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final RegionsDTO regionsDTO) {
        regionsService.update(id, regionsDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteRegions(@PathVariable(name = "id") final Long id) {
        regionsService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
