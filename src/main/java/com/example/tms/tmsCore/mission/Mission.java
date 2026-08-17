package com.example.tms.tmsCore.mission;

import com.example.tms.tmsCore.shared.entity.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "missions",
    indexes = {
        @Index(name = "idx_msn_tr_request", columnList = "transport_request_id", unique = true),
        @Index(name = "idx_msn_vehicle", columnList = "vehicle_id"),
        @Index(name = "idx_msn_driver", columnList = "driver_profile_id"),
        @Index(name = "idx_msn_client", columnList = "client_id"),
        @Index(name = "idx_msn_status", columnList = "status")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mission extends AbstractAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transport_request_id", nullable = false, unique = true)
    private Long transportRequestId;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "driver_profile_id", nullable = false)
    private Long driverProfileId;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "departure_location", nullable = false)
    private String departureLocation;

    @Column(name = "destination_location", nullable = false)
    private String destinationLocation;

    @Column(name = "planned_start_date", nullable = false)
    private LocalDateTime plannedStartDate;

    @Column(name = "planned_end_date", nullable = false)
    private LocalDateTime plannedEndDate;

    @Column(name = "actual_start_date")
    private LocalDateTime actualStartDate;

    @Column(name = "actual_end_date")
    private LocalDateTime actualEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MissionStatus status;
}
