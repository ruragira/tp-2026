package io.bootify.my_tp.model;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class PaysDTO {

    private Long id;

    @Size(max = 255)
    @PaysNomPaysUnique
    private String nomPays;

    private Long regionId;

}
