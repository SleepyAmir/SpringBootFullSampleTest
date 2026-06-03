package com.company.springbootfullsample.controller;

import com.company.springbootfullsample.dto.card.CardCreateDto;
import com.company.springbootfullsample.dto.card.CardResponseDto;
import com.company.springbootfullsample.dto.response.ApiResponse;
import com.company.springbootfullsample.security.model.SecurityUser;
import com.company.springbootfullsample.service.CardService;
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
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
@Tag(name = "Card Management", description = "Issue and manage bank cards")
@SecurityRequirement(name = "bearerAuth")
public class CardController {

    private final CardService cardService;

    @Operation(summary = "Issue a new card for an account")
    @PostMapping
    public ResponseEntity<ApiResponse<CardResponseDto>> issueCard(
            @Valid @RequestBody CardCreateDto createDto,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var card = cardService.issueCard(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                card,
                "Card issued successfully",
                HttpStatus.CREATED.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get card by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CardResponseDto>> getCardById(
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var card = cardService.getCardById(id);
        return ResponseEntity.ok(ApiResponse.success(
                card,
                "Card retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get all cards of the current user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CardResponseDto>>> getMyCards(
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser currentUser,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var cards = cardService.getCardsByUserId(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(
                cards,
                "Cards retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Get all cards linked to an account")
    @GetMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<List<CardResponseDto>>> getCardsByAccount(
            @PathVariable Long accountId,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var cards = cardService.getCardsByAccountId(accountId);
        return ResponseEntity.ok(ApiResponse.success(
                cards,
                "Cards retrieved successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Block a card (Admin only)")
    @PostMapping("/{id}/block")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CardResponseDto>> blockCard(
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var card = cardService.blockCard(id);
        return ResponseEntity.ok(ApiResponse.success(
                card,
                "Card blocked successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }

    @Operation(summary = "Unblock a card (Admin only)")
    @PostMapping("/{id}/unblock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CardResponseDto>> unblockCard(
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest request
    ) {
        var card = cardService.unblockCard(id);
        return ResponseEntity.ok(ApiResponse.success(
                card,
                "Card unblocked successfully",
                HttpStatus.OK.value(),
                request.getRequestURI()
        ));
    }
}
