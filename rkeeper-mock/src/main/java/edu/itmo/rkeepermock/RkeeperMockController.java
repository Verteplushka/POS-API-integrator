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

    private final Map<Integer, Integer> totalTablesCache = Map.of(199990001, 10);

    @PostMapping("/getTableList")
    public Map<String, Object> getTableList(@RequestBody Map<String, Object> req) {
        int objectId = extractObjectId(req);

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
        int objectId = extractObjectId(req);

        List<Map<String, Object>> orders = List.of(
                Map.of("tableCode", 1, "isFinished", false, "isReserve", false),
                Map.of("tableCode", 3, "isFinished", false, "isReserve", true),
                Map.of("tableCode", 5, "isFinished", false, "isReserve", false)
        );

        Map<String, Object> resp = new HashMap<>();
        resp.put("taskResponse", Map.of("orders", orders));
        resp.put("responseCommon", Map.of("taskType", "GetOrderList", "objectId", objectId));
        return resp;
    }

    private int extractObjectId(Map<String, Object> req) {
        Map<String, Object> params = (Map<String, Object>) req.get("params");
        Map<String, Object> sync = (Map<String, Object>) params.get("sync");
        return (int) sync.get("objectId");
    }
}
