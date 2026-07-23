package com.example.tms.tmsCore.service;

import com.example.tms.tmsCore.dto.VehicleDto;
import com.example.tms.tmsCore.dto.VehicleRequest;

import java.util.List;

public interface VehicleService {
    VehicleDto createVehicle(VehicleRequest request);
    VehicleDto updateVehicle(Long id, VehicleRequest request);
    VehicleDto getVehicleById(Long id);
    List<VehicleDto> getAllVehicles();
    void deleteVehicle(Long id);
}
