package com.example.tms.tmsCore.service;

import com.example.tms.tmsCore.dto.MissionCreateRequest;
import com.example.tms.tmsCore.dto.MissionDto;
import com.example.tms.tmsCore.mission.MissionStatus;

import java.util.List;

public interface MissionService {
    MissionDto createMission(MissionCreateRequest request);
    MissionDto getMissionById(Long id, String username, boolean isClient, boolean isDriver);
    List<MissionDto> getAllMissions();
    List<MissionDto> getMyMissions(String username, boolean isClient);
    MissionDto updateMissionStatus(Long id, MissionStatus status, String username, boolean isDriver);
    MissionDto cancelMission(Long id);
}
