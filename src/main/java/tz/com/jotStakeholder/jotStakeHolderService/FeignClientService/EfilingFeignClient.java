package tz.com.jotStakeholder.jotStakeHolderService.FeignClientService;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.CaseDetailsBody;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ProbateDetailsDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.UserDetailsBody;
import tz.com.jotStakeholder.jotStakeHolderService.config.AppConstants;
import tz.com.jotStakeholder.jotStakeHolderService.config.FeignConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.EsbResponse;

@FeignClient(name = "ecms-api", url = "${esb.url}", configuration = FeignConfig.class)
public interface EfilingFeignClient {
        @GetMapping(AppConstants.API_PREFIX +"/get/case/byreferenceNumber/{reference}")
        EsbResponse<CaseDetailsBody> getCaseDetailsByReference(@PathVariable("reference") String reference);

        @GetMapping(AppConstants.API_PREFIX +"/getUserProfile/{nidaNumber}")
        EsbResponse<UserDetailsBody> getUserProfileByNidaNumber(@PathVariable("nidaNumber") String nidaNumber);

        @GetMapping(AppConstants.API_PREFIX +"/get/probate/case/details/{reference}")
        EsbResponse<ProbateDetailsDto> getProbateAdministratorByReference(@PathVariable("reference") String reference);

}
