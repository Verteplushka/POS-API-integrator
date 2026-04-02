package edu.itmo.rkeepermock;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

        Map<String, Object> resp = new HashMap<>();
        List<Map<String, Object>> tables = new ArrayList<>();
        int total = totalTablesCache.getOrDefault(objectId, 10);

        for (int i = 1; i <= total; i++) {
            tables.add(Map.of(
                    "maxGuests", 6,
                    "name", "Стол " + i,
                    "code", i,
                    "hallName", "Главный зал"
            ));
        }

        Map<String, Object> taskResponse = Map.of("tables", tables);
        resp.put("taskResponse", taskResponse);
        resp.put("responseCommon", Map.of(
                "taskType", "GetTableList",
                "objectId", objectId,
                "taskGuid", "mock-guid-" + System.currentTimeMillis()
        ));
        return resp;
    }

    @PostMapping("/getOrderList")
    public Map<String, Object> getOrderList(@RequestBody Map<String, Object> req) {
        Long objectId = extractObjectId(req);

        List<Map<String, Object>> orders = List.of(
                Map.of("tableCode", 1, "isFinished", false, "isReserve", false),
                Map.of("tableCode", 3, "isFinished", false, "isReserve", true),
                Map.of("tableCode", 5, "isFinished", false, "isReserve", false),
                Map.of("tableCode", 8, "isFinished", false, "isReserve", false)
        );

        Map<String, Object> resp = new HashMap<>();
        resp.put("taskResponse", Map.of("orders", orders));
        resp.put("responseCommon", Map.of(
                "taskType", "GetOrderList",
                "objectId", objectId,
                "taskGuid", "mock-guid-" + System.currentTimeMillis()
        ));
        return resp;
    }

    private Long extractObjectId(Map<String, Object> req) {
        try {
            Map<String, Object> params = (Map<String, Object>) req.get("params");
            if (params == null) {
                throw new IllegalArgumentException("Поле 'params' отсутствует");
            }

            Map<String, Object> sync = (Map<String, Object>) params.get("sync");
            if (sync == null) {
                throw new IllegalArgumentException("Поле 'sync' отсутствует");
            }

            Object objectIdObj = sync.get("objectId");
            if (objectIdObj == null) {
                throw new IllegalArgumentException("Поле 'objectId' отсутствует");
            }

            if (objectIdObj instanceof Number number) {
                return number.longValue();
            } else if (objectIdObj instanceof String str) {
                return Long.parseLong(str);
            } else {
                throw new IllegalArgumentException("Неизвестный тип objectId: " + objectIdObj.getClass());
            }

        } catch (Exception e) {
            throw new RuntimeException("Ошибка при извлечении objectId: " + e.getMessage(), e);
        }
    }
}