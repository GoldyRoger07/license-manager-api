package com.raikiservices.licensemanager.catalog;

import com.raikiservices.licensemanager.catalog.dto.ProductPublicResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/catalog")
@RequiredArgsConstructor
public class PublicCatalogController {

    private final CatalogService catalogService;

    @GetMapping
    public List<ProductPublicResponse> listAvailableProductsAndPlans() {
        return catalogService.getPublicCatalog();
    }
}
