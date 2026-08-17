package com.example.tms.tmsCore.repository;

import com.example.tms.tmsCore.transportRequest.TransportRequest;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransportRequestRepository extends JpaRepository<TransportRequest, Long> {
    List<TransportRequest> findByClientId(Long clientId);
    long countByStatus(TransportRequestStatus status);
}
