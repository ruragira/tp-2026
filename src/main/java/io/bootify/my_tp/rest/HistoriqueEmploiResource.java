package io.bootify.my_tp.rest;

import io.bootify.my_tp.model.HistoriqueEmploiDTO;
import io.bootify.my_tp.service.HistoriqueEmploiService;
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
@RequestMapping(value = "/api/historiqueEmplois", produces = MediaType.APPLICATION_JSON_VALUE)
public class HistoriqueEmploiResource {

    private final HistoriqueEmploiService historiqueEmploiService;

    public HistoriqueEmploiResource(final HistoriqueEmploiService historiqueEmploiService) {
        this.historiqueEmploiService = historiqueEmploiService;
    }

    @GetMapping
    public ResponseEntity<List<HistoriqueEmploiDTO>> getAllHistoriqueEmplois() {
        return ResponseEntity.ok(historiqueEmploiService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistoriqueEmploiDTO> getHistoriqueEmploi(
            @PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(historiqueEmploiService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createHistoriqueEmploi(
            @RequestBody @Valid final HistoriqueEmploiDTO historiqueEmploiDTO) {
        final Long createdId = historiqueEmploiService.create(historiqueEmploiDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateHistoriqueEmploi(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final HistoriqueEmploiDTO historiqueEmploiDTO) {
        historiqueEmploiService.update(id, historiqueEmploiDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteHistoriqueEmploi(@PathVariable(name = "id") final Long id) {
        historiqueEmploiService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
