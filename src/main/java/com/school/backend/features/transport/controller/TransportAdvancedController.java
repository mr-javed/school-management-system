package com.school.backend.features.transport.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.notification.entity.Notification;
import com.school.backend.features.notification.entity.NotificationChannel;
import com.school.backend.features.notification.repository.NotificationRepository;
import com.school.backend.features.transport.entity.VehicleDocument;
import com.school.backend.features.transport.entity.VehicleGpsLocation;
import com.school.backend.features.transport.entity.VehicleMaintenance;
import com.school.backend.features.transport.repository.VehicleDocumentRepository;
import com.school.backend.features.transport.repository.VehicleGpsLocationRepository;
import com.school.backend.features.transport.repository.VehicleMaintenanceRepository;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transport")
@RequiredArgsConstructor
public class TransportAdvancedController {

    private final VehicleGpsLocationRepository gpsRepository;
    private final VehicleMaintenanceRepository maintenanceRepository;
    private final VehicleDocumentRepository documentRepository;
    private final NotificationRepository notificationRepository;

    @PostMapping("/gps/ping")
    public ApiResponse<VehicleGpsLocation> recordGps(@Valid @RequestBody VehicleGpsLocation ping) {
        ping.setRecordedAt(Instant.now());
        return ApiResponse.ok("GPS updated", gpsRepository.save(ping));
    }

    @GetMapping("/vehicles/{vehicleId}/gps/latest")
    public ApiResponse<VehicleGpsLocation> latestGps(@PathVariable Long vehicleId) {
        VehicleGpsLocation loc = gpsRepository.findTopByVehicleIdOrderByRecordedAtDesc(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("No GPS data for vehicle: " + vehicleId));
        return ApiResponse.ok(loc);
    }

    @PostMapping("/maintenance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','STAFF')")
    public ApiResponse<VehicleMaintenance> addMaintenance(@Valid @RequestBody VehicleMaintenance log) {
        return ApiResponse.ok("Maintenance recorded", maintenanceRepository.save(log));
    }

    @GetMapping("/vehicles/{vehicleId}/maintenance")
    public ApiResponse<List<VehicleMaintenance>> listMaintenance(@PathVariable Long vehicleId) {
        return ApiResponse.ok(maintenanceRepository.findByVehicleIdOrderByServiceDateDesc(vehicleId));
    }

    @PostMapping("/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','STAFF')")
    public ApiResponse<VehicleDocument> addDocument(@Valid @RequestBody VehicleDocument doc) {
        return ApiResponse.ok("Vehicle document saved", documentRepository.save(doc));
    }

    @GetMapping("/vehicles/{vehicleId}/documents")
    public ApiResponse<List<VehicleDocument>> listDocuments(@PathVariable Long vehicleId) {
        return ApiResponse.ok(documentRepository.findByVehicleIdOrderByExpiryDateAsc(vehicleId));
    }

    @Data
    public static class PickupDropAlertRequest {
        private Long parentUserId;
        private Long studentId;
        private String studentName;
        private String eventType; // PICKED_UP or DROPPED_OFF
        private String stopName;
    }

    @PostMapping("/alerts/pickup-drop")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','STAFF','TEACHER')")
    public ApiResponse<Map<String, Object>> sendPickupDropAlert(@RequestBody PickupDropAlertRequest req) {
        String event = req.getEventType() != null && !req.getEventType().isBlank()
                ? req.getEventType().trim().toUpperCase()
                : "UPDATED";
        String studentName = req.getStudentName() != null && !req.getStudentName().isBlank()
                ? req.getStudentName().trim()
                : "Student #" + req.getStudentId();
        String stopName = req.getStopName() != null && !req.getStopName().isBlank()
                ? req.getStopName().trim()
                : "designated stop";

        String title = "Transport Alert: " + event;
        String msg = studentName + " was " + event.toLowerCase().replace('_', ' ')
                + " at " + stopName + ".";

        notificationRepository.save(Notification.builder()
                .recipientUserId(req.getParentUserId())
                .title(title)
                .message(msg)
                .channel(NotificationChannel.IN_APP)
                .readFlag(false)
                .build());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("studentId", req.getStudentId());
        data.put("event", event);
        return ApiResponse.ok("Parent alert queued", data);
    }
}
