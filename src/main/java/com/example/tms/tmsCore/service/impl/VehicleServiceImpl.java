package com.example.tms.tmsCore.service.impl;

import com.example.tms.tmsCore.dto.VehicleDto;
import com.example.tms.tmsCore.dto.VehicleRequest;
import com.example.tms.tmsCore.exception.BusinessRuleException;
import com.example.tms.tmsCore.exception.ResourceNotFoundException;
import com.example.tms.tmsCore.mapper.VehicleMapper;
import com.example.tms.tmsCore.repository.VehicleRepository;
import com.example.tms.tmsCore.service.VehicleService;
import com.example.tms.tmsCore.vehicle.Vehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    @Override
    @Transactional("tmsTransactionManager")
    public VehicleDto createVehicle(VehicleRequest request) {
        log.info("Creating vehicle with registration: {}", request.getRegistrationNumber());

        if (vehicleRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new BusinessRuleException("Vehicle with registration number " + request.getRegistrationNumber() + " already exists");
        }

        Vehicle vehicle = VehicleMapper.toEntity(request);
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return VehicleMapper.toDto(savedVehicle);
    }

    @Override
    @Transactional("tmsTransactionManager")
    public VehicleDto updateVehicle(Long id, VehicleRequest request) {
        log.info("Updating vehicle id: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        if (vehicleRepository.existsByRegistrationNumberAndIdNot(request.getRegistrationNumber(), id)) {
            throw new BusinessRuleException("Another vehicle with registration number " + request.getRegistrationNumber() + " already exists");
        }

        VehicleMapper.updateEntity(request, vehicle);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return VehicleMapper.toDto(updatedVehicle);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public VehicleDto getVehicleById(Long id) {
        return vehicleRepository.findById(id)
                .map(VehicleMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<VehicleDto> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(VehicleMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional("tmsTransactionManager")
    public void deleteVehicle(Long id) {
        log.info("Deleting vehicle id: {}", id);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        
        // Check if vehicle is in mission
        if (vehicle.getStatus() == com.example.tms.tmsCore.vehicle.VehicleStatus.IN_MISSION) {
            throw new BusinessRuleException("Cannot delete vehicle that is currently in a mission");
        }
        
        vehicleRepository.delete(vehicle);
    }
}
