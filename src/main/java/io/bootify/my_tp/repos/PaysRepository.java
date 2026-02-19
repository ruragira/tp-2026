package io.bootify.my_tp.repos;

import io.bootify.my_tp.domain.Pays;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PaysRepository extends JpaRepository<Pays, Long> {

    Pays findFirstByRegionIdId(Long id);

    boolean existsByNomPaysIgnoreCase(String nomPays);

}
