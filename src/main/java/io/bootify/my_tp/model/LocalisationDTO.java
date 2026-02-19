package io.bootify.my_tp.model;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class LocalisationDTO {

    private Long id;

    @Size(max = 255)
    private String adresse;

    @Size(max = 255)
    private String codePostal;

    @Size(max = 255)
    private String ville;

    @Size(max = 255)
    private String pays;

    private Long paysId;

}
