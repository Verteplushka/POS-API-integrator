package edu.itmo.posintegrator.dto;

import edu.itmo.posintegrator.entity.PosType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantCreateRequest {

    private String externalId;
    private PosType posType;
    private Integer totalTables;

    // для iiko
    private String apiLogin;
    // для r-keeper
    private String authToken;
}