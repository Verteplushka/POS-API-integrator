package edu.itmo.rkeepermock;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api")
public class RkeeperMockController {

    private final Map<Long, Integer> totalTablesCache = Map.of(199990001L, 10, 199990246L, 12);

    @PostMapping("/getTableList")
    public Map<String, Object> getTableList(@RequestHeader("AggregatorAuthentication") String token,
                                            @RequestBody Map<String, Object> req) {

        validateToken(token);
        Long objectId = extractObjectId(req);

        List<Map<String, Object>> tables = new ArrayList<>();
        int total = totalTablesCache.getOrDefault(objectId, 10);
        for (int i = 1; i <= total; i++) {
            tables.add(Map.of("maxGuests", 6, "name", "Стол " + i, "code", i, "hallName", "Главный зал"));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("taskResponse", Map.of("tables", tables));
        response.put("responseCommon", createResponseCommon("GetTableList", objectId));
        return response;
    }

    @PostMapping("/getOrderList")
    public Map<String, Object> getOrderList(@RequestHeader("AggregatorAuthentication") String token,
                                            @RequestBody Map<String, Object> req) {

        validateToken(token);
        Long objectId = extractObjectId(req);

        List<Map<String, Object>> orders = List.of(
                Map.of("tableCode", 1, "isFinished", false, "isReserve", false),
                Map.of("tableCode", 3, "isFinished", false, "isReserve", true),
                Map.of("tableCode", 5, "isFinished", false, "isReserve", false),
                Map.of("tableCode", 8, "isFinished", false, "isReserve", false)
        );

        Map<String, Object> response = new HashMap<>();
        response.put("taskResponse", Map.of("orders", orders));
        response.put("responseCommon", createResponseCommon("GetOrderList", objectId));
        return response;
    }

    private void validateToken(String token) {
        if (token == null || token.isBlank() || !token.startsWith("mock-rkeeper-")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid AggregatorAuthentication token");
        }
    }

    private Map<String, Object> createResponseCommon(String taskType, Long objectId) {
        return Map.of(
                "taskType", taskType,
                "objectId", objectId,
                "taskGuid", "mock-guid-" + System.currentTimeMillis()
        );
    }

    private Long extractObjectId(Map<String, Object> req) {
        try {
            Map<String, Object> params = (Map<String, Object>) req.get("params");
            Map<String, Object> sync = (Map<String, Object>) params.get("sync");
            Object objId = sync.get("objectId");

            if (objId instanceof Number n) return n.longValue();
            if (objId instanceof String s) return Long.parseLong(s);

            throw new IllegalArgumentException("Не удалось прочитать objectId");
        } catch (Exception e) {
            throw new RuntimeException("Ошибка разбора objectId", e);
        }
    }
}