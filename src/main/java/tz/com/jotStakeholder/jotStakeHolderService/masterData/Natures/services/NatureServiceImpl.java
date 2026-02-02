package tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto.NatureDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto.NatureResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.repository.NatureRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor

public class NatureServiceImpl implements NatureService {

    @Value("${case.nature.url}")
    private String courtNatureUrl;

    private final NatureRepository natureRepository;

    private final RestTemplate restTemplate;


    @Override
    public void fetchAndSaveNature() {

        ResponseEntity<NatureResponseDto> responseEntity = restTemplate.getForEntity(courtNatureUrl, NatureResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<NatureDto> natureDtos = responseEntity.getBody().getCase_natures();

            LocalDateTime now = LocalDateTime.now();

            for (NatureDto dto : natureDtos) {
                Nature nature;

                Optional<Nature> existingNature = natureRepository.findById(dto.getId());

                if (existingNature.isPresent()) {

                    nature = existingNature.get();
                    nature.setName(dto.getName());
                    nature.setCaseRegisterId(dto.getCaseRegisterId());
                    nature.setUpdatedAt(now);
                } else {
                    nature = new Nature();
                    nature.setId(dto.getId());
                    nature.setName(dto.getName());
                    nature.setCaseRegisterId(dto.getCaseRegisterId());
                    nature.setCreatedAt(now);
                    nature.setUpdatedAt(now);
                }
                natureRepository.save(nature);
            }
        } else {
            throw new RuntimeException("Failed to fetch court exemption from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }


    @Override
    public Nature add(NatureDto dto) {
        LocalDateTime now = LocalDateTime.now();
        Nature nature = new Nature(dto.getId(), dto.getName(), dto.getCaseRegisterId(),
                now, now, null);
        Nature nature1 = natureRepository.save(nature);
        return nature1;
    }

    @Override
    public Page<MasterDataResponseDto> getAll(Pageable pageable) {
        Page<Nature> natures = natureRepository.findAll(pageable);
        return natures.map(nature -> new MasterDataResponseDto(
                nature.getId(),
                nature.getName()
        ));
    }

    @Override
    public Optional<Nature> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public Nature deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public Nature updateCourtLevel(Long courtLevelId, NatureDto courtLevel) {
        return null;
    }




}
