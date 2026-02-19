package io.bootify.my_tp.service;

import io.bootify.my_tp.domain.Emploi;
import io.bootify.my_tp.events.BeforeDeleteEmploi;
import io.bootify.my_tp.model.EmploiDTO;
import io.bootify.my_tp.repos.EmploiRepository;
import io.bootify.my_tp.util.CustomCollectors;
import io.bootify.my_tp.util.NotFoundException;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class EmploiService {

    private final EmploiRepository emploiRepository;
    private final ApplicationEventPublisher publisher;

    public EmploiService(final EmploiRepository emploiRepository,
            final ApplicationEventPublisher publisher) {
        this.emploiRepository = emploiRepository;
        this.publisher = publisher;
    }

    public List<EmploiDTO> findAll() {
        final List<Emploi> emplois = emploiRepository.findAll(Sort.by("idJob"));
        return emplois.stream()
                .map(emploi -> mapToDTO(emploi, new EmploiDTO()))
                .toList();
    }

    public EmploiDTO get(final Long idJob) {
        return emploiRepository.findById(idJob)
                .map(emploi -> mapToDTO(emploi, new EmploiDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final EmploiDTO emploiDTO) {
        final Emploi emploi = new Emploi();
        mapToEntity(emploiDTO, emploi);
        return emploiRepository.save(emploi).getIdJob();
    }

    public void update(final Long idJob, final EmploiDTO emploiDTO) {
        final Emploi emploi = emploiRepository.findById(idJob)
                .orElseThrow(NotFoundException::new);
        mapToEntity(emploiDTO, emploi);
        emploiRepository.save(emploi);
    }

    public void delete(final Long idJob) {
        final Emploi emploi = emploiRepository.findById(idJob)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteEmploi(idJob));
        emploiRepository.delete(emploi);
    }

    private EmploiDTO mapToDTO(final Emploi emploi, final EmploiDTO emploiDTO) {
        emploiDTO.setIdJob(emploi.getIdJob());
        emploiDTO.setTitleJob(emploi.getTitleJob());
        emploiDTO.setSalaireMin(emploi.getSalaireMin());
        emploiDTO.setSalaireMax(emploi.getSalaireMax());
        return emploiDTO;
    }

    private Emploi mapToEntity(final EmploiDTO emploiDTO, final Emploi emploi) {
        emploi.setTitleJob(emploiDTO.getTitleJob());
        emploi.setSalaireMin(emploiDTO.getSalaireMin());
        emploi.setSalaireMax(emploiDTO.getSalaireMax());
        return emploi;
    }

    public Map<Long, Object> getEmploiValues() {
        return emploiRepository.findAll(Sort.by("idJob"))
                .stream()
                .collect(CustomCollectors.toSortedMap(Emploi::getIdJob, Emploi::getTitleJob));
    }

}
