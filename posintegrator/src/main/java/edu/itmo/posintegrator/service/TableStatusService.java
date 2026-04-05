package edu.itmo.posintegrator.service;

import edu.itmo.posintegrator.client.IikoClient;
import edu.itmo.posintegrator.client.RkeeperClient;
import edu.itmo.posintegrator.entity.Restaurant;
import edu.itmo.posintegrator.exception.AuthenticationException;
import edu.itmo.posintegrator.exception.ExternalApiException;
import edu.itmo.posintegrator.exception.RestaurantNotFoundException;
import edu.itmo.posintegrator.repository.RestaurantRepository;
import edu.itmo.posintegrator.util.Mapper;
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
    private final IikoAuthService iikoAuthService;

    private static final int BUFFER_MINUTES = 15;
    private static final int RESERVE_AHEAD_MINUTES = 60;

    public Map<String, Object> getFreeTables(Long restaurantId) {
        Restaurant r = repository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));

        try {
            int freeTables = switch (r.getPosType()) {
                case IIKO -> calculateFreeTablesIiko(r);
                case RKEEPER -> calculateFreeTablesRkeeper(r);
            };

            return Map.of(
                    "restaurantId", r.getId(),
                    "externalId", r.getExternalId(),
                    "posType", r.getPosType(),
                    "totalTables", r.getTotalTables(),
                    "freeTables", freeTables,
                    "occupiedTables", r.getTotalTables() - freeTables
            );

        } catch (Exception e) {
            log.error("Ошибка получения статуса столов для ресторана {}", restaurantId, e);
            throw new ExternalApiException("Не удалось получить данные от POS-системы: " + e.getMessage());
        }
    }

    private int calculateFreeTablesIiko(Restaurant r) {
        String apiLogin = r.getAuthData();
        if (apiLogin == null) {
            throw new AuthenticationException("Для ресторана не указан apiLogin (iiko)");
        }

        String token = iikoAuthService.getValidToken(apiLogin);
        Map<String, Object> response = iikoClient.getWorkload(r.getExternalId(), token);

        List<Map<String, Object>> reserves = Mapper.getListOfMaps(response, "reserves");
        if (reserves.isEmpty()) return r.getTotalTables();

        Set<String> occupied = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();

        for (Map<String, Object> reserve : reserves) {
            if (isReserveActiveNow(reserve, now)) {
                occupied.addAll(Mapper.getListOfStrings(reserve, "tableIds"));
            }
        }

        return r.getTotalTables() - occupied.size();
    }

    private int calculateFreeTablesRkeeper(Restaurant r) {
        String authToken = r.getAuthData();
        if (authToken == null) {
            throw new AuthenticationException("Для ресторана не указан authToken (R-Keeper)");
        }

        long objectId = Long.parseLong(r.getExternalId());

        Map<String, Object> tableResp = rkeeperClient.getTableList(objectId, authToken);
        Map<String, Object> orderResp = rkeeperClient.getOrderList(objectId, authToken);

        List<Map<String, Object>> tables = Mapper.getListOfMaps(
                Mapper.getMap(tableResp, "taskResponse"), "tables");

        int totalTables = !tables.isEmpty() ? tables.size() : r.getTotalTables();

        List<Map<String, Object>> orders = Mapper.getListOfMaps(
                Mapper.getMap(orderResp, "taskResponse"), "orders");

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
            LocalDateTime reserveStart = Mapper.parseFlexibleDateTime(createTimeStr);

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
}