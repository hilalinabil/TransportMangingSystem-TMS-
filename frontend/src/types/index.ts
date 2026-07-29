export type Role = 
  | 'SUPER_ADMIN' 
  | 'ADMIN' 
  | 'FLEET_MANAGER' 
  | 'OPERATIONS_MANAGER' 
  | 'DRIVER' 
  | 'MECHANIC' 
  | 'CLIENT';

export interface User {
  id: number;
  username: string; // matricule or email
  email: string;
  name: string;
  role: Role;
  token?: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
  role: Role;
  name: string;
}

export interface StaffUserDto {
  id: number;
  matricule: string;
  firstName: string;
  lastName: string;
  email: string;
  role: Role;
  createdById?: number;
  enabled: boolean;
  createdAt: string;
  lastLoginAt?: string;
}

export interface ClientUserDto {
  id: number;
  companyName: string;
  responsibleFirstName: string;
  responsibleLastName: string;
  email: string;
  enabled: boolean;
  createdAt: string;
  lastLoginAt?: string;
}

export type VehicleStatus = 'AVAILABLE' | 'IN_MISSION' | 'MAINTENANCE' | 'OUT_OF_SERVICE';

export interface VehicleDto {
  id: number;
  registrationNumber: string;
  brand: string;
  model: string;
  payloadCapacity: number;
  currentMileage: number;
  vehicleType: string;
  fuelType: string;
  manufactureYear: number;
  status: VehicleStatus;
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
  updatedBy?: string;
}

export interface VehicleRequest {
  registrationNumber: string;
  brand: string;
  model: string;
  payloadCapacity: number;
  currentMileage: number;
  vehicleType: string;
  fuelType: string;
  manufactureYear: number;
  status: VehicleStatus;
}

export type DriverAvailabilityStatus = 'AVAILABLE' | 'ASSIGNED' | 'ON_MISSION' | 'SUSPENDED' | 'ON_LEAVE' | 'INACTIVE';

export interface DriverProfileDto {
  id: number;
  staffUserId: number;
  matricule: string;
  driverName?: string;
  fullName?: string;
  email: string;
  licenseNumber: string;
  licenseCategory: string;
  licenseExpirationDate: string;
  availabilityStatus: DriverAvailabilityStatus;
  hireDate: string;
  emergencyContact: string;
  notes: string;
  createdAt: string;
  updatedAt: string;
}

export interface DriverProfileRequest {
  licenseNumber: string;
  licenseCategory: string;
  licenseExpirationDate: string;
  availabilityStatus: DriverAvailabilityStatus;
  hireDate: string;
  emergencyContact: string;
  notes?: string;
}

export interface ClientDto {
  id: number;
  companyName: string;
  responsibleFirstName: string;
  responsibleLastName: string;
  email: string;
  enabled: boolean;
  createdAt: string;
}

export type TransportRequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED' | 'COMPLETED';

export interface TransportRequestDto {
  id: number;
  clientId: number;
  clientName: string;
  requestType: string;
  cargoDescription: string;
  cargoWeight: number;
  pickupLocation: string;
  deliveryLocation: string;
  requestedDate: string;
  estimatedDistance: number;
  status: TransportRequestStatus;
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
  updatedBy?: string;
}

export interface TransportRequestCreateRequest {
  requestType: string;
  cargoDescription: string;
  cargoWeight: number;
  pickupLocation: string;
  deliveryLocation: string;
  requestedDate: string;
  estimatedDistance: number;
  clientId?: number;
}

export type MissionStatus = 'PLANNED' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface MissionDto {
  id: number;
  transportRequestId: number;
  vehicleId: number;
  vehicleRegistration: string;
  driverProfileId: number;
  driverName: string;
  clientId: number;
  clientName: string;
  departureLocation: string;
  destinationLocation: string;
  plannedStartDate: string;
  plannedEndDate: string;
  actualStartDate?: string | null;
  actualEndDate?: string | null;
  status: MissionStatus;
  createdAt: string;
  updatedAt: string;
}

export interface MissionCreateRequest {
  transportRequestId: number;
  vehicleId: number;
  driverProfileId: number;
  plannedStartDate: string;
  plannedEndDate: string;
}

export type MaintenanceStatus = 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
export type MaintenanceType = 'ROUTINE' | 'REPAIR' | 'INSPECTION';

export interface MaintenanceRecordDto {
  id: number;
  vehicleId: number;
  vehicleRegistration: string;
  maintenanceType: MaintenanceType;
  description: string;
  cost: number;
  maintenanceDate: string;
  nextMaintenanceDate?: string | null;
  status: MaintenanceStatus;
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
  updatedBy?: string;
}

export interface MaintenanceRecordRequest {
  vehicleId: number;
  maintenanceType: MaintenanceType;
  description: string;
  cost: number;
  maintenanceDate: string;
  nextMaintenanceDate?: string;
  status: MaintenanceStatus;
}

export interface DashboardMetricsDto {
  availableVehicles: number;
  vehiclesInMission: number;
  vehiclesUnderMaintenance: number;
  totalVehicles: number;
  availableDrivers: number;
  assignedDrivers: number;
  driversOnLeave: number;
  totalDrivers: number;
  pendingTransportRequests: number;
  approvedTransportRequests: number;
  completedTransportRequests: number;
  totalTransportRequests: number;
  plannedMissions: number;
  activeMissions: number;
  completedMissions: number;
  cancelledMissions: number;
  totalMissions: number;
}

export interface AuditLogDto {
  id: number;
  actorUsername: string;
  actorRole: string;
  action: string;
  module: string;
  details: string;
  timestamp: string;
}
