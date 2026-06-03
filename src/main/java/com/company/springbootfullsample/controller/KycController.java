package com.company.springbootfullsample.controller;

import com.company.springbootfullsample.dto.kyc.KycResponseDto;
import com.company.springbootfullsample.dto.response.ApiResponse;
import com.company.springbootfullsample.model.enums.KycLevel;
import com.company.springbootfullsample.security.model.SecurityUser;
import com.company.springbootfullsample.service.KycService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
@Tag(name = "KYC Verification", description = "Know Your Customer document submission and review")
@SecurityRequirement(name = "bearerAuth")
public class KycController {

    private final KycService kycService;

    @Operation(summary = "Submit KYC documents for the current user")
    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<KycResponseDto>> submitKyc(
            @RequestParam(required = false) String nationalIdImagePath,
            @RequestParam(required = false) String selfieImagePath,
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser currentUser,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var kyc = kycService.submitKyc(currentUser.getId(), nationalIdImagePath, selfieImagePath);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                kyc,
                "KYC submitted successfully",
                HttpStatus.CREATED.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get KYC status for the current user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<KycResponseDto>> getMyKyc(
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser currentUser,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var kyc = kycService.getKycByUserId(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(
                kyc,
                "KYC retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get KYC status for a specific user (Admin only)")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<KycResponseDto>> getKycByUserId(
            @PathVariable Long userId,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var kyc = kycService.getKycByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(
                kyc,
                "KYC retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get all KYC submissions pending review (Admin only)")
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<KycResponseDto>>> getPendingReviews(
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var list = kycService.getPendingReviews();
        return ResponseEntity.ok(ApiResponse.success(
                list,
                "Pending KYC reviews retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Approve a KYC submission (Admin only)")
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<KycResponseDto>> approveKyc(
            @PathVariable Long id,
            @RequestParam KycLevel level,
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser currentUser,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var kyc = kycService.approveKyc(id, currentUser.getUsername(), level);
        return ResponseEntity.ok(ApiResponse.success(
                kyc,
                "KYC approved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Reject a KYC submission (Admin only)")
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<KycResponseDto>> rejectKyc(
            @PathVariable Long id,
            @RequestParam String reason,
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser currentUser,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var kyc = kycService.rejectKyc(id, currentUser.getUsername(), reason);
        return ResponseEntity.ok(ApiResponse.success(
                kyc,
                "KYC rejected",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }
}
