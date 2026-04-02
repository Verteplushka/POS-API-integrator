package edu.itmo.posintegrator.exception;

public class RestaurantNotFoundException extends PosIntegrationException {
    public RestaurantNotFoundException(Long id) {
        super("Ресторан с id " + id + " не найден");
    }
}
