package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportRequestDto {
    private Long id;
    private Long clientId;
    private String clientName; // Resolved via AuthServiceFacade
    private String requestType;
    private String cargoDescription;
    private Double cargoWeight;
    private String pickupLocation;
    private String deliveryLocation;
    private LocalDate requestedDate;
    private Double estimatedDistance;
    private TransportRequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
