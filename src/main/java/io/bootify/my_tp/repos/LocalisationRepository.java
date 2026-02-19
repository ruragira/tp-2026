package io.bootify.my_tp.repos;

import io.bootify.my_tp.domain.Localisation;
import org.springframework.data.jpa.repository.JpaRepository;


public interface LocalisationRepository extends JpaRepository<Localisation, Long> {

    Localisation findFirstByPaysIdId(Long id);

}
