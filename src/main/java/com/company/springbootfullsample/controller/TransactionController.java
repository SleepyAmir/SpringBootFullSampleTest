package com.company.springbootfullsample.controller;

import com.company.springbootfullsample.dto.response.ApiResponse;
import com.company.springbootfullsample.dto.transaction.TransactionResponseDto;
import com.company.springbootfullsample.dto.transaction.TransferRequestDto;
import com.company.springbootfullsample.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transfer, deposit, withdraw and history")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(summary = "Transfer money between two accounts")
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponseDto>> transfer(
            @Valid @RequestBody TransferRequestDto request,
            @Parameter(hidden = true) HttpServletRequest httpRequest
    ) {
        var tx = transactionService.transfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                tx,
                "Transfer completed successfully",
                HttpStatus.CREATED.value(),
                httpRequest.getRequestURI()
        ));
    }

    @Operation(summary = "Deposit money into an account (Admin only)")
    @PostMapping("/deposit")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<TransactionResponseDto>> deposit(
            @RequestParam String accountNumber,
            @RequestParam @NotNull @DecimalMin("1.0") BigDecimal amount,
            @RequestParam(required = false) String description,
            @Parameter(hidden = true) HttpServletRequest httpRequest
    ) {
        var tx = transactionService.deposit(accountNumber, amount, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                tx,
                "Deposit completed successfully",
                HttpStatus.CREATED.value(),
                httpRequest.getRequestURI()
        ));
    }

    @Operation(summary = "Withdraw money from an account")
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponseDto>> withdraw(
            @RequestParam String accountNumber,
            @RequestParam @NotNull @DecimalMin("1.0") BigDecimal amount,
            @RequestParam(required = false) String description,
            @Parameter(hidden = true) HttpServletRequest httpRequest
    ) {
        var tx = transactionService.withdraw(accountNumber, amount, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                tx,
                "Withdrawal completed successfully",
                HttpStatus.CREATED.value(),
                httpRequest.getRequestURI()
        ));
    }

    @Operation(summary = "Get transaction by tracking code")
    @GetMapping("/tracking/{trackingCode}")
    public ResponseEntity<ApiResponse<TransactionResponseDto>> getByTrackingCode(
            @PathVariable String trackingCode,
            @Parameter(hidden = true) HttpServletRequest httpRequest
    ) {
        var tx = transactionService.getByTrackingCode(trackingCode);
        return ResponseEntity.ok(ApiResponse.success(
                tx,
                "Transaction retrieved successfully",
                HttpStatus.OK.value(),
                httpRequest.getRequestURI()
        ));
    }

    @Operation(summary = "Get all transactions for an account number")
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<ApiResponse<List<TransactionResponseDto>>> getByAccountNumber(
            @PathVariable String accountNumber,
            @Parameter(hidden = true) HttpServletRequest httpRequest
    ) {
        var txList = transactionService.getTransactionsByAccountNumber(accountNumber);
        return ResponseEntity.ok(ApiResponse.success(
                txList,
                "Transactions retrieved successfully",
                HttpStatus.OK.value(),
                httpRequest.getRequestURI()
        ));
    }
}
