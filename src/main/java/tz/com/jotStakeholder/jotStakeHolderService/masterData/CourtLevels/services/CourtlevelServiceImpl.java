package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities.CourtLevels;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.repository.CourtLevelRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor

public class CourtlevelServiceImpl implements CourtLevelService {

    @Value("${court.level.url}")
    private String courtLevelsUrl;

    private final CourtLevelRepository courtLevelRepository;

    private final RestTemplate restTemplate;




    @Override
    public void fetchAndSaveCourtLevels() {


        ResponseEntity<CourtLevelResponseDto> responseEntity = restTemplate.getForEntity(courtLevelsUrl, CourtLevelResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtLevelDto> courtLevels = responseEntity.getBody().getCourt_levels();

            LocalDateTime now = LocalDateTime.now();

            for (CourtLevelDto dto : courtLevels) {
                CourtLevels courtLevel;

                Optional<CourtLevels> existingCourtLevel = courtLevelRepository.findById(dto.getId());

                if (existingCourtLevel.isPresent()) {

                    courtLevel = existingCourtLevel.get();
                    courtLevel.setName(dto.getName());
                    courtLevel.setCode(dto.getCode());
                    courtLevel.setUpdatedAt(now);
                    log.info("Updated existing CourtLevel with ID: {}", dto.getId());
                } else {
                    courtLevel = new CourtLevels();
                    courtLevel.setId(dto.getId());
                    courtLevel.setName(dto.getName());
                    courtLevel.setCode(dto.getCode());
                    courtLevel.setCreatedAt(now);
                    courtLevel.setUpdatedAt(now);
                    log.info("Created new CourtLevel with ID: {}", dto.getId());
                }
                courtLevelRepository.save(courtLevel);
            }
        } else {
            throw new RuntimeException("Failed to fetch court levels from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }





    @Override
    public CourtLevels add(CourtLevelDto dto) {

        LocalDateTime now = LocalDateTime.now();
        CourtLevels court = new CourtLevels(dto.getId(), dto.getName(), dto.getCode(),
                now, now, null);
        CourtLevels courtLevel = courtLevelRepository.save(court);
        log.info("SAVED :{}", courtLevel.toString());
        return courtLevel;
    }



    @Override
    public Page<MasterDataResponseDto> getAll(Pageable pageable) {

        Page<CourtLevels> page = courtLevelRepository.findAll(pageable);

        return page.map(courtLevel -> {
            MasterDataResponseDto dto = new MasterDataResponseDto();
            dto.setId(courtLevel.getId());
            dto.setName(courtLevel.getName());
            return dto;
        });
    }


    @Override
    public Optional<CourtLevels> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public CourtLevels deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public CourtLevels updateCourtLevel(Long courtLevelId, CourtLevelDto courtLevel) {
        return null;
    }




}
