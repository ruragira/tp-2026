package io.bootify.my_tp.service;

import io.bootify.my_tp.domain.Pays;
import io.bootify.my_tp.domain.Regions;
import io.bootify.my_tp.events.BeforeDeletePays;
import io.bootify.my_tp.events.BeforeDeleteRegions;
import io.bootify.my_tp.model.PaysDTO;
import io.bootify.my_tp.repos.PaysRepository;
import io.bootify.my_tp.repos.RegionsRepository;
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
public class PaysService {

    private final PaysRepository paysRepository;
    private final RegionsRepository regionsRepository;
    private final ApplicationEventPublisher publisher;

    public PaysService(final PaysRepository paysRepository,
            final RegionsRepository regionsRepository, final ApplicationEventPublisher publisher) {
        this.paysRepository = paysRepository;
        this.regionsRepository = regionsRepository;
        this.publisher = publisher;
    }

    public List<PaysDTO> findAll() {
        final List<Pays> payses = paysRepository.findAll(Sort.by("id"));
        return payses.stream()
                .map(pays -> mapToDTO(pays, new PaysDTO()))
                .toList();
    }

    public PaysDTO get(final Long id) {
        return paysRepository.findById(id)
                .map(pays -> mapToDTO(pays, new PaysDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final PaysDTO paysDTO) {
        final Pays pays = new Pays();
        mapToEntity(paysDTO, pays);
        return paysRepository.save(pays).getId();
    }

    public void update(final Long id, final PaysDTO paysDTO) {
        final Pays pays = paysRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(paysDTO, pays);
        paysRepository.save(pays);
    }

    public void delete(final Long id) {
        final Pays pays = paysRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeletePays(id));
        paysRepository.delete(pays);
    }

    private PaysDTO mapToDTO(final Pays pays, final PaysDTO paysDTO) {
        paysDTO.setId(pays.getId());
        paysDTO.setNomPays(pays.getNomPays());
        paysDTO.setRegionId(pays.getRegionId() == null ? null : pays.getRegionId().getId());
        return paysDTO;
    }

    private Pays mapToEntity(final PaysDTO paysDTO, final Pays pays) {
        pays.setNomPays(paysDTO.getNomPays());
        final Regions regionId = paysDTO.getRegionId() == null ? null : regionsRepository.findById(paysDTO.getRegionId())
                .orElseThrow(() -> new NotFoundException("regionId not found"));
        pays.setRegionId(regionId);
        return pays;
    }

    public boolean nomPaysExists(final String nomPays) {
        return paysRepository.existsByNomPaysIgnoreCase(nomPays);
    }

    public Map<Long, Long> getPaysValues() {
        return paysRepository.findAll(Sort.by("id"))
                .stream()
                .collect(CustomCollectors.toSortedMap(Pays::getId, Pays::getId));
    }

    @EventListener(BeforeDeleteRegions.class)
    public void on(final BeforeDeleteRegions event) {
        final ReferencedException referencedException = new ReferencedException();
        final Pays regionIdPays = paysRepository.findFirstByRegionIdId(event.getId());
        if (regionIdPays != null) {
            referencedException.setKey("regions.pays.regionId.referenced");
            referencedException.addParam(regionIdPays.getId());
            throw referencedException;
        }
    }

}
