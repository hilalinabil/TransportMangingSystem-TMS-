package com.example.tms.tmsCore.transportRequest;

import com.example.tms.tmsCore.shared.entity.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
    name = "transport_requests",
    indexes = {
        @Index(name = "idx_req_client", columnList = "client_id"),
        @Index(name = "idx_req_status", columnList = "status")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportRequest extends AbstractAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "request_type", nullable = false)
    private String requestType;

    @Column(name = "cargo_description", nullable = false, length = 500)
    private String cargoDescription;

    @Column(name = "cargo_weight", nullable = false)
    private Double cargoWeight;

    @Column(name = "pickup_location", nullable = false)
    private String pickupLocation;

    @Column(name = "delivery_location", nullable = false)
    private String deliveryLocation;

    @Column(name = "requested_date", nullable = false)
    private LocalDate requestedDate;

    @Column(name = "estimated_distance", nullable = false)
    private Double estimatedDistance;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TransportRequestStatus status;
}
