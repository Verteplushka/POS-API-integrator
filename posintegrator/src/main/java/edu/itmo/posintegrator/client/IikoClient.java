package edu.itmo.posintegrator.client;

import edu.itmo.posintegrator.util.PosProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class IikoClient {

    private final RestTemplate restTemplate;
    private final PosProperties props;

    public Map<String, Object> getWorkload(List<String> restaurantSectionIds) {
        String url = props.getIiko().getBaseUrl() + "/api/1/reserve/restaurant_sections_workload";

        Map<String, Object> body = Map.of(
                "restaurantSectionIds", restaurantSectionIds,
                "dateFrom", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"))
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        return restTemplate.postForObject(url, entity, Map.class);
    }

    public Map<String, Object> getWorkload(String restaurantSectionId) {
        return getWorkload(List.of(restaurantSectionId));
    }
}