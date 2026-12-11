package tn.esprit.exchangeservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.exchangeservice.dto.AvailabilityRequest;
import tn.esprit.exchangeservice.dto.AvailabilityResponse;
import tn.esprit.exchangeservice.entity.Availability;

@Component
public class AvailabilityMapper {

    public Availability toEntity(AvailabilityRequest dto) {
        return Availability.builder()
                .userId(dto.userId())
                .start(dto.start())
                .end(dto.end())
                .build();
    }

    public AvailabilityResponse toResponse(Availability a) {
        return new AvailabilityResponse(a.getId(), a.getUserId(), a.getStart(), a.getEnd());
    }
}
