package com.homepro.api.controllers;

import com.homepro.api.dtos.*;
import com.homepro.api.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/technicians")
@RequiredArgsConstructor
public class TechnicianController {
    
    private final TechnicianService technicianService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<TechnicianRegistrationResponse>> register(
            @RequestBody TechnicianRegistrationRequest request) {
        
        TechnicianRegistrationResponse response = technicianService.register(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TechnicianLoginResponse>> login(
            @RequestBody TechnicianLoginRequest request) {
        
        TechnicianLoginResponse response = technicianService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PostMapping("/location")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            @RequestBody LocationUpdateRequest request) {
        
        technicianService.updateLocation(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
    
    @PostMapping("/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @RequestBody StatusUpdateRequest request) {
        
        technicianService.updateStatus(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
    
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<Page<AvailableTechnicianResponse>>> getAvailableTechnicians(
            @RequestParam String serviceId,
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam Double radius,
            Pageable pageable) {
        
        Page<AvailableTechnicianResponse> technicians = 
            technicianService.findAvailableTechnicians(serviceId, lat, lng, radius, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(technicians));
    }
    
    @GetMapping("/{technicianId}/assignments")
    public ResponseEntity<ApiResponse<Page<AssignmentResponse>>> getAssignments(
            @PathVariable String technicianId,
            Pageable pageable) {
        
        Page<AssignmentResponse> assignments = 
            technicianService.getAssignments(technicianId, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(assignments));
    }
}