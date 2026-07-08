package com.smartbill.merchant.controller;

import com.smartbill.common.response.ApiResponse;
import com.smartbill.common.response.ResponseBuilder;
import com.smartbill.merchant.dto.request.CreateMerchantRequest;
import com.smartbill.merchant.dto.request.UpdateMerchantRequest;
import com.smartbill.merchant.dto.response.MerchantResponse;
import com.smartbill.merchant.enums.MerchantStatus;
import com.smartbill.merchant.service.MerchantService;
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
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping
    public ResponseEntity<ApiResponse<MerchantResponse>> createMerchant(
            @Valid @RequestBody CreateMerchantRequest request) {

        MerchantResponse response = merchantService.createMerchant(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBuilder.success(
                        "Merchant created successfully.",
                        response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MerchantResponse>> getMerchant(
            @PathVariable UUID id) {

        MerchantResponse response = merchantService.getMerchant(id);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Merchant fetched successfully.",
                        response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MerchantResponse>>> getAllMerchants() {

        List<MerchantResponse> response =
                merchantService.getAllMerchants();

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Merchants fetched successfully.",
                        response));
    }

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