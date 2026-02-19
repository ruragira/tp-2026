package io.bootify.my_tp.service;

import io.bootify.my_tp.domain.Localisation;
import io.bootify.my_tp.domain.Pays;
import io.bootify.my_tp.events.BeforeDeleteLocalisation;
import io.bootify.my_tp.events.BeforeDeletePays;
import io.bootify.my_tp.model.LocalisationDTO;
import io.bootify.my_tp.repos.LocalisationRepository;
import io.bootify.my_tp.repos.PaysRepository;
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
public class LocalisationService {

    private final LocalisationRepository localisationRepository;
    private final PaysRepository paysRepository;
    private final ApplicationEventPublisher publisher;

    public LocalisationService(final LocalisationRepository localisationRepository,
            final PaysRepository paysRepository, final ApplicationEventPublisher publisher) {
        this.localisationRepository = localisationRepository;
        this.paysRepository = paysRepository;
        this.publisher = publisher;
    }

    public List<LocalisationDTO> findAll() {
        final List<Localisation> localisations = localisationRepository.findAll(Sort.by("id"));
        return localisations.stream()
                .map(localisation -> mapToDTO(localisation, new LocalisationDTO()))
                .toList();
    }

    public LocalisationDTO get(final Long id) {
        return localisationRepository.findById(id)
                .map(localisation -> mapToDTO(localisation, new LocalisationDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final LocalisationDTO localisationDTO) {
        final Localisation localisation = new Localisation();
        mapToEntity(localisationDTO, localisation);
        return localisationRepository.save(localisation).getId();
    }

    public void update(final Long id, final LocalisationDTO localisationDTO) {
        final Localisation localisation = localisationRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(localisationDTO, localisation);
        localisationRepository.save(localisation);
    }

    public void delete(final Long id) {
        final Localisation localisation = localisationRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteLocalisation(id));
        localisationRepository.delete(localisation);
    }

    private LocalisationDTO mapToDTO(final Localisation localisation,
            final LocalisationDTO localisationDTO) {
        localisationDTO.setId(localisation.getId());
        localisationDTO.setAdresse(localisation.getAdresse());
        localisationDTO.setCodePostal(localisation.getCodePostal());
        localisationDTO.setVille(localisation.getVille());
        localisationDTO.setPays(localisation.getPays());
        localisationDTO.setPaysId(localisation.getPaysId() == null ? null : localisation.getPaysId().getId());
        return localisationDTO;
    }

    private Localisation mapToEntity(final LocalisationDTO localisationDTO,
            final Localisation localisation) {
        localisation.setAdresse(localisationDTO.getAdresse());
        localisation.setCodePostal(localisationDTO.getCodePostal());
        localisation.setVille(localisationDTO.getVille());
        localisation.setPays(localisationDTO.getPays());
        final Pays paysId = localisationDTO.getPaysId() == null ? null : paysRepository.findById(localisationDTO.getPaysId())
                .orElseThrow(() -> new NotFoundException("paysId not found"));
        localisation.setPaysId(paysId);
        return localisation;
    }

    public Map<Long, Object> getLocalisationValues() {
        return localisationRepository.findAll(Sort.by("id"))
                .stream()
                .collect(CustomCollectors.toSortedMap(Localisation::getId, Localisation::getVille));
    }

    @EventListener(BeforeDeletePays.class)
    public void on(final BeforeDeletePays event) {
        final ReferencedException referencedException = new ReferencedException();
        final Localisation paysIdLocalisation = localisationRepository.findFirstByPaysIdId(event.getId());
        if (paysIdLocalisation != null) {
            referencedException.setKey("pays.localisation.paysId.referenced");
            referencedException.addParam(paysIdLocalisation.getId());
            throw referencedException;
        }
    }

}
