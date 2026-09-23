package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto.CourtDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto.CourtResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository.CourtRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor

public class CourtServiceImpl implements CourtService {

    @Value("${courts.url}")
    private String courtsUrl;

    private final CourtRepository courtRepository;
    private final RestTemplate restTemplate;

    @Transactional
    @Override
//    @CacheEvict(value = "courts", allEntries = true)
    public void addCourt() {
        ResponseEntity<CourtResponseDto> responseEntity = restTemplate.getForEntity(courtsUrl, CourtResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtDto> courts = responseEntity.getBody().getCourts();
            log.info("Court Data Fetched: {}", courts);

            LocalDateTime now = LocalDateTime.now();

            for (CourtDto dto : courts) {
                Court court; // Declare the court variable

                Optional<Court> existingCourt = courtRepository.findByCourtId(dto.getId());

                if (existingCourt.isPresent()) {
                    // Update the existing court if found
                    court = existingCourt.get(); // Get the existing court
                    court.setName(dto.getName());
                    court.setCode(dto.getCode());
                    court.setCourtLevelId(dto.getCourtLevelId());
                    court.setDisplayName(dto.getDisplayName());
                    court.setDistrictId(dto.getDistrictId());
                    court.setSubSpCode(dto.getSubSpCode());
                    court.setWardId(dto.getWardId());
                    court.setZoneId(dto.getZoneId());
                    court.setActive(dto.getActive());
                    court.setUpdatedAt(now); // Update the timestamp
                } else {

                    court = new Court();
                    court.setUuid(UUID.randomUUID());
                    court.setCourtId(dto.getId());
                    court.setName(dto.getName());
                    court.setCode(dto.getCode());
                    court.setCourtLevelId(dto.getCourtLevelId());
                    court.setDisplayName(dto.getDisplayName());
                    court.setDistrictId(dto.getDistrictId());
                    court.setSubSpCode(dto.getSubSpCode());
                    court.setWardId(dto.getWardId());
                    court.setZoneId(dto.getZoneId());
                    court.setActive(dto.getActive());
                    court.setCreatedAt(now); // Set creation timestamp
                    court.setUpdatedAt(now); // Set update timestamp
                    court.setDeletedAt(null); // Initialize deletedAt to null
                    court.setCreatedBy("System"); // Set createdBy to "System"
                }
                courtRepository.save(court);
            }
        } else {
            // Throw a more detailed exception with status and reason
            throw new RuntimeException("Failed to fetch court from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
//    @Cacheable(value = "courts")
    public List<MasterDataResponseDto> getAll() {
        return courtRepository.findAll()
                .stream()
                .map(court -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(court.getUuid());
                    dto.setName(court.getName());
                    return dto;
                })
                .toList();
    }


}
