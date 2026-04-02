package edu.itmo.iikomock;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/1")
public class IikoMockController {

    @PostMapping("/reserve/restaurant_sections_workload")
    public Map<String, Object> workload(@RequestBody Map<String, Object> body) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("correlationId", "mock-corr-" + System.currentTimeMillis());

        List<Map<String, Object>> reserves = List.of(
                Map.of(
                        "id", "reserve-1",
                        "tableIds", List.of("table-uuid-1", "table-uuid-2", "table-uuid-3"),
                        "estimatedStartTime", "2026-04-02 14:00:00.000",
                        "durationInMinutes", 180,
                        "guestsCount", 12
                ),
                Map.of(
                        "id", "reserve-2",
                        "tableIds", List.of("table-uuid-4", "table-uuid-5"),
                        "estimatedStartTime", "2026-04-02 15:30:00.000",
                        "durationInMinutes", 60,
                        "guestsCount", 4
                )
        );

        resp.put("reserves", reserves);
        return resp;
    }
}
