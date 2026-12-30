package com.school.backend.features.transport.service;

import com.school.backend.features.transport.dto.TransportDtos.AllocationRequest;
import com.school.backend.features.transport.dto.TransportDtos.RouteRequest;
import com.school.backend.features.transport.dto.TransportDtos.StopRequest;
import com.school.backend.features.transport.dto.TransportDtos.VehicleRequest;
import com.school.backend.features.transport.entity.RouteStop;
import com.school.backend.features.transport.entity.StudentTransportAllocation;
import com.school.backend.features.transport.entity.TransportRoute;
import com.school.backend.features.transport.entity.Vehicle;
import java.util.List;

public interface TransportService {

    List<Vehicle> listVehicles();

    Vehicle createVehicle(VehicleRequest req);

    List<TransportRoute> listRoutes();

    TransportRoute createRoute(RouteRequest req);

    List<RouteStop> listStops(Long routeId);

    RouteStop addStop(Long routeId, StopRequest req);

    List<StudentTransportAllocation> listAllocations(Long routeId);

    StudentTransportAllocation allocateStudent(AllocationRequest req);
}