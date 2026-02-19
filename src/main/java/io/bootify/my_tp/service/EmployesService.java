package io.bootify.my_tp.service;

import io.bootify.my_tp.domain.Departement;
import io.bootify.my_tp.domain.Emploi;
import io.bootify.my_tp.domain.Employes;
import io.bootify.my_tp.events.BeforeDeleteDepartement;
import io.bootify.my_tp.events.BeforeDeleteEmploi;
import io.bootify.my_tp.events.BeforeDeleteEmployes;
import io.bootify.my_tp.model.EmployesDTO;
import io.bootify.my_tp.repos.DepartementRepository;
import io.bootify.my_tp.repos.EmploiRepository;
import io.bootify.my_tp.repos.EmployesRepository;
import io.bootify.my_tp.util.CustomCollectors;
import io.bootify.my_tp.util.NotFoundException;
import io.bootify.my_tp.util.ReferencedException;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class EmployesService {

    private final EmployesRepository employesRepository;
    private final DepartementRepository departementRepository;
    private final EmploiRepository emploiRepository;
    private final ApplicationEventPublisher publisher;

    public EmployesService(final EmployesRepository employesRepository,
            final DepartementRepository departementRepository,
            final EmploiRepository emploiRepository, final ApplicationEventPublisher publisher) {
        this.employesRepository = employesRepository;
        this.departementRepository = departementRepository;
        this.emploiRepository = emploiRepository;
        this.publisher = publisher;
    }

    public List<EmployesDTO> findAll() {
        final List<Employes> employeses = employesRepository.findAll(Sort.by("id"));
        return employeses.stream()
                .map(employes -> mapToDTO(employes, new EmployesDTO()))
                .toList();
    }

    public EmployesDTO get(final Long id) {
        return employesRepository.findById(id)
                .map(employes -> mapToDTO(employes, new EmployesDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final EmployesDTO employesDTO) {
        final Employes employes = new Employes();
        mapToEntity(employesDTO, employes);
        return employesRepository.save(employes).getId();
    }

    public void update(final Long id, final EmployesDTO employesDTO) {
        final Employes employes = employesRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(employesDTO, employes);
        employesRepository.save(employes);
    }

    public void delete(final Long id) {
        final Employes employes = employesRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteEmployes(id));
        employesRepository.delete(employes);
    }

    private EmployesDTO mapToDTO(final Employes employes, final EmployesDTO employesDTO) {
        employesDTO.setId(employes.getId());
        employesDTO.setNom(employes.getNom());
        employesDTO.setPrenom(employes.getPrenom());
        employesDTO.setEmail(employes.getEmail());
        employesDTO.setTel(employes.getTel());
        employesDTO.setSalaire(employes.getSalaire());
        employesDTO.setCommission(employes.getCommission());
        employesDTO.setDateEngagement(employes.getDateEngagement());
        employesDTO.setDateNaissance(employes.getDateNaissance());
        employesDTO.setDepartementId(employes.getDepartementId() == null ? null : employes.getDepartementId().getId());
        employesDTO.setEmploiId(employes.getEmploiId() == null ? null : employes.getEmploiId().getIdJob());
        employesDTO.setManagerId(employes.getManagerId() == null ? null : employes.getManagerId().getId());
        return employesDTO;
    }

    private Employes mapToEntity(final EmployesDTO employesDTO, final Employes employes) {
        employes.setNom(employesDTO.getNom());
        employes.setPrenom(employesDTO.getPrenom());
        employes.setEmail(employesDTO.getEmail());
        employes.setTel(employesDTO.getTel());
        employes.setSalaire(employesDTO.getSalaire());
        employes.setCommission(employesDTO.getCommission());
        employes.setDateEngagement(employesDTO.getDateEngagement());
        employes.setDateNaissance(employesDTO.getDateNaissance());
        final Departement departementId = employesDTO.getDepartementId() == null ? null : departementRepository.findById(employesDTO.getDepartementId())
                .orElseThrow(() -> new NotFoundException("departementId not found"));
        employes.setDepartementId(departementId);
        final Emploi emploiId = employesDTO.getEmploiId() == null ? null : emploiRepository.findById(employesDTO.getEmploiId())
                .orElseThrow(() -> new NotFoundException("emploiId not found"));
        employes.setEmploiId(emploiId);
        final Employes managerId = employesDTO.getManagerId() == null ? null : employesRepository.findById(employesDTO.getManagerId())
                .orElseThrow(() -> new NotFoundException("managerId not found"));
        employes.setManagerId(managerId);
        return employes;
    }

    public boolean emailExists(final String email) {
        return employesRepository.existsByEmailIgnoreCase(email);
    }

    public boolean telExists(final String tel) {
        return employesRepository.existsByTelIgnoreCase(tel);
    }

    public Map<Long, Object> getEmployesValues() {
        return employesRepository.findAll(Sort.by("id"))
                .stream()
                .collect(CustomCollectors.toSortedMap(Employes::getId, Employes::getNom));
    }

    @EventListener(BeforeDeleteDepartement.class)
    public void on(final BeforeDeleteDepartement event) {
        final ReferencedException referencedException = new ReferencedException();
        final Employes departementIdEmployes = employesRepository.findFirstByDepartementIdId(event.getId());
        if (departementIdEmployes != null) {
            referencedException.setKey("departement.employes.departementId.referenced");
            referencedException.addParam(departementIdEmployes.getId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteEmploi.class)
    public void on(final BeforeDeleteEmploi event) {
        final ReferencedException referencedException = new ReferencedException();
        final Employes emploiIdEmployes = employesRepository.findFirstByEmploiIdIdJob(event.getIdJob());
        if (emploiIdEmployes != null) {
            referencedException.setKey("emploi.employes.emploiId.referenced");
            referencedException.addParam(emploiIdEmployes.getId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteEmployes.class)
    public void on(final BeforeDeleteEmployes event) {
        final ReferencedException referencedException = new ReferencedException();
        final Employes managerIdEmployes = employesRepository.findFirstByManagerIdIdAndIdNot(event.getId(), event.getId());
        if (managerIdEmployes != null) {
            referencedException.setKey("employes.employes.managerId.referenced");
            referencedException.addParam(managerIdEmployes.getId());
            throw referencedException;
        }
    }

}
