package com.example.tms.tmsCore.service.impl;

import com.example.tms.authService.facade.AuthServiceFacade;
import com.example.tms.authService.service.AuditLogService;
import com.example.tms.tmsCore.dto.TransportRequestCreateRequest;
import com.example.tms.tmsCore.dto.TransportRequestDto;
import com.example.tms.tmsCore.exception.BusinessRuleException;
import com.example.tms.tmsCore.exception.ResourceNotFoundException;
import com.example.tms.tmsCore.mapper.TransportRequestMapper;
import com.example.tms.tmsCore.repository.TransportRequestRepository;
import com.example.tms.tmsCore.service.TransportRequestService;
import com.example.tms.tmsCore.transportRequest.TransportRequest;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransportRequestServiceImpl implements TransportRequestService {

    private final TransportRequestRepository transportRequestRepository;
    private final AuthServiceFacade authServiceFacade;
    private final AuditLogService auditLogService;

    @Override
    @Transactional("tmsTransactionManager")
    public TransportRequestDto createTransportRequest(TransportRequestCreateRequest request, String username, boolean isClient) {
        log.info("Creating transport request for user: {}", username);

        Long clientId;
        if (isClient) {
            clientId = authServiceFacade.getClientIdByUsername(username);
            if (clientId == null) {
                throw new ResourceNotFoundException("Client account not found for email: " + username);
            }
        } else {
            clientId = request.getClientId();
            if (clientId == null) {
                throw new BusinessRuleException("Client ID is required when transport request is created by operations staff");
            }
            if (!authServiceFacade.clientExists(clientId)) {
                throw new BusinessRuleException("Client with ID " + clientId + " does not exist in the system");
            }
        }

        TransportRequest tr = TransportRequestMapper.toEntity(request, clientId);
        TransportRequest savedTr = transportRequestRepository.save(tr);
        String clientName = authServiceFacade.getClientName(savedTr.getClientId());

        auditLogService.logCurrentActor("CREATE_TRANSPORT_REQUEST", "REQUEST", 
                "Submitted transport request #" + savedTr.getId() + " for client: " + clientName + " (Cargo: " + savedTr.getCargoDescription() + ")");

        return TransportRequestMapper.toDto(savedTr, clientName);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public TransportRequestDto getTransportRequestById(Long id, String username, boolean isClient, String role) {
        TransportRequest tr = transportRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transport request not found with id: " + id));

        if (isClient) {
            Long clientId = authServiceFacade.getClientIdByUsername(username);
            if (clientId == null || !tr.getClientId().equals(clientId)) {
                throw new BusinessRuleException("You are not authorized to view this transport request");
            }
        }

        String clientName = authServiceFacade.getClientName(tr.getClientId());
        return TransportRequestMapper.toDto(tr, clientName);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<TransportRequestDto> getAllTransportRequests() {
        return transportRequestRepository.findAll().stream()
                .map(tr -> {
                    String clientName = authServiceFacade.getClientName(tr.getClientId());
                    return TransportRequestMapper.toDto(tr, clientName);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<TransportRequestDto> getMyTransportRequests(String clientEmail) {
        Long clientId = authServiceFacade.getClientIdByUsername(clientEmail);
        if (clientId == null) {
            throw new ResourceNotFoundException("Client account not found for email: " + clientEmail);
        }

        return transportRequestRepository.findByClientId(clientId).stream()
                .map(tr -> {
                    String clientName = authServiceFacade.getClientName(tr.getClientId());
                    return TransportRequestMapper.toDto(tr, clientName);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional("tmsTransactionManager")
    public TransportRequestDto updateStatus(Long id, TransportRequestStatus status) {
        log.info("Updating transport request id: {} status to: {}", id, status);

        TransportRequest tr = transportRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transport request not found with id: " + id));

        if (tr.getStatus() != TransportRequestStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING transport requests can be approved or rejected");
        }

        if (status != TransportRequestStatus.APPROVED && status != TransportRequestStatus.REJECTED) {
            throw new BusinessRuleException("Invalid status update target. Must be APPROVED or REJECTED");
        }

        tr.setStatus(status);
        TransportRequest updated = transportRequestRepository.save(tr);
        String clientName = authServiceFacade.getClientName(updated.getClientId());

        auditLogService.logCurrentActor("UPDATE_REQUEST_STATUS", "REQUEST", 
                "Updated status for transport request #" + updated.getId() + " to: " + status);

        return TransportRequestMapper.toDto(updated, clientName);
    }

    @Override
    @Transactional("tmsTransactionManager")
    public TransportRequestDto cancelTransportRequest(Long id, String clientEmail) {
        log.info("Client {} requested cancellation of transport request id: {}", clientEmail, id);

        Long clientId = authServiceFacade.getClientIdByUsername(clientEmail);
        if (clientId == null) {
            throw new ResourceNotFoundException("Client account not found for email: " + clientEmail);
        }

        TransportRequest tr = transportRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transport request not found with id: " + id));

        if (!tr.getClientId().equals(clientId)) {
            throw new BusinessRuleException("You are not authorized to cancel this transport request");
        }

        if (tr.getStatus() != TransportRequestStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING transport requests can be cancelled");
        }

        tr.setStatus(TransportRequestStatus.CANCELLED);
        TransportRequest updated = transportRequestRepository.save(tr);
        String clientName = authServiceFacade.getClientName(updated.getClientId());

        auditLogService.logCurrentActor("CANCEL_TRANSPORT_REQUEST", "REQUEST", 
                "Cancelled transport request #" + updated.getId());

        return TransportRequestMapper.toDto(updated, clientName);
    }
}
