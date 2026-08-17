package com.example.tms.tmsCore.repository;

import com.example.tms.tmsCore.mission.Mission;
import com.example.tms.tmsCore.mission.MissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MissionRepository extends JpaRepository<Mission, Long> {
    List<Mission> findByDriverProfileId(Long driverProfileId);
    List<Mission> findByClientId(Long clientId);
    boolean existsByTransportRequestId(Long transportRequestId);
    long countByStatus(MissionStatus status);
    List<Mission> findByVehicleIdAndStatusIn(Long vehicleId, List<MissionStatus> statuses);
}
