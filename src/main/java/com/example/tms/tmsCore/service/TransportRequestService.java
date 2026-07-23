package com.example.tms.tmsCore.service;

import com.example.tms.tmsCore.dto.TransportRequestCreateRequest;
import com.example.tms.tmsCore.dto.TransportRequestDto;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;

import java.util.List;

public interface TransportRequestService {
    TransportRequestDto createTransportRequest(TransportRequestCreateRequest request, String username, boolean isClient);
    TransportRequestDto getTransportRequestById(Long id, String username, boolean isClient, String role);
    List<TransportRequestDto> getAllTransportRequests();
    List<TransportRequestDto> getMyTransportRequests(String clientEmail);
    TransportRequestDto updateStatus(Long id, TransportRequestStatus status);
    TransportRequestDto cancelTransportRequest(Long id, String clientEmail);
}
