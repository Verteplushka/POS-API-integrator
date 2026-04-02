package edu.itmo.posintegrator.exception;

public class RestaurantAlreadyExistsException extends PosIntegrationException {

    public RestaurantAlreadyExistsException(String externalId) {
        super("Ресторан с externalId = '" + externalId + "' уже существует");
    }
}