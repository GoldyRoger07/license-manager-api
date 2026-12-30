package com.raikiservices.licensemanager.catalog;

import com.raikiservices.licensemanager.catalog.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/catalog")
@RequiredArgsConstructor
public class AdminCatalogController {

    private final CatalogService catalogService;

    @GetMapping("/products")
    public List<ProductAdminResponse> getAllProducts() {
        return catalogService.getAdminCatalog();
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
}
