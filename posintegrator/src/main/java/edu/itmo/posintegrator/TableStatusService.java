package edu.itmo.posintegrator;

import edu.itmo.posintegrator.client.IikoClient;
import edu.itmo.posintegrator.client.RkeeperClient;
import edu.itmo.posintegrator.entity.PosType;
import edu.itmo.posintegrator.entity.Restaurant;
import edu.itmo.posintegrator.exception.ExternalApiException;
import edu.itmo.posintegrator.exception.RestaurantNotFoundException;
import edu.itmo.posintegrator.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TableStatusService {

    private final RestaurantRepository repository;
    private final IikoClient iikoClient;
    private final RkeeperClient rkeeperClient;

    private static final int BUFFER_MINUTES = 15;
    private static final int RESERVE_AHEAD_MINUTES = 60;

    public Map<String, Object> getFreeTables(Long restaurantId) {
        Restaurant restaurant = repository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));

        try {
            int freeTables = (restaurant.getPosType() == PosType.IIKO)
                    ? calculateFreeTablesIiko(restaurant)
                    : calculateFreeTablesRkeeper(restaurant);

            return Map.of(
                    "restaurantId", restaurant.getId(),
                    "externalId", restaurant.getExternalId(),
                    "posType", restaurant.getPosType(),
                    "totalTables", restaurant.getTotalTables(),
                    "freeTables", freeTables,
                    "occupiedTables", restaurant.getTotalTables() - freeTables
            );

        } catch (Exception e) {
            log.error("Ошибка при получении статуса столов для ресторана {}", restaurantId, e);
            throw new ExternalApiException("Не удалось получить данные от POS-системы: " + e.getMessage());
        }
    }

    private int calculateFreeTablesIiko(Restaurant r) {
        Map<String, Object> response = iikoClient.getWorkload(r.getExternalId());

        List<Map<String, Object>> reserves = getListOfMaps(response, "reserves");
        if (reserves.isEmpty()) {
            return r.getTotalTables();
        }

        Set<String> occupied = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();

        for (Map<String, Object> reserve : reserves) {
            if (isReserveActiveNow(reserve, now)) {
                List<String> tableIds = getListOfStrings(reserve, "tableIds");
                occupied.addAll(tableIds);
            }
        }

        return r.getTotalTables() - occupied.size();
    }

    private boolean isReserveActiveNow(Map<String, Object> reserve, LocalDateTime now) {
        String startTimeStr = (String) reserve.get("estimatedStartTime");
        Integer durationMin = (Integer) reserve.get("durationInMinutes");

        if (startTimeStr == null || durationMin == null) return false;

        try {
            LocalDateTime start = LocalDateTime.parse(startTimeStr,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            LocalDateTime end = start.plusMinutes(durationMin);

            return now.isAfter(start.minusMinutes(BUFFER_MINUTES))
                    && now.isBefore(end.plusMinutes(BUFFER_MINUTES));
        } catch (Exception e) {
            log.warn("Не удалось распарсить время брони iiko: {}", startTimeStr);
            return false;
        }
    }

    private int calculateFreeTablesRkeeper(Restaurant r) {
        int objectId = Integer.parseInt(r.getExternalId());

        Map<String, Object> tableResp = rkeeperClient.getTableList(objectId);
        List<Map<String, Object>> tables = getListOfMaps(
                getMap(tableResp, "taskResponse"), "tables");

        int totalTables = !tables.isEmpty() ? tables.size() : r.getTotalTables();

        Map<String, Object> orderResp = rkeeperClient.getOrderList(objectId);
        List<Map<String, Object>> orders = getListOfMaps(
                getMap(orderResp, "taskResponse"), "orders");

        Set<Integer> occupied = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();

        for (Map<String, Object> order : orders) {
            if (isOrderOccupyingTableNow(order, now)) {
                Integer tableCode = (Integer) order.get("tableCode");
                if (tableCode != null) {
                    occupied.add(tableCode);
                }
            }
        }

        return totalTables - occupied.size();
    }

    private boolean isOrderOccupyingTableNow(Map<String, Object> order, LocalDateTime now) {
        Boolean isFinished = (Boolean) order.get("isFinished");
        if (Boolean.TRUE.equals(isFinished)) return false;

        Boolean isReserve = (Boolean) order.get("isReserve");
        String createTimeStr = (String) order.get("createTime");
        String durationStr = (String) order.get("duration");

        if (!Boolean.TRUE.equals(isReserve)) {
            return true;
        }

        if (createTimeStr == null) return false;

        try {
            LocalDateTime reserveStart = parseFlexibleDateTime(createTimeStr);

            if (durationStr == null || durationStr.isBlank()) {
                return reserveStart.isBefore(now.plusMinutes(RESERVE_AHEAD_MINUTES));
            }

            return isCurrentlyOccupied(now, reserveStart, durationStr);

        } catch (Exception e) {
            log.warn("Не удалось распарсить резерв: createTime={}, duration={}", createTimeStr, durationStr, e);
            return false;
        }
    }

    private boolean isCurrentlyOccupied(LocalDateTime now, LocalDateTime reserveStart, String durationStr) {
        try {
            String[] parts = durationStr.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            int seconds = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;

            long durationMinutes = hours * 60L + minutes + (seconds >= 30 ? 1 : 0);

            LocalDateTime reserveEnd = reserveStart.plusMinutes(durationMinutes);

            return now.isAfter(reserveStart.minusMinutes(BUFFER_MINUTES))
                    && now.isBefore(reserveEnd.plusMinutes(BUFFER_MINUTES));

        } catch (Exception e) {
            log.warn("Ошибка расчёта продолжительности: {}", durationStr);
            return true;
        }
    }

    private LocalDateTime parseFlexibleDateTime(String timeStr) {
        if (timeStr.contains("T")) {
            if (timeStr.contains(".")) {
                timeStr = timeStr.substring(0, timeStr.indexOf("."));
            }
            return LocalDateTime.parse(timeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        return LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private List<Map<String, Object>> getListOfMaps(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value instanceof List<?> list) {
            return (List<Map<String, Object>>) list;
        }
        return Collections.emptyList();
    }

    private List<String> getListOfStrings(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value instanceof List<?> list) {
            return (List<String>) list;
        }
        return Collections.emptyList();
    }

    private Map<String, Object> getMap(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value instanceof Map<?, ?> m) {
            return (Map<String, Object>) m;
        }
        return Collections.emptyMap();
    }
}