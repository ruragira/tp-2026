package io.bootify.my_tp.service;

import io.bootify.my_tp.domain.Departement;
import io.bootify.my_tp.domain.Emploi;
import io.bootify.my_tp.domain.Employes;
import io.bootify.my_tp.domain.HistoriqueEmploi;
import io.bootify.my_tp.events.BeforeDeleteDepartement;
import io.bootify.my_tp.events.BeforeDeleteEmploi;
import io.bootify.my_tp.events.BeforeDeleteEmployes;
import io.bootify.my_tp.model.HistoriqueEmploiDTO;
import io.bootify.my_tp.repos.DepartementRepository;
import io.bootify.my_tp.repos.EmploiRepository;
import io.bootify.my_tp.repos.EmployesRepository;
import io.bootify.my_tp.repos.HistoriqueEmploiRepository;
import io.bootify.my_tp.util.NotFoundException;
import io.bootify.my_tp.util.ReferencedException;
import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class HistoriqueEmploiService {

    private final HistoriqueEmploiRepository historiqueEmploiRepository;
    private final EmployesRepository employesRepository;
    private final DepartementRepository departementRepository;
    private final EmploiRepository emploiRepository;

    public HistoriqueEmploiService(final HistoriqueEmploiRepository historiqueEmploiRepository,
            final EmployesRepository employesRepository,
            final DepartementRepository departementRepository,
            final EmploiRepository emploiRepository) {
        this.historiqueEmploiRepository = historiqueEmploiRepository;
        this.employesRepository = employesRepository;
        this.departementRepository = departementRepository;
        this.emploiRepository = emploiRepository;
    }

    public List<HistoriqueEmploiDTO> findAll() {
        final List<HistoriqueEmploi> historiqueEmplois = historiqueEmploiRepository.findAll(Sort.by("id"));
        return historiqueEmplois.stream()
                .map(historiqueEmploi -> mapToDTO(historiqueEmploi, new HistoriqueEmploiDTO()))
                .toList();
    }

    public HistoriqueEmploiDTO get(final Long id) {
        return historiqueEmploiRepository.findById(id)
                .map(historiqueEmploi -> mapToDTO(historiqueEmploi, new HistoriqueEmploiDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final HistoriqueEmploiDTO historiqueEmploiDTO) {
        final HistoriqueEmploi historiqueEmploi = new HistoriqueEmploi();
        mapToEntity(historiqueEmploiDTO, historiqueEmploi);
        return historiqueEmploiRepository.save(historiqueEmploi).getId();
    }

    public void update(final Long id, final HistoriqueEmploiDTO historiqueEmploiDTO) {
        final HistoriqueEmploi historiqueEmploi = historiqueEmploiRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(historiqueEmploiDTO, historiqueEmploi);
        historiqueEmploiRepository.save(historiqueEmploi);
    }

    public void delete(final Long id) {
        final HistoriqueEmploi historiqueEmploi = historiqueEmploiRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        historiqueEmploiRepository.delete(historiqueEmploi);
    }

    private HistoriqueEmploiDTO mapToDTO(final HistoriqueEmploi historiqueEmploi,
            final HistoriqueEmploiDTO historiqueEmploiDTO) {
        historiqueEmploiDTO.setId(historiqueEmploi.getId());
        historiqueEmploiDTO.setDateDeb(historiqueEmploi.getDateDeb());
        historiqueEmploiDTO.setDateFin(historiqueEmploi.getDateFin());
        historiqueEmploiDTO.setEmployesId(historiqueEmploi.getEmployesId() == null ? null : historiqueEmploi.getEmployesId().getId());
        historiqueEmploiDTO.setDapartementId(historiqueEmploi.getDapartementId() == null ? null : historiqueEmploi.getDapartementId().getId());
        historiqueEmploiDTO.setEmploiId(historiqueEmploi.getEmploiId() == null ? null : historiqueEmploi.getEmploiId().getIdJob());
        return historiqueEmploiDTO;
    }

    private HistoriqueEmploi mapToEntity(final HistoriqueEmploiDTO historiqueEmploiDTO,
            final HistoriqueEmploi historiqueEmploi) {
        historiqueEmploi.setDateDeb(historiqueEmploiDTO.getDateDeb());
        historiqueEmploi.setDateFin(historiqueEmploiDTO.getDateFin());
        final Employes employesId = historiqueEmploiDTO.getEmployesId() == null ? null : employesRepository.findById(historiqueEmploiDTO.getEmployesId())
                .orElseThrow(() -> new NotFoundException("employesId not found"));
        historiqueEmploi.setEmployesId(employesId);
        final Departement dapartementId = historiqueEmploiDTO.getDapartementId() == null ? null : departementRepository.findById(historiqueEmploiDTO.getDapartementId())
                .orElseThrow(() -> new NotFoundException("dapartementId not found"));
        historiqueEmploi.setDapartementId(dapartementId);
        final Emploi emploiId = historiqueEmploiDTO.getEmploiId() == null ? null : emploiRepository.findById(historiqueEmploiDTO.getEmploiId())
                .orElseThrow(() -> new NotFoundException("emploiId not found"));
        historiqueEmploi.setEmploiId(emploiId);
        return historiqueEmploi;
    }

    @EventListener(BeforeDeleteEmployes.class)
    public void on(final BeforeDeleteEmployes event) {
        final ReferencedException referencedException = new ReferencedException();
        final HistoriqueEmploi employesIdHistoriqueEmploi = historiqueEmploiRepository.findFirstByEmployesIdId(event.getId());
        if (employesIdHistoriqueEmploi != null) {
            referencedException.setKey("employes.historiqueEmploi.employesId.referenced");
            referencedException.addParam(employesIdHistoriqueEmploi.getId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteDepartement.class)
    public void on(final BeforeDeleteDepartement event) {
        final ReferencedException referencedException = new ReferencedException();
        final HistoriqueEmploi dapartementIdHistoriqueEmploi = historiqueEmploiRepository.findFirstByDapartementIdId(event.getId());
        if (dapartementIdHistoriqueEmploi != null) {
            referencedException.setKey("departement.historiqueEmploi.dapartementId.referenced");
            referencedException.addParam(dapartementIdHistoriqueEmploi.getId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteEmploi.class)
    public void on(final BeforeDeleteEmploi event) {
        final ReferencedException referencedException = new ReferencedException();
        final HistoriqueEmploi emploiIdHistoriqueEmploi = historiqueEmploiRepository.findFirstByEmploiIdIdJob(event.getIdJob());
        if (emploiIdHistoriqueEmploi != null) {
            referencedException.setKey("emploi.historiqueEmploi.emploiId.referenced");
            referencedException.addParam(emploiIdHistoriqueEmploi.getId());
            throw referencedException;
        }
    }

}
