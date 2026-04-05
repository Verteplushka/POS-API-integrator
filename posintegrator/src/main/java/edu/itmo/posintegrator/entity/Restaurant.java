package edu.itmo.posintegrator.entity;

// Restaurant.java

import edu.itmo.posintegrator.util.EncryptionConverter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "restaurants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Enumerated(EnumType.STRING)
    @Column(name = "pos_type", nullable = false)
    private PosType posType;

    @Column(name = "total_tables", nullable = false)
    private Integer totalTables;

    @Column(name = "auth_data")
    @Convert(converter = EncryptionConverter.class)
    private String authData;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
