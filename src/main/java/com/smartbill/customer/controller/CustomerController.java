package com.smartbill.customer.controller;

import com.smartbill.common.response.ApiResponse;
import com.smartbill.common.response.ResponseBuilder;
import com.smartbill.customer.dto.request.CreateCustomerRequest;
import com.smartbill.customer.dto.request.UpdateCustomerRequest;
import com.smartbill.customer.dto.response.CustomerResponse;
import com.smartbill.customer.enums.CustomerStatus;
import com.smartbill.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(
        name = "Customer API",
        description = "Operations related to customer management"
)
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "Create Customer")
    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {

        CustomerResponse response =
                customerService.createCustomer(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBuilder.success(
                        "Customer created successfully.",
                        response));
    }

    @Operation(summary = "Get Customer")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomer(
            @PathVariable UUID id) {

        CustomerResponse response =
                customerService.getCustomer(id);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Customer fetched successfully.",
                        response));
    }

    @Operation(summary = "Get All Customers")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> getAllCustomers() {

        List<CustomerResponse> response =
                customerService.getAllCustomers();
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Customers fetched successfully.",
                        response));
    }

    @Operation(summary = "Get Customers By Merchant")
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> getCustomersByMerchant(
            @PathVariable UUID merchantId) {

        List<CustomerResponse> response =
                customerService.getCustomersByMerchant(merchantId);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Customers fetched successfully.",
                        response));
    }

    @Operation(summary = "Update Customer")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCustomerRequest request) {

        CustomerResponse response =
                customerService.updateCustomer(id, request);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Customer updated successfully.",
                        response));
    }

    @Operation(summary = "Delete Customer")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable UUID id) {

        customerService.deleteCustomer(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Change Customer Status")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<CustomerResponse>> changeCustomerStatus(
            @PathVariable UUID id,
            @RequestParam CustomerStatus status) {

        CustomerResponse response =
                customerService.changeCustomerStatus(id, status);

        return ResponseEntity.ok(
                ResponseBuilder.success(
                        "Customer status updated successfully.",
                        response));
    }

}