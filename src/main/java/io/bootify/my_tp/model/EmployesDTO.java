package io.bootify.my_tp.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class EmployesDTO {

    private Long id;

    @Size(max = 255)
    private String nom;

    @Size(max = 255)
    private String prenom;

    @Size(max = 255)
    @EmployesEmailUnique
    private String email;

    @Size(max = 255)
    @EmployesTelUnique
    private String tel;

    @Digits(integer = 10, fraction = 2)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(type = "string", example = "97.08")
    private BigDecimal salaire;

    @Digits(integer = 10, fraction = 2)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(type = "string", example = "15.08")
    private BigDecimal commission;

    private LocalDate dateEngagement;

    private LocalDate dateNaissance;

    private Long departementId;

    private Long emploiId;

    private Long managerId;

}
