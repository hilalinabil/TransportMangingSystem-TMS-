package com.example.tms.tmsCore.mapper;

import com.example.tms.tmsCore.dto.TransportRequestCreateRequest;
import com.example.tms.tmsCore.dto.TransportRequestDto;
import com.example.tms.tmsCore.transportRequest.TransportRequest;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;

public class TransportRequestMapper {

    public static TransportRequest toEntity(TransportRequestCreateRequest request, Long resolvedClientId) {
        if (request == null) return null;
        return TransportRequest.builder()
                .clientId(resolvedClientId)
                .requestType(request.getRequestType())
                .cargoDescription(request.getCargoDescription())
                .cargoWeight(request.getCargoWeight())
                .pickupLocation(request.getPickupLocation())
                .deliveryLocation(request.getDeliveryLocation())
                .requestedDate(request.getRequestedDate())
                .estimatedDistance(request.getEstimatedDistance())
                .status(TransportRequestStatus.PENDING)
                .build();
    }

    public static TransportRequestDto toDto(TransportRequest request, String clientName) {
        if (request == null) return null;
        return TransportRequestDto.builder()
                .id(request.getId())
                .clientId(request.getClientId())
                .clientName(clientName)
                .requestType(request.getRequestType())
                .cargoDescription(request.getCargoDescription())
                .cargoWeight(request.getCargoWeight())
                .pickupLocation(request.getPickupLocation())
                .deliveryLocation(request.getDeliveryLocation())
                .requestedDate(request.getRequestedDate())
                .estimatedDistance(request.getEstimatedDistance())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .createdBy(request.getCreatedBy())
                .updatedBy(request.getUpdatedBy())
                .build();
    }
}
