package com.raikiservices.licensemanager.catalog;

import com.raikiservices.licensemanager.catalog.dto.*;
import com.raikiservices.licensemanager.common.dto.PageResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/catalog")
@RequiredArgsConstructor
public class AdminCatalogController {

    private final CatalogService catalogService;

    @GetMapping("/products")
    public PageResponse<ProductAdminResponse> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return catalogService.searchAdminCatalog(search, active, page, size);
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductAdminResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
        return catalogService.createProduct(request);
    }

    @PostMapping("/products/{productId}/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public PlanResponse createPlan(
            @PathVariable Long productId,
            @Valid @RequestBody CreatePlanRequest request
    ) {
        return catalogService.createPlan(productId, request);
    }

    @PatchMapping("/products/{productId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProductStatus(@PathVariable Long productId, @RequestParam boolean active) {
        catalogService.toggleProductStatus(productId, active);
    }

    @PatchMapping("/plans/{planId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePlanStatus(@PathVariable Long planId, @RequestParam boolean active) {
        catalogService.togglePlanStatus(planId, active);
    }

    @PutMapping("/products/{productId}")
    public ProductAdminResponse updateProduct(@PathVariable Long productId, @Valid @RequestBody UpdateProductDetailsRequest request) {
        return catalogService.updateProductDetails(productId, request);
    }
}
