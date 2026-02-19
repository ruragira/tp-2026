package io.bootify.my_tp.repos;

import io.bootify.my_tp.domain.Emploi;
import org.springframework.data.jpa.repository.JpaRepository;


public interface EmploiRepository extends JpaRepository<Emploi, Long> {
}
