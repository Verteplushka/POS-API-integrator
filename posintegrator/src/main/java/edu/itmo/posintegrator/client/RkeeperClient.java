package edu.itmo.posintegrator.client;

import edu.itmo.posintegrator.util.PosProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RkeeperClient {

    private final RestTemplate restTemplate;
    private final PosProperties props;

    public Map<String, Object> getTableList(Long objectId, String authToken) {
        String url = props.getRkeeper().getBaseUrl() + "/api/getTableList";
        return postWithAuth(url, objectId, authToken);
    }

    public Map<String, Object> getOrderList(Long objectId, String authToken) {
        String url = props.getRkeeper().getBaseUrl() + "/api/getOrderList";
        return postWithAuth(url, objectId, authToken);
    }

    private Map<String, Object> postWithAuth(String url, Long objectId, String authToken) {
        Map<String, Object> requestBody = createRequestBody(objectId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("AggregatorAuthentication", authToken);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        return restTemplate.postForObject(url, entity, Map.class);
    }

    private Map<String, Object> createRequestBody(Long objectId) {
        Map<String, Object> sync = new HashMap<>();
        sync.put("objectId", objectId);

        Map<String, Object> params = new HashMap<>();
        params.put("sync", sync);

        Map<String, Object> request = new HashMap<>();
        request.put("params", params);
        request.put("taskType", "");

        return request;
    }
}