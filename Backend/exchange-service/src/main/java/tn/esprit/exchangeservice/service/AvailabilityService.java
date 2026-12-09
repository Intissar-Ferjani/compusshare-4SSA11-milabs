package tn.esprit.exchangeservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.exchangeservice.dto.AvailabilityRequest;
import tn.esprit.exchangeservice.dto.AvailabilityResponse;
import tn.esprit.exchangeservice.entity.Availability;
import tn.esprit.exchangeservice.exception.BadRequestException;
import tn.esprit.exchangeservice.exception.ResourceNotFoundException;
import tn.esprit.exchangeservice.mapper.AvailabilityMapper;
import tn.esprit.exchangeservice.repository.AvailabilityRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AvailabilityService {

    private final AvailabilityRepository repository;
    private final AvailabilityMapper mapper;

    public AvailabilityResponse create(AvailabilityRequest dto) {
        validate(dto);
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse getById(UUID id) {
        return mapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> findByUser(UUID userId) {
        return repository.findByUserId(userId).stream()
                .sorted(Comparator.comparing(Availability::getStart))
                .map(mapper::toResponse)
                .toList();
    }

    public AvailabilityResponse update(UUID id, AvailabilityRequest dto) {
        validate(dto);
        Availability availability = find(id);
        availability.setUserId(dto.userId());
        availability.setStart(dto.start());
        availability.setEnd(dto.end());
        return mapper.toResponse(availability);
    }

    public void delete(UUID id) {
        repository.delete(find(id));
    }

    /** True if one of the user's availabilities covers the given slot. */
    @Transactional(readOnly = true)
    public boolean isAvailable(UUID userId, LocalDateTime slot) {
        return repository.findByUserId(userId).stream().anyMatch(a -> a.overlaps(slot));
    }

    private Availability find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Availability not found: " + id));
    }

    private void validate(AvailabilityRequest dto) {
        if (!dto.end().isAfter(dto.start())) {
            throw new BadRequestException("end must be after start");
        }
    }
}
