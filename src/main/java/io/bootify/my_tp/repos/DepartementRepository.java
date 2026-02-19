package io.bootify.my_tp.repos;

import io.bootify.my_tp.domain.Departement;
import org.springframework.data.jpa.repository.JpaRepository;


public interface DepartementRepository extends JpaRepository<Departement, Long> {

    Departement findFirstByLocalisationIdId(Long id);

    Departement findFirstByManagerIdId(Long id);

}
