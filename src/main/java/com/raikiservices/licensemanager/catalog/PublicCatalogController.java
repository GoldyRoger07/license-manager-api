package com.raikiservices.licensemanager.catalog;

import com.raikiservices.licensemanager.catalog.dto.ProductPublicResponse;
import com.raikiservices.licensemanager.common.dto.PageResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/catalog")
@RequiredArgsConstructor
public class PublicCatalogController {

    private final CatalogService catalogService;

    @GetMapping
    public PageResponse<ProductPublicResponse> listAvailableProductsAndPlans(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BillingCycle cycle,
            @RequestParam(defaultValue = "false") boolean hasDownload,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size
    ) {
        return catalogService.searchPublicCatalog(search, cycle, hasDownload, page, size);
    }

    @GetMapping("/{code}")
    public ProductPublicResponse getProductDetails(@PathVariable String code) {
        return catalogService.getPublicProductByCode(code);
    }
}
