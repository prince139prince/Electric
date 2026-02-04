package com.homepro.api.controllers;

import com.homepro.api.dtos.*;
import com.homepro.api.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
public class ServiceController {
    
    private final ServiceCatalogService serviceCatalogService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceCategoryResponse>>> getServices(
            @RequestParam String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng) {
        
        List<ServiceCategoryResponse> services = serviceCatalogService.getAvailableServices(city, lat, lng);
        return ResponseEntity.ok(ApiResponse.success(services));
    }
    
    @GetMapping("/{serviceId}")
    public ResponseEntity<ApiResponse<ServiceDetailsResponse>> getServiceDetails(
            @PathVariable String serviceId) {
        
        ServiceDetailsResponse service = serviceCatalogService.getServiceDetails(serviceId);
        return ResponseEntity.ok(ApiResponse.success(service));
    }
    
    @GetMapping("/{serviceId}/sub-services")
    public ResponseEntity<ApiResponse<List<SubServiceResponse>>> getSubServices(
            @PathVariable String serviceId) {
        
        List<SubServiceResponse> subServices = serviceCatalogService.getSubServices(serviceId);
        return ResponseEntity.ok(ApiResponse.success(subServices));
    }
    
    @GetMapping("/cities")
    public ResponseEntity<ApiResponse<List<CityResponse>>> getSupportedCities() {
        List<CityResponse> cities = serviceCatalogService.getSupportedCities();
        return ResponseEntity.ok(ApiResponse.success(cities));
    }
    
    @GetMapping("/banners")
    public ResponseEntity<ApiResponse<List<BannerResponse>>> getActiveBanners(
            @RequestParam String city) {
        
        List<BannerResponse> banners = serviceCatalogService.getActiveBanners(city);
        return ResponseEntity.ok(ApiResponse.success(banners));
    }
}