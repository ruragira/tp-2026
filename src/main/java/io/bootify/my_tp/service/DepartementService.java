package io.bootify.my_tp.service;

import io.bootify.my_tp.domain.Departement;
import io.bootify.my_tp.domain.Employes;
import io.bootify.my_tp.domain.Localisation;
import io.bootify.my_tp.events.BeforeDeleteDepartement;
import io.bootify.my_tp.events.BeforeDeleteEmployes;
import io.bootify.my_tp.events.BeforeDeleteLocalisation;
import io.bootify.my_tp.model.DepartementDTO;
import io.bootify.my_tp.repos.DepartementRepository;
import io.bootify.my_tp.repos.EmployesRepository;
import io.bootify.my_tp.repos.LocalisationRepository;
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
public class DepartementService {

    private final DepartementRepository departementRepository;
    private final LocalisationRepository localisationRepository;
    private final EmployesRepository employesRepository;
    private final ApplicationEventPublisher publisher;

    public DepartementService(final DepartementRepository departementRepository,
            final LocalisationRepository localisationRepository,
            final EmployesRepository employesRepository,
            final ApplicationEventPublisher publisher) {
        this.departementRepository = departementRepository;
        this.localisationRepository = localisationRepository;
        this.employesRepository = employesRepository;
        this.publisher = publisher;
    }

    public List<DepartementDTO> findAll() {
        final List<Departement> departements = departementRepository.findAll(Sort.by("id"));
        return departements.stream()
                .map(departement -> mapToDTO(departement, new DepartementDTO()))
                .toList();
    }

    public DepartementDTO get(final Long id) {
        return departementRepository.findById(id)
                .map(departement -> mapToDTO(departement, new DepartementDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final DepartementDTO departementDTO) {
        final Departement departement = new Departement();
        mapToEntity(departementDTO, departement);
        return departementRepository.save(departement).getId();
    }

    public void update(final Long id, final DepartementDTO departementDTO) {
        final Departement departement = departementRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(departementDTO, departement);
        departementRepository.save(departement);
    }

    public void delete(final Long id) {
        final Departement departement = departementRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteDepartement(id));
        departementRepository.delete(departement);
    }

    private DepartementDTO mapToDTO(final Departement departement,
            final DepartementDTO departementDTO) {
        departementDTO.setId(departement.getId());
        departementDTO.setNomDep(departement.getNomDep());
        departementDTO.setLocalisationId(departement.getLocalisationId() == null ? null : departement.getLocalisationId().getId());
        departementDTO.setManagerId(departement.getManagerId() == null ? null : departement.getManagerId().getId());
        return departementDTO;
    }

    private Departement mapToEntity(final DepartementDTO departementDTO,
            final Departement departement) {
        departement.setNomDep(departementDTO.getNomDep());
        final Localisation localisationId = departementDTO.getLocalisationId() == null ? null : localisationRepository.findById(departementDTO.getLocalisationId())
                .orElseThrow(() -> new NotFoundException("localisationId not found"));
        departement.setLocalisationId(localisationId);
        final Employes managerId = departementDTO.getManagerId() == null ? null : employesRepository.findById(departementDTO.getManagerId())
                .orElseThrow(() -> new NotFoundException("managerId not found"));
        departement.setManagerId(managerId);
        return departement;
    }

    public Map<Long, Object> getDepartementValues() {
        return departementRepository.findAll(Sort.by("id"))
                .stream()
                .collect(CustomCollectors.toSortedMap(Departement::getId, Departement::getNomDep));
    }

    @EventListener(BeforeDeleteLocalisation.class)
    public void on(final BeforeDeleteLocalisation event) {
        final ReferencedException referencedException = new ReferencedException();
        final Departement localisationIdDepartement = departementRepository.findFirstByLocalisationIdId(event.getId());
        if (localisationIdDepartement != null) {
            referencedException.setKey("localisation.departement.localisationId.referenced");
            referencedException.addParam(localisationIdDepartement.getId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteEmployes.class)
    public void on(final BeforeDeleteEmployes event) {
        final ReferencedException referencedException = new ReferencedException();
        final Departement managerIdDepartement = departementRepository.findFirstByManagerIdId(event.getId());
        if (managerIdDepartement != null) {
            referencedException.setKey("employes.departement.managerId.referenced");
            referencedException.addParam(managerIdDepartement.getId());
            throw referencedException;
        }
    }

}
