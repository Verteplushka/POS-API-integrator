package edu.itmo.rkeepermock;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RkeeperMockController {

    private final Map<Long, Integer> totalTablesCache = Map.of(
            199990001L, 10,
            199990246L, 12
    );

    @PostMapping("/getTableList")
    public Map<String, Object> getTableList(@RequestBody Map<String, Object> req) {
        Long objectId = extractObjectId(req);
        int total = totalTablesCache.getOrDefault(objectId, 10);

        List<Map<String, Object>> tables = new ArrayList<>();
        for (int i = 1; i <= total; i++) {
            tables.add(Map.of(
                    "maxGuests", 6,
                    "name", "Стол " + i,
                    "code", i,
                    "hallName", "Главный зал"
            ));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("taskResponse", Map.of("tables", tables));
        response.put("responseCommon", Map.of(
                "taskType", "GetTableList",
                "objectId", objectId,
                "taskGuid", "mock-guid-" + System.currentTimeMillis(),
                "agentGuid", "mock-agent-" + System.currentTimeMillis()
        ));

        return response;
    }

    @PostMapping("/getOrderList")
    public Map<String, Object> getOrderList(@RequestBody Map<String, Object> req) {
        Long objectId = extractObjectId(req);

        List<Map<String, Object>> orders = List.of(
                Map.of(
                        "orderGuid", "d06a58d0-75c8-42f9-b836-e1afdffb53fa",
                        "tableCode", 247,
                        "waiterId", 1,
                        "sum", 0,
                        "unpaid", 0,
                        "isFinished", true,
                        "createTime", "2024-06-22T07:14:24",
                        "isReserve", false
                ),
                Map.of(
                        "orderGuid", "f85e0efa-bff9-4a12-b5f6-56722b58e6a1",
                        "tableCode", 3,
                        "waiterId", 9001,
                        "sum", 0,
                        "unpaid", 0,
                        "isFinished", false,
                        "createTime", LocalDateTime.now().minusMinutes(30).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                        "isReserve", true,
                        "duration", "02:50:00"
                ),
                Map.of(
                        "orderGuid", "dffbb7c2-dea8-4905-805c-edb5d8e61767",
                        "tableCode", 3,
                        "waiterId", 9001,
                        "sum", 408.5,
                        "unpaid", 408.5,
                        "isFinished", false,
                        "createTime", LocalDateTime.now().minusHours(2).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                        "isReserve", false
                ),
                Map.of(
                        "orderGuid", "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                        "tableCode", 8,
                        "waiterId", 5,
                        "sum", 1250.0,
                        "unpaid", 0,
                        "isFinished", false,
                        "createTime", LocalDateTime.now().minusMinutes(45).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                        "isReserve", false
                )
        );

        Map<String, Object> response = new HashMap<>();
        response.put("taskResponse", Map.of("orders", orders));
        response.put("responseCommon", Map.of(
                "taskType", "GetOrderList",
                "objectId", objectId,
                "taskGuid", "mock-guid-" + System.currentTimeMillis(),
                "agentGuid", "d564619a-50c3-3d87-0816-de67ed9c8e18"
        ));

        return response;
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