package io.bootify.my_tp.repos;

import io.bootify.my_tp.domain.Employes;
import org.springframework.data.jpa.repository.JpaRepository;


public interface EmployesRepository extends JpaRepository<Employes, Long> {

    Employes findFirstByDepartementIdId(Long id);

    Employes findFirstByEmploiIdIdJob(Long idJob);

    Employes findFirstByManagerIdIdAndIdNot(Long id, Long currentId);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByTelIgnoreCase(String tel);

}
