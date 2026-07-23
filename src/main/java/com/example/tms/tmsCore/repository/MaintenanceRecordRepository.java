package com.example.tms.tmsCore.repository;

import com.example.tms.tmsCore.maintenance.MaintenanceRecord;
import com.example.tms.tmsCore.maintenance.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {
    List<MaintenanceRecord> findByVehicleId(Long vehicleId);
    long countByStatus(MaintenanceStatus status);
}
