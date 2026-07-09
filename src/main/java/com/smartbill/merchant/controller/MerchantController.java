package com.smartbill.merchant.controller;

import com.smartbill.common.response.ApiResponse;
import com.smartbill.common.response.ResponseBuilder;
import com.smartbill.merchant.dto.request.CreateMerchantRequest;
import com.smartbill.merchant.dto.request.UpdateMerchantRequest;
import com.smartbill.merchant.dto.response.MerchantResponse;
import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchants")
@RequiredArgsConstructor

@Tag(
        name = "Merchant API",
        description = "Operations related to merchant management"
)
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping
    @Operation(
            summary = "Create Merchant",
            description = "Creates a new merchant."
    )
    public ResponseEntity<ApiResponse<MerchantResponse>> createMerchant(
            @Valid @RequestBody CreateMerchantRequest request) {

        MerchantResponse response =
                merchantService.createMerchant(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBuilder.success(
                        "Merchant created successfully.",
                        response));
    }

    @Operation(
            summary = "Get Merchant",
            description = "Fetch merchant by ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MerchantResponse>> getMerchant(
            @PathVariable UUID id) {

        MerchantResponse response =
                merchantService.getMerchant(id);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Merchant fetched successfully.",
                        response));
    }

    @Operation(
            summary = "Get All Merchants",
            description = "Returns all merchants."
    )
    @GetMapping
    public ResponseEntity<ApiResponse<List<MerchantResponse>>> getAllMerchants() {

        List<MerchantResponse> response =
                merchantService.getAllMerchants();

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Merchants fetched successfully.",
                        response));
    }

    @Operation(
            summary = "Update Merchant",
            description = "Updates merchant information."
    )
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MerchantResponse>> updateMerchant(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMerchantRequest request) {

        MerchantResponse response =
                merchantService.updateMerchant(id, request);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Merchant updated successfully.",
                        response));
    }

    @Operation(
            summary = "Delete Merchant",
            description = "Deletes a merchant."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMerchant(
            @PathVariable UUID id) {

        merchantService.deleteMerchant(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<MerchantResponse>> changeMerchantStatus(
            @PathVariable UUID id,
            @RequestParam MerchantStatus status) {

        MerchantResponse response =
                merchantService.changeMerchantStatus(id, status);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Merchant status updated successfully.",
                        response));
    }

}