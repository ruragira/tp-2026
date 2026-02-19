package io.bootify.my_tp.model;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class DepartementDTO {

    private Long id;

    @Size(max = 255)
    private String nomDep;

    private Long localisationId;

    private Long managerId;

}
