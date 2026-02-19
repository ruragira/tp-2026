package io.bootify.my_tp.model;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class RegionsDTO {

    private Long id;

    @Size(max = 255)
    private String nomRegion;

}
