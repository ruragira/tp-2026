package io.bootify.my_tp.rest;

import io.bootify.my_tp.model.PaysDTO;
import io.bootify.my_tp.service.PaysService;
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
@RequestMapping(value = "/api/payss", produces = MediaType.APPLICATION_JSON_VALUE)
public class PaysResource {

    private final PaysService paysService;

    public PaysResource(final PaysService paysService) {
        this.paysService = paysService;
    }

    @GetMapping
    public ResponseEntity<List<PaysDTO>> getAllPayss() {
        return ResponseEntity.ok(paysService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaysDTO> getPays(@PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(paysService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createPays(@RequestBody @Valid final PaysDTO paysDTO) {
        final Long createdId = paysService.create(paysDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updatePays(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final PaysDTO paysDTO) {
        paysService.update(id, paysDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deletePays(@PathVariable(name = "id") final Long id) {
        paysService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
