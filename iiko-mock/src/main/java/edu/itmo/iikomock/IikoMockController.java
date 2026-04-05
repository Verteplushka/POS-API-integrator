package edu.itmo.iikomock;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/1")
public class IikoMockController {

    @PostMapping("/access_token")
    public Map<String, Object> accessToken(@RequestBody Map<String, Object> body) {
        String apiLogin = (String) body.get("apiLogin");

        if (apiLogin == null || apiLogin.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "apiLogin is required");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("token", "mock-iiko-token-" + System.currentTimeMillis());
        response.put("expires", 3600);
        return response;
    }

    @PostMapping("/reserve/restaurant_sections_workload")
    public Map<String, Object> workload(@RequestHeader("Authorization") String authHeader,
                                        @RequestBody Map<String, Object> body) {

        if (!authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("correlationId", "mock-corr-" + System.currentTimeMillis());

        List<Map<String, Object>> reserves = List.of(
                Map.of("id", "reserve-1", "tableIds", List.of("table-1", "table-2"),
                        "estimatedStartTime", "2026-04-05 14:00:00.000", "durationInMinutes", 180)
        );

        resp.put("reserves", reserves);
        return resp;
    }
}