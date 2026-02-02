package tz.com.jotStakeholder.jotStakeHolderService.config.responses;


import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ApiResponseUtil {



    public <T> ApiResponseEntity<T> getResponse(T data) {
        return this.createResponse(null, null, data, ResponseEnum.SUCCESS);
    }

    public <T> ApiResponseEntity<T> getResponse(T data, ResponseEnum response) {
        return this.createResponse(null, null, data, response);
    }

    public <T> ApiResponseEntity<T> getResponse(String trxId, T data, ResponseEnum response) {
        return this.createResponse(trxId, null, data, response);
    }


    public <T> ApiResponseEntity<T> getResponse(String trx,T data,String message, ResponseEnum response) {
        return this.createResponse(trx, message, data, response);
    }

    public ApiResponseEntity<Map<String, Object>> getPagedResponse(String trx,String message, List<?> data, int page, int size, long totalElements, ResponseEnum response)
    {
        return this.createResponse(trx, message, new HashMap<String, Object>() {{
            put("content", data);
            put("page", page);
            put("size", size);
            put("totalElements", totalElements);
        }}, response);
    }

    private <T> ApiResponseEntity<T> createResponse(String trxId, String message, T data, ResponseEnum response) {
        String statusMsg = message == null ? response.getStatusMessage() : message;
        String status  = response.isSuccess()? "SUCCESS" : "FAILED";
        return new ApiResponseEntity<T>(data,trxId,status,response.getStatusCode(),statusMsg, HttpStatus.valueOf(response.getHttpStatus()));
    }



    @Data
    public static class GeneralResponse<T> {

        private String status;

        private String trxnId;

        private Integer statusCode;

        private String message;

        private T data;

        public GeneralResponse(String status, String trxId, Integer statusCode, String message, T data) {
            super();
            this.status = status;
            this.trxnId = trxId;
            this.statusCode = statusCode;
            this.message = message;
            this.data = data;
        }
    }

    @Data
    public static class MessageResponse<T>{
        private Integer status;

        private String trxnId;

        private String message;
    }

    private static class GeneralResponseEntity<T> extends ResponseEntity<GeneralResponse<T>> {

        public GeneralResponseEntity(GeneralResponse<T> genResp,HttpStatus httpStatus) {
            super(genResp, httpStatus);
        }

    }

    public class ApiResponseEntity<T> extends GeneralResponseEntity<T> {
        public ApiResponseEntity(T respObj,String trxnId,String status,Integer statusCode,String message,HttpStatus httpStatus) {
            super(new GeneralResponse<T>(status, trxnId, statusCode, message, respObj),httpStatus);
        }
    }
}

