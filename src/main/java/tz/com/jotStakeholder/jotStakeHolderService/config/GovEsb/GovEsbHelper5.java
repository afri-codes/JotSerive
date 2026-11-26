package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.EncodedKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

@Slf4j
@Component
public class GovEsbHelper5 {


    @Value("${govesb.client-private-key}")
    public String clientPrivateKey;

    @Value("${govesb.public-key}")
    public String esbPublicKey;

    @Value("${govesb.client-id}")
    public String clientId;

    @Value("${govesb.client-secret}")
    public String clientSecret;

    @Value("${govesb.token-url}")
    public String esbTokenUrl;

    @Value("${govesb.engine-url}")
    public String esbEngineUrl;

    @Value("${govesb.nida-user-id}")
    public String nidaUserId;

    public String apiCode;

    public String requestBody;

    public String format = "json";
    public String accessToken;

    public JsonNode getAccessToken() throws Exception {
        JsonNode tokenResponse;
        String responseString;
        String plainCredentials = clientId + ":" + clientSecret;
        String base64Credentials = new String(Base64.getEncoder().encode(plainCredentials.getBytes()));
        String authorizationHeader = "Basic " + base64Credentials;
        try {
            HttpClient httpClient = HttpClientBuilder.create().build();
            HttpPost request = new HttpPost(this.esbTokenUrl);
            List<NameValuePair> nvps = new ArrayList<>();
            nvps.add(new BasicNameValuePair("client_id", clientId));
            nvps.add(new BasicNameValuePair("client_secret", clientSecret));
            nvps.add(new BasicNameValuePair("grant_type", "client_credentials"));
            request.setEntity(new UrlEncodedFormEntity(nvps));
            request.addHeader("Authorization", authorizationHeader);
            request.addHeader("Content-Type", "application/x-www-form-urlencoded");
            HttpResponse response = httpClient.execute(request);
            responseString = EntityUtils.toString(response.getEntity(), "UTF-8");
            ObjectMapper mapper = new ObjectMapper();
            tokenResponse = mapper.readTree(responseString);
            if (response.getStatusLine().getStatusCode() == 200) {
                if (tokenResponse.has("access_token")) {
                    this.accessToken = tokenResponse.get("access_token").asText();
                }
            } else {
                throw new Exception("Could not get access token from esb");
            }
            log.debug("GovESB access token request succeeded. tokenPresent={}", tokenResponse.has("access_token"));
            return tokenResponse;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    // Normal Synchronous requests
    public String requestData(String apiCode, String requestBody, String format) throws Exception {
        return request(apiCode, requestBody, format, false, null, this.esbEngineUrl + "/request", null);
    }

    public String requestData(String apiCode, String requestBody, String format, HashMap<String, String> headers)
            throws Exception {
        return request(apiCode, requestBody, format, false, null, this.esbEngineUrl + "/request", headers);
    }

    // Nida requests
    public String requestNida(String apiCode, String requestBody, String format) throws Exception {
        if (this.nidaUserId == null) {
            throw new Exception("nidaUserId is required");
        }
        return request(apiCode, requestBody, format, false, this.nidaUserId, this.esbEngineUrl + "/nida-request", null);
    }

    // Pushing data to GovESB
    public String pushData(String apiCode, String requestBody, String format) throws Exception {
        log.info("Request Body: {}", requestBody);
        return request(apiCode, requestBody, format, true, null, this.esbEngineUrl + "/push-request", null);
    }

    private String request(String apiCode, String requestBody, String format, boolean isPushRequest, String nidaUserId,
                           String esbRequestUrl, HashMap<String, String> headers) throws Exception {
        initializeRequest(apiCode, requestBody, format);
        String esbRequestBody = createEsbRequest(isPushRequest, nidaUserId);
        log.info("Complete GovESB request y. apiCode={}, push={}, bodyPresent={}", apiCode, isPushRequest,
                esbRequestBody != null && !esbRequestBody.isBlank());
        log.info("Headers hapa: {}",headers);
        log.info("Headers and request body: {}",esbRequestBody);
        String esbResponse = sendEsbRequest(esbRequestBody, esbRequestUrl, headers);
        log.info("GovESB response received r. apiCode={}, empty={}", apiCode,
                esbResponse == null || esbResponse.isBlank());
        return this.verifyThenReturnData(esbResponse, this.format);
    }

    public String successResponse(String requestBody, String format) throws Exception {
        return esbResponse(true, requestBody, null, format, false);
    }

    public String failureResponse(String requestBody, String message, String format) throws Exception {
        return esbResponse(false, requestBody, message, format, false);
    }

    // Return a handled successful asynchronous response
    public String handledFailureResponse(String requestBody, String message, String format) {
        try {
            return esbResponse(false, requestBody, message, format, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Return a successful asynchronous response
    public String asyncSuccessResponse(String requestBody, String requestId,String format) throws Exception {
        return asyncResponse_(true,requestBody, requestId, null, true,format);
    }

    // Return a failure asynchronous response
    public String asyncFailureResponse(String requestBody, String message, String format) throws Exception {
        return esbResponse(false, requestBody, message, format, true);
    }

    private String esbResponse(boolean isSuccess, String requestBody, String message, String format,
                               boolean isAsyncResponse) throws Exception {
        return createEsbResponse(isSuccess, requestBody, null, message, isAsyncResponse);
    }

    private String asyncResponse(String requestBody, String requestId, String format) throws Exception {
        return createEsbResponse(true, requestBody, requestId, null, true);
    }

    private String createEsbResponse(boolean isSuccess, String requestBody, String requestId, String message, boolean isAsyncResponse)
            throws Exception {
        return createJsonResponse(isSuccess, requestBody, requestId, message, isAsyncResponse);
    }

    private String createJsonResponse(boolean isSuccess, String requestBody, String requestId, String message, boolean isAsyncResponse)
            throws Exception {
        ObjectMapper mapper = new JsonMapper();
        JsonNode dataNode = createResponseData(isSuccess, requestBody, requestId, message, isAsyncResponse);
        String signature = this.signData(dataNode.toString());
        ObjectNode responseNode = mapper.createObjectNode();
        responseNode.set("data", dataNode);
        responseNode.put("signature", signature);
        return responseNode.toString();
    }

    private ObjectNode createResponseData(boolean isSuccess, String requestBody, String requestId, String message,
                                          boolean isAsyncResponse) throws JsonProcessingException {
        JsonMapper mapper = new JsonMapper();
        ObjectNode dataNode = mapper.createObjectNode();
        dataNode.put("success", isSuccess);

        if (requestBody != null) {
            JsonNode esbBodyNode = mapper.readTree(requestBody);
            dataNode.set("esbBody", esbBodyNode);
        }
        if (message != null && !isSuccess) {
            dataNode.put("message", message);
        }

        if (isAsyncResponse && isSuccess) {
            log.info("RequestId hii hapa {} :", requestId);
            dataNode.put("requestId", requestId);
        }

        return dataNode;
    }

    // TODO: make sure format and other required properties are not null

    public String verifyThenReturnData(String esbResponse, String format) throws JsonProcessingException {
        if (format != null) {
            this.format = format;
        }

        ObjectMapper mapper = new JsonMapper();
        JsonNode node;
        node = mapper.readTree(esbResponse);

        if (!node.has("signature") || !node.has("data")) {
            log.error("Unexpected GovESB response, missing signature/data: {}", esbResponse);
            throw new JsonProcessingException("Unexpected GovESB response: missing signature/data") {
            };
        }

        String data = "";
        String signature = node.get("signature").toString();
        if (this.format.equals("json")) {
            data = node.get("data").toString();
        } else {
            data = mapper.writer().withRootName("data").writeValueAsString(node.get("data"));
        }
        log.info("verfiy payload: {}", data);
        log.info("verfiy payload signature: {}", signature);
        boolean isValid = verifyPayloadECC(data, signature);
        if (!isValid) {
            System.out.println("Signature verification failed!");
            return null;
        }
        return data;
    }

    private void initializeRequest(String apiCode, String requestBody, String format) throws Exception {
        assertNotNull();
        this.getAccessToken();
        this.validateRequestParameters(apiCode, requestBody, format);
    }

    private String sendEsbRequest(String requestBody, String esbRequestUrl, HashMap<String, String> headers) {
        String esbResponse = "";

        HttpClient httpClient = HttpClientBuilder.create().build();
        try {
            HttpPost request = new HttpPost(esbRequestUrl);
            request.addHeader("Authorization", "Bearer " + this.accessToken);
            request.addHeader("Content-Type", "application/" + this.format);
            log.info("heade hapa : {}", request);

            if (headers != null && !headers.isEmpty()) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    request.addHeader(header.getKey(), header.getValue());
                }
            }
            log.info("HH :{}", headers);
            log.info("Request Body: {}", requestBody);
            StringEntity requestEntity = new StringEntity(requestBody);
            request.setEntity(requestEntity);
            log.info("Received raw GovESB response.");
            HttpResponse response = httpClient.execute(request);
            esbResponse = EntityUtils.toString(response.getEntity(), "UTF-8");
            log.debug("Received raw GovESB response.");
        } catch (Exception ex) {
            log.error("Failed to send request to GovESB: {}", ex.getMessage(), ex);
        }
        return esbResponse;
    }

    private String createEsbRequest(boolean isPushRequest, String userId) throws Exception {
        if (this.format.equals("json")) {
            log.info("isPushing={}, userId={}", isPushRequest,userId);
            return this.createJsonRequest(isPushRequest, userId);
        }
        return null;
    }

    private String createJsonRequest(boolean isPushRequest, String userId) throws Exception {
        ObjectNode esbRequestNode = this.createEsbData(isPushRequest, userId);
        String payload = esbRequestNode.toString();
        String signature = this.signData(payload);
        ObjectNode node = new JsonMapper().createObjectNode();
        node.set("data", esbRequestNode);
        node.put("signature", signature);
        return node.toString();
    }

    private ObjectNode createEsbData(boolean isPushRequest, String userId) throws JsonProcessingException {
        ObjectMapper mapper = new JsonMapper();
        ObjectNode esbRequestNode = mapper.createObjectNode();
        esbRequestNode.put(isPushRequest ? "pushCode" : "apiCode", this.apiCode);

        if (userId != null) {
            esbRequestNode.put("userId", this.nidaUserId);
            ObjectNode payloadNode = mapper.createObjectNode();
            payloadNode.set("Payload", mapper.readTree(this.requestBody));
            esbRequestNode.set("esbBody", payloadNode);
        } else {
            if (this.requestBody != null) {
                esbRequestNode.put("esbBody", mapper.readTree(this.requestBody));
            }
        }
        return esbRequestNode;
    }

    private String signData(String payload) throws Exception {
        return signPayloadECC(payload);
    }

    private String signPayloadECC(String payload) throws Exception {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("EC");
            PKCS8EncodedKeySpec encodedKeySpec = new PKCS8EncodedKeySpec(
                    Base64.getDecoder().decode(this.clientPrivateKey.replace("\n", "")));
            PrivateKey privateKey = keyFactory.generatePrivate(encodedKeySpec);
            Signature ecdsaSign = Signature.getInstance("SHA256withECDSA");
            ecdsaSign.initSign(privateKey);
            ecdsaSign.update(payload.getBytes(StandardCharsets.UTF_8));
            byte[] signature = ecdsaSign.sign();
            return Base64.getEncoder().encodeToString(signature);
        } catch (Exception e) {
            throw e;
        }
    }

    private boolean verifyPayloadECC(String data, String signature) {
        try {
            Signature ecdsaVerifySignature = Signature.getInstance("SHA256withECDSA");
            EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(this.esbPublicKey));
            KeyFactory keyFactory = KeyFactory.getInstance("EC");
            PublicKey publicKey = keyFactory.generatePublic(publicKeySpec);
            ecdsaVerifySignature.initVerify(publicKey);
            ecdsaVerifySignature.update(data.getBytes(StandardCharsets.UTF_8));
            return ecdsaVerifySignature.verify(Base64.getMimeDecoder().decode(signature));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void validateRequestParameters(String apiCode, String requestBody, String format) throws Exception {
        if (apiCode != null && !apiCode.isEmpty()) {
            this.apiCode = apiCode;
        }

        if (requestBody != null && !requestBody.isEmpty()) {
            this.requestBody = requestBody;
        }

        if (format != null && !format.isEmpty()) {
            this.format = format;
        }

        if (this.apiCode == null) {
            throw new Exception("apiCode can not be null");
        }

        if (this.format == null || (!this.format.equalsIgnoreCase("json") && !this.format.equalsIgnoreCase("xml"))) {
            throw new Exception("format can not be null");
        }
    }

    private void assertNotNull() throws Exception {
        if (this.clientId == null || this.clientSecret == null || this.clientPrivateKey == null
                || this.esbPublicKey == null || this.esbTokenUrl == null || this.esbEngineUrl == null) {
            throw new Exception(
                    "Some EsbHelper properties are null: make sure all required EsbHelper properties are set");
        }
    }

    public String asyncResponse_(boolean isSuccess, String requestBody, String requestId, String message, boolean isAsyncResponse,String format) throws Exception {

        if (this.accessToken == null || this.accessToken.isBlank()) {
            getAccessToken();
        }
        log.info("Received response {} :", requestBody);
        validateRequestParameters(requestId, requestBody, format);

        String response = "";

        if ("json".equalsIgnoreCase(this.format)) {
            response = createJsonResponse(true, requestBody, requestId,null,true);
        }
        log.info("The response sent here rr {}:", response);

        response = esbCurlRequest(response,this.esbEngineUrl + "/async");

        log.info("The response sent here {}:", response);
        return verifyThenReturnData(response,format);
    }

    private String esbCurlRequest(String payload, String url) {

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                "json".equalsIgnoreCase(this.format)
                        ? MediaType.APPLICATION_JSON
                        : MediaType.APPLICATION_XML
        );

        headers.setBearerAuth(this.accessToken);

        HttpEntity<String> entity = new HttpEntity<>(payload, headers);
        log.info("The payload sending to govs {} :", payload);
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
        );

        log.info("Print this here {} :", response);
        return response.getBody();
    }

    public void setClientPrivateKey(String clientPrivateKey) {
        this.clientPrivateKey = clientPrivateKey;
    }

    public void setEsbPublicKey(String esbPublicKey) {
        this.esbPublicKey = esbPublicKey;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public void setEsbTokenUrl(String esbTokenUrl) {
        this.esbTokenUrl = esbTokenUrl;
    }

    public void setEsbEngineUrl(String esbEngineUrl) {
        this.esbEngineUrl = esbEngineUrl;
    }

    public void setNidaUserId(String nidaUserId) {
        this.nidaUserId = nidaUserId;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getFormat() {
        return format;
    }
}
