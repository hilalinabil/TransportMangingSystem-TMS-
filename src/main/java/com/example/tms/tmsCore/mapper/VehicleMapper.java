package com.example.tms.tmsCore.mapper;

import com.example.tms.tmsCore.dto.VehicleDto;
import com.example.tms.tmsCore.dto.VehicleRequest;
import com.example.tms.tmsCore.vehicle.Vehicle;

public class VehicleMapper {

    public static Vehicle toEntity(VehicleRequest request) {
        if (request == null) return null;
        return Vehicle.builder()
                .registrationNumber(request.getRegistrationNumber())
                .brand(request.getBrand())
                .model(request.getModel())
                .manufactureYear(request.getManufactureYear())
                .vehicleType(request.getVehicleType())
                .fuelType(request.getFuelType())
                .payloadCapacity(request.getPayloadCapacity())
                .currentMileage(request.getCurrentMileage())
                .status(request.getStatus())
                .build();
    }

    public static VehicleDto toDto(Vehicle vehicle) {
        if (vehicle == null) return null;
        VehicleDto dto = VehicleDto.builder()
                .id(vehicle.getId())
                .registrationNumber(vehicle.getRegistrationNumber())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .manufactureYear(vehicle.getManufactureYear())
                .vehicleType(vehicle.getVehicleType())
                .fuelType(vehicle.getFuelType())
                .payloadCapacity(vehicle.getPayloadCapacity())
                .currentMileage(vehicle.getCurrentMileage())
                .status(vehicle.getStatus())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .createdBy(vehicle.getCreatedBy())
                .updatedBy(vehicle.getUpdatedBy())
                .build();
        return dto;
    }

    public static void updateEntity(VehicleRequest request, Vehicle vehicle) {
        if (request == null || vehicle == null) return;
        vehicle.setRegistrationNumber(request.getRegistrationNumber());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setManufactureYear(request.getManufactureYear());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setFuelType(request.getFuelType());
        vehicle.setPayloadCapacity(request.getPayloadCapacity());
        vehicle.setCurrentMileage(request.getCurrentMileage());
        vehicle.setStatus(request.getStatus());
    }
}
