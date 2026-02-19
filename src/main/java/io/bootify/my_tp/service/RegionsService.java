package io.bootify.my_tp.service;

import io.bootify.my_tp.domain.Regions;
import io.bootify.my_tp.events.BeforeDeleteRegions;
import io.bootify.my_tp.model.RegionsDTO;
import io.bootify.my_tp.repos.RegionsRepository;
import io.bootify.my_tp.util.CustomCollectors;
import io.bootify.my_tp.util.NotFoundException;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class RegionsService {

    private final RegionsRepository regionsRepository;
    private final ApplicationEventPublisher publisher;

    public RegionsService(final RegionsRepository regionsRepository,
            final ApplicationEventPublisher publisher) {
        this.regionsRepository = regionsRepository;
        this.publisher = publisher;
    }

    public List<RegionsDTO> findAll() {
        final List<Regions> regionses = regionsRepository.findAll(Sort.by("id"));
        return regionses.stream()
                .map(regions -> mapToDTO(regions, new RegionsDTO()))
                .toList();
    }

    public RegionsDTO get(final Long id) {
        return regionsRepository.findById(id)
                .map(regions -> mapToDTO(regions, new RegionsDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final RegionsDTO regionsDTO) {
        final Regions regions = new Regions();
        mapToEntity(regionsDTO, regions);
        return regionsRepository.save(regions).getId();
    }

    public void update(final Long id, final RegionsDTO regionsDTO) {
        final Regions regions = regionsRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(regionsDTO, regions);
        regionsRepository.save(regions);
    }

    public void delete(final Long id) {
        final Regions regions = regionsRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteRegions(id));
        regionsRepository.delete(regions);
    }

    private RegionsDTO mapToDTO(final Regions regions, final RegionsDTO regionsDTO) {
        regionsDTO.setId(regions.getId());
        regionsDTO.setNomRegion(regions.getNomRegion());
        return regionsDTO;
    }

    private Regions mapToEntity(final RegionsDTO regionsDTO, final Regions regions) {
        regions.setNomRegion(regionsDTO.getNomRegion());
        return regions;
    }

    public Map<Long, Long> getRegionsValues() {
        return regionsRepository.findAll(Sort.by("id"))
                .stream()
                .collect(CustomCollectors.toSortedMap(Regions::getId, Regions::getId));
    }

}
