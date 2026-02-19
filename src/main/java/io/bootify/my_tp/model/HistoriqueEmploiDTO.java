package io.bootify.my_tp.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class HistoriqueEmploiDTO {

    private Long id;
    private LocalDate dateDeb;
    private LocalDate dateFin;
    private Long employesId;
    private Long dapartementId;
    private Long emploiId;

}
