package edu.itmo.posintegrator.controller;

import edu.itmo.posintegrator.TableStatusService;
import edu.itmo.posintegrator.entity.Restaurant;
import edu.itmo.posintegrator.exception.RestaurantAlreadyExistsException;
import edu.itmo.posintegrator.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TableStatusController {

    private final TableStatusService service;
    private final RestaurantRepository repository;

    @PostMapping("/restaurants")
    public Restaurant addRestaurant(@RequestBody Restaurant restaurant) {
        try {
            return repository.save(restaurant);
        } catch (DataIntegrityViolationException e) {
            throw new RestaurantAlreadyExistsException(restaurant.getExternalId());
        }
    }

    @GetMapping("/restaurants/{id}/status")
    public Map<String, Object> status(@PathVariable Long id) {
        return service.getFreeTables(id);
    }
}