package io.bootify.my_tp.repos;

import io.bootify.my_tp.domain.HistoriqueEmploi;
import org.springframework.data.jpa.repository.JpaRepository;


public interface HistoriqueEmploiRepository extends JpaRepository<HistoriqueEmploi, Long> {

    HistoriqueEmploi findFirstByEmployesIdId(Long id);

    HistoriqueEmploi findFirstByDapartementIdId(Long id);

    HistoriqueEmploi findFirstByEmploiIdIdJob(Long idJob);

}
