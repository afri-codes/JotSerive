package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.*;
import java.util.Base64;
import java.util.HashMap;

@Slf4j
@Component
public class GovEsbHelper {

    static {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    @Value("${govesb.client-private-key}")
    private String clientPrivateKey;

    @Value("${govesb.public-key}")
    private String esbPublicKey;

    @Value("${govesb.client-id}")
    private String clientId;

    @Value("${govesb.client-secret}")
    private String clientSecret;

    @Value("${govesb.token-url}")
    private String esbTokenUrl;

    @Value("${govesb.engine-url}")
    private String esbEngineUrl;

    @Value("${govesb.user-id}")
    private String userId;

    private String apiCode;
    private String requestBody;
    private String format = "json";
    private String accessToken;

    /* =========================================================
       ACCESS TOKEN
       ========================================================= */

    public JsonNode getAccessToken() throws Exception {

        assertNotNull();

        String basicAuth = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret)
                        .getBytes(StandardCharsets.UTF_8));

        String formBody =
                "client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                        "&client_secret=" + URLEncoder.encode(clientSecret, StandardCharsets.UTF_8) +
                        "&grant_type=client_credentials";

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(esbTokenUrl))
                .header("Authorization", "Basic " + basicAuth)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode tokenNode = mapper.readTree(response.body());

        if (response.statusCode() != 200 || !tokenNode.has("access_token")) {
            throw new Exception("Failed to obtain access token: " + response.body());
        }

        this.accessToken = tokenNode.get("access_token").asText();
        return tokenNode;
    }

    /* =========================================================
       PUBLIC REQUEST METHODS
       ========================================================= */

    public String requestData(String apiCode, String body, String format) throws Exception {
        return request(apiCode, body, format, false, null,
                esbEngineUrl + "/request", null);
    }

    public String requestData(String apiCode, String body, String format,
                              HashMap<String, String> headers) throws Exception {
        return request(apiCode, body, format, false, null,
                esbEngineUrl + "/request", headers);
    }

    public String pushData(String apiCode, String body, String format) throws Exception {
        return request(apiCode, body, format, true, null,
                esbEngineUrl + "/push-request", null);
    }

    /* =========================================================
       CORE REQUEST PIPELINE
       ========================================================= */

    private String request(String apiCode,
                           String requestBody,
                           String format,
                           boolean isPush,
                           String institutionUserId,
                           String url,
                           HashMap<String, String> headers) throws Exception {

        initializeRequest(apiCode, requestBody, format);

        String esbPayload = createEsbRequest(isPush, institutionUserId);
        log.info("ESB REQUEST → {}", esbPayload);

        String response = sendEsbRequest(esbPayload, url, headers);
        return verifyThenReturnData(response, this.format);
    }

    /* =========================================================
       HTTP SENDER
       ========================================================= */

    private String sendEsbRequest(String body, String url,
                                  HashMap<String, String> headers) {

        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/" + format)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));

            if (headers != null) {
                headers.forEach(builder::header);
            }

            HttpResponse<String> response =
                    client.send(builder.build(), HttpResponse.BodyHandlers.ofString());

            return response.body();

        } catch (Exception e) {
            log.error("GovESB request failed", e);
            return null;
        }
    }

    /* =========================================================
       ESB REQUEST CREATION
       ========================================================= */

    private String createEsbRequest(boolean isPush, String userId) throws Exception {
        return format.equals("xml")
                ? createXmlRequest(isPush, userId)
                : createJsonRequest(isPush, userId);
    }

    private String createJsonRequest(boolean isPush, String userId) throws Exception {
        ObjectNode data = createEsbData(isPush, userId);
        String payload = data.toString();
        String signature = signPayloadECC(payload);

        ObjectNode root = new JsonMapper().createObjectNode();
        root.set("data", data);
        root.put("signature", signature);
        return root.toString();
    }

    private String createXmlRequest(boolean isPush, String userId) throws Exception {
        XmlMapper mapper = new XmlMapper();
        ObjectNode data = createEsbData(isPush, userId);

        String payload = mapper.writer()
                .withRootName("data")
                .writeValueAsString(data);

        String signature = signPayloadECC(payload);

        ObjectNode root = mapper.createObjectNode();
        root.set("data", data);
        root.put("signature", signature);

        return mapper.writer()
                .withRootName("esbrequest")
                .writeValueAsString(root);
    }

    private ObjectNode createEsbData(boolean isPush, String userId)
            throws JsonProcessingException {

        ObjectMapper mapper = getMapper();
        ObjectNode node = mapper.createObjectNode();

        node.put(isPush ? "pushCode" : "apiCode", apiCode);

        if (requestBody != null) {
            node.set("esbBody", mapper.readTree(requestBody));
        }

        if (userId != null) {
            node.put("userId", userId);
        }

        return node;
    }

    /* =========================================================
       SIGN & VERIFY (ECC secp256k1)
       ========================================================= */

    private String signPayloadECC(String payload) throws Exception {

        KeyFactory factory = KeyFactory.getInstance("EC", "BC");

        PrivateKey privateKey = factory.generatePrivate(
                new PKCS8EncodedKeySpec(
                        Base64.getDecoder()
                                .decode(clientPrivateKey.replaceAll("\\s", ""))
                )
        );

        Signature signer = Signature.getInstance("SHA256withECDSA", "BC");
        signer.initSign(privateKey);
        signer.update(payload.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(signer.sign());
    }

    private boolean verifyPayloadECC(String data, String signature) {

        try {
            KeyFactory factory = KeyFactory.getInstance("EC", "BC");

            PublicKey publicKey = factory.generatePublic(
                    new X509EncodedKeySpec(
                            Base64.getDecoder().decode(esbPublicKey)
                    )
            );

            Signature verifier = Signature.getInstance("SHA256withECDSA", "BC");
            verifier.initVerify(publicKey);
            verifier.update(data.getBytes(StandardCharsets.UTF_8));

            return verifier.verify(Base64.getDecoder().decode(signature));

        } catch (Exception e) {
            log.error("Signature verification failed", e);
            return false;
        }
    }

    /* =========================================================
       RESPONSE VERIFICATION
       ========================================================= */

    public String verifyThenReturnData(String esbResponse, String format)
            throws JsonProcessingException {

        if (esbResponse == null) return null;

        this.format = format;
        ObjectMapper mapper = getMapper();
        JsonNode root = mapper.readTree(esbResponse);

        String data = format.equals("xml")
                ? mapper.writer().withRootName("data")
                .writeValueAsString(root.get("data"))
                : root.get("data").toString();

        String signature = root.get("signature").asText();

        return verifyPayloadECC(data, signature) ? data : null;
    }

    /* =========================================================
       HELPERS
       ========================================================= */

    private ObjectMapper getMapper() {
        return format.equalsIgnoreCase("xml")
                ? new XmlMapper()
                : new JsonMapper();
    }

    private void initializeRequest(String apiCode, String body, String format)
            throws Exception {

        this.apiCode = apiCode;
        this.requestBody = body;
        this.format = format;

        getAccessToken();
    }

    private void assertNotNull() throws Exception {
        if (clientId == null || clientSecret == null ||
                clientPrivateKey == null || esbPublicKey == null ||
                esbTokenUrl == null || esbEngineUrl == null) {
            throw new Exception("GovESB configuration missing");
        }
    }
}
