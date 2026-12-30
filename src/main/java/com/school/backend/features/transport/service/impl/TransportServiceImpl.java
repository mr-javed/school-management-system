package com.school.backend.features.transport.service.impl;

import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.transport.dto.TransportDtos.AllocationRequest;
import com.school.backend.features.transport.dto.TransportDtos.RouteRequest;
import com.school.backend.features.transport.dto.TransportDtos.StopRequest;
import com.school.backend.features.transport.dto.TransportDtos.VehicleRequest;
import com.school.backend.features.transport.entity.RouteStop;
import com.school.backend.features.transport.entity.StudentTransportAllocation;
import com.school.backend.features.transport.entity.TransportRoute;
import com.school.backend.features.transport.entity.Vehicle;
import com.school.backend.features.transport.repository.StudentTransportRepository;
import com.school.backend.features.transport.repository.TransportRouteRepository;
import com.school.backend.features.transport.repository.VehicleRepository;
import com.school.backend.features.transport.service.TransportService;
import jakarta.persistence.EntityManager;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransportServiceImpl implements TransportService {

    private final VehicleRepository vehicleRepository;
    private final TransportRouteRepository routeRepository;
    private final StudentTransportRepository allocationRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<Vehicle> listVehicles() {
        return vehicleRepository.findAll();
    }

    @Override
    @Transactional
    public Vehicle createVehicle(VehicleRequest req) {
        if (vehicleRepository.existsByVehicleNumberIgnoreCase(req.getVehicleNumber().trim())) {
            throw new DuplicateResourceException("Vehicle already exists: " + req.getVehicleNumber());
        }
        return vehicleRepository.save(Vehicle.builder()
                .vehicleNumber(req.getVehicleNumber().trim().toUpperCase())
                .model(req.getModel())
                .capacity(req.getCapacity() != null ? req.getCapacity() : 40)
                .driverName(req.getDriverName())
                .driverPhone(req.getDriverPhone())
                .conductorName(req.getConductorName())
                .active(req.getActive() == null || req.getActive())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransportRoute> listRoutes() {
        return routeRepository.findAll();
    }

    @Override
    @Transactional
    public TransportRoute createRoute(RouteRequest req) {
        if (routeRepository.existsByCodeIgnoreCase(req.getCode().trim())) {
            throw new DuplicateResourceException("Route code already exists: " + req.getCode());
        }
        return routeRepository.save(TransportRoute.builder()
                .name(req.getName().trim())
                .code(req.getCode().trim().toUpperCase())
                .vehicleId(req.getVehicleId())
                .startPoint(req.getStartPoint())
                .endPoint(req.getEndPoint())
                .monthlyFee(req.getMonthlyFee())
                .active(req.getActive() == null || req.getActive())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RouteStop> listStops(Long routeId) {
        findRoute(routeId);
        return entityManager
                .createQuery(
                        "SELECT s FROM RouteStop s WHERE s.route.id = :rid ORDER BY s.stopOrder ASC",
                        RouteStop.class)
                .setParameter("rid", routeId)
                .getResultList();
    }

    @Override
    @Transactional
    public RouteStop addStop(Long routeId, StopRequest req) {
        TransportRoute route = findRoute(routeId);
        RouteStop stop = RouteStop.builder()
                .route(route)
                .stopName(req.getStopName().trim())
                .stopOrder(req.getStopOrder() != null ? req.getStopOrder() : 1)
                .pickupTime(req.getPickupTime())
                .dropTime(req.getDropTime())
                .stopFee(req.getStopFee())
                .build();
        entityManager.persist(stop);
        return stop;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentTransportAllocation> listAllocations(Long routeId) {
        return routeId != null
                ? allocationRepository.findByRouteId(routeId)
                : allocationRepository.findAll();
    }

    @Override
    @Transactional
    public StudentTransportAllocation allocateStudent(AllocationRequest req) {
        findRoute(req.getRouteId());
        StudentTransportAllocation alloc = allocationRepository
                .findByStudentId(req.getStudentId())
                .orElseGet(() -> StudentTransportAllocation.builder()
                        .studentId(req.getStudentId())
                        .build());
        alloc.setStudentName(req.getStudentName());
        alloc.setRouteId(req.getRouteId());
        alloc.setStopId(req.getStopId());
        alloc.setStopName(req.getStopName());
        alloc.setActive(req.getActive() == null || req.getActive());
        return allocationRepository.save(alloc);
    }

    private TransportRoute findRoute(Long id) {
        return routeRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found: " + id));
    }
}