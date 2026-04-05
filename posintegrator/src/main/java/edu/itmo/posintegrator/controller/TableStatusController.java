package edu.itmo.posintegrator.controller;

import edu.itmo.posintegrator.service.TableStatusService;
import edu.itmo.posintegrator.dto.RestaurantCreateRequest;
import edu.itmo.posintegrator.entity.Restaurant;
import edu.itmo.posintegrator.exception.RestaurantAlreadyExistsException;
import edu.itmo.posintegrator.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TableStatusController {

    private final TableStatusService service;
    private final RestaurantRepository repository;

    @PostMapping("/restaurants")
    @ResponseStatus(HttpStatus.CREATED)
    public Restaurant addRestaurant(@RequestBody RestaurantCreateRequest request) {

        validateRequest(request);

        Restaurant restaurant = new Restaurant();
        restaurant.setExternalId(request.getExternalId());
        restaurant.setPosType(request.getPosType());
        restaurant.setTotalTables(request.getTotalTables());

        if (request.getApiLogin() != null) {
            restaurant.setAuthData(request.getApiLogin());
        } else {
            restaurant.setAuthData(request.getAuthToken());
        }

        try {
            return repository.save(restaurant);
        } catch (DataIntegrityViolationException e) {
            throw new RestaurantAlreadyExistsException(request.getExternalId());
        }
    }

    @GetMapping("/restaurants/{id}/status")
    public Map<String, Object> status(@PathVariable Long id) {
        return service.getFreeTables(id);
    }

    private void validateRequest(RestaurantCreateRequest req) {
        if (req.getExternalId() == null || req.getExternalId().trim().isEmpty()) {
            throw new IllegalArgumentException("Поле externalId обязательно");
        }
        if (req.getPosType() == null) {
            throw new IllegalArgumentException("Поле posType обязательно (IIKO или RKEEPER)");
        }
        if (req.getTotalTables() == null || req.getTotalTables() < 1) {
            throw new IllegalArgumentException("totalTables должен быть больше 0");
        }
    }
}