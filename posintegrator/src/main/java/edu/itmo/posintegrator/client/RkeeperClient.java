package edu.itmo.posintegrator.client;

import edu.itmo.posintegrator.util.PosProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RkeeperClient {

    private final RestTemplate restTemplate;
    private final PosProperties props;

    public Map<String, Object> getTableList(int objectId) {
        String url = props.getRkeeper().getBaseUrl() + "/api/getTableList";

        Map<String, Object> requestBody = createRequestBody(objectId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        return restTemplate.postForObject(url, entity, Map.class);
    }

    public Map<String, Object> getOrderList(int objectId) {
        String url = props.getRkeeper().getBaseUrl() + "/api/getOrderList";

        Map<String, Object> requestBody = createRequestBody(objectId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        return restTemplate.postForObject(url, entity, Map.class);
    }

    private Map<String, Object> createRequestBody(int objectId) {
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