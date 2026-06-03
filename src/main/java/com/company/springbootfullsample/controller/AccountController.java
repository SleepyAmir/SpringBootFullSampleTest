package com.company.springbootfullsample.controller;

import com.company.springbootfullsample.dto.account.AccountCreateDto;
import com.company.springbootfullsample.dto.account.AccountResponseDto;
import com.company.springbootfullsample.dto.response.ApiResponse;
import com.company.springbootfullsample.security.model.SecurityUser;
import com.company.springbootfullsample.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management", description = "Bank account operations")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "Open a new bank account for the current user")
    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponseDto>> createAccount(
            @Valid @RequestBody AccountCreateDto createDto,
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser currentUser,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        log.info("📂 Opening account for user: {}", currentUser.getUsername());
        var account = accountService.createAccount(currentUser.getId(), createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                account,
                "Account created successfully",
                HttpStatus.CREATED.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get account by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @securityUserService.isCurrentUser(#id, authentication)")
    public ResponseEntity<ApiResponse<AccountResponseDto>> getAccountById(
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var account = accountService.getAccountById(id);
        return ResponseEntity.ok(ApiResponse.success(
                account,
                "Account retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get account by account number")
    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponseDto>> getAccountByNumber(
            @PathVariable String accountNumber,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var account = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(ApiResponse.success(
                account,
                "Account retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get all accounts of the current user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AccountResponseDto>>> getMyAccounts(
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser currentUser,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var accounts = accountService.getAccountsByUserId(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(
                accounts,
                "Accounts retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get all accounts of a specific user (Admin only)")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<AccountResponseDto>>> getAccountsByUserId(
            @PathVariable Long userId,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var accounts = accountService.getAccountsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(
                accounts,
                "Accounts retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Freeze an account (Admin only)")
    @PostMapping("/{id}/freeze")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<AccountResponseDto>> freezeAccount(
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var account = accountService.freezeAccount(id);
        return ResponseEntity.ok(ApiResponse.success(
                account,
                "Account frozen successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Activate a frozen account (Admin only)")
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<AccountResponseDto>> activateAccount(
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var account = accountService.activateAccount(id);
        return ResponseEntity.ok(ApiResponse.success(
                account,
                "Account activated successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }
}
