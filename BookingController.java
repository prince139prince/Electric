package com.homepro.api.controllers;

import com.homepro.api.dtos.*;
import com.homepro.api.models.*;
import com.homepro.api.services.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class BookingController {
    
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    
    @PostMapping("/calculate-price")
    @Operation(summary = "Calculate service price")
    public ResponseEntity<ApiResponse<PriceCalculationResponse>> calculatePrice(
            @Valid @RequestBody PriceCalculationRequest request,
            @AuthenticationPrincipal User user) {
        
        PriceCalculationResponse price = bookingService.calculatePrice(request);
        auditService.log(user.getId(), "PRICE_CALCULATION", 
            String.format("Service: %s, City: %s", request.getServiceId(), request.getCity()));
        
        return ResponseEntity.ok(ApiResponse.success(price));
    }
    
    @PostMapping("/check-availability")
    @Operation(summary = "Check slot availability")
    public ResponseEntity<ApiResponse<SlotAvailabilityResponse>> checkAvailability(
            @Valid @RequestBody SlotAvailabilityRequest request) {
        
        SlotAvailabilityResponse availability = bookingService.checkAvailability(request);
        return ResponseEntity.ok(ApiResponse.success(availability));
    }
    
    @PostMapping
    @Operation(summary = "Create new booking")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @AuthenticationPrincipal User user) {
        
        BookingResponse booking = bookingService.createBooking(request, user);
        notificationService.sendBookingConfirmation(booking);
        auditService.log(user.getId(), "BOOKING_CREATED", 
            String.format("Booking ID: %s", booking.getBookingId()));
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(booking));
    }
    
    @GetMapping("/{bookingId}")
    @Operation(summary = "Get booking details")
    public ResponseEntity<ApiResponse<BookingDetailsResponse>> getBooking(
            @PathVariable String bookingId,
            @AuthenticationPrincipal User user) {
        
        BookingDetailsResponse booking = bookingService.getBookingDetails(bookingId, user);
        return ResponseEntity.ok(ApiResponse.success(booking));
    }
    
    @GetMapping
    @Operation(summary = "Get user bookings")
    public ResponseEntity<ApiResponse<Page<BookingSummaryResponse>>> getUserBookings(
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @AuthenticationPrincipal User user) {
        
        Pageable pageable = Pageable.ofSize(size != null ? size : 20)
            .withPage(page != null ? page : 0);
        
        Page<BookingSummaryResponse> bookings = bookingService.getUserBookings(user, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }
    
    @PostMapping("/{bookingId}/cancel")
    @Operation(summary = "Cancel booking")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable String bookingId,
            @AuthenticationPrincipal User user) {
        
        BookingResponse booking = bookingService.cancelBooking(bookingId, user);
        notificationService.sendBookingCancelled(booking);
        auditService.log(user.getId(), "BOOKING_CANCELLED", 
            String.format("Booking ID: %s", bookingId));
        
        return ResponseEntity.ok(ApiResponse.success(booking));
    }
    
    @PostMapping("/{bookingId}/reschedule")
    @Operation(summary = "Reschedule booking")
    public ResponseEntity<ApiResponse<BookingResponse>> rescheduleBooking(
            @PathVariable String bookingId,
            @Valid @RequestBody RescheduleRequest request,
            @AuthenticationPrincipal User user) {
        
        BookingResponse booking = bookingService.rescheduleBooking(bookingId, request, user);
        notificationService.sendBookingRescheduled(booking);
        auditService.log(user.getId(), "BOOKING_RESCHEDULED", 
            String.format("Booking ID: %s", bookingId));
        
        return ResponseEntity.ok(ApiResponse.success(booking));
    }
    
    @PostMapping("/{bookingId}/start")
    @Operation(summary = "Start service (OTP verified)")
    public ResponseEntity<ApiResponse<Void>> startService(
            @PathVariable String bookingId,
            @Valid @RequestBody OTPVerificationRequest request,
            @AuthenticationPrincipal User user) {
        
        bookingService.startService(bookingId, request, user);
        auditService.log(user.getId(), "SERVICE_STARTED", 
            String.format("Booking ID: %s", bookingId));
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }
    
    @PostMapping("/{bookingId}/complete")
    @Operation(summary = "Complete service (OTP verified)")
    public ResponseEntity<ApiResponse<BookingResponse>> completeService(
            @PathVariable String bookingId,
            @Valid @RequestBody ServiceCompletionRequest request,
            @AuthenticationPrincipal User user) {
        
        BookingResponse booking = bookingService.completeService(bookingId, request, user);
        paymentService.generateInvoice(booking);
        notificationService.sendServiceCompleted(booking);
        auditService.log(user.getId(), "SERVICE_COMPLETED", 
            String.format("Booking ID: %s", bookingId));
        
        return ResponseEntity.ok(ApiResponse.success(booking));
    }
    
    @GetMapping("/{bookingId}/track")
    @Operation(summary = "Track booking status")
    public ResponseEntity<ApiResponse<TrackingResponse>> trackBooking(
            @PathVariable String bookingId,
            @AuthenticationPrincipal User user) {
        
        TrackingResponse tracking = bookingService.trackBooking(bookingId, user);
        return ResponseEntity.ok(ApiResponse.success(tracking));
    }
    
    @PostMapping("/{bookingId}/rate")
    @Operation(summary = "Rate completed service")
    public ResponseEntity<ApiResponse<Void>> rateService(
            @PathVariable String bookingId,
            @Valid @RequestBody RatingRequest request,
            @AuthenticationPrincipal User user) {
        
        bookingService.rateService(bookingId, request, user);
        auditService.log(user.getId(), "SERVICE_RATED", 
            String.format("Booking ID: %s, Rating: %s", bookingId, request.getRating()));
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}