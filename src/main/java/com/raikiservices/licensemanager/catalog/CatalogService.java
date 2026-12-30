package com.raikiservices.licensemanager.catalog;

import com.raikiservices.licensemanager.catalog.dto.*;
import com.raikiservices.licensemanager.common.crypto.LicenseCryptoService;
import com.raikiservices.licensemanager.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;
    private final PlanRepository planRepository;
    private final LicenseCryptoService cryptoService;

    @Transactional
    public ProductAdminResponse createProduct(CreateProductRequest request) {
        String normalizedCode = request.code().toUpperCase().trim();
        if (productRepository.existsByCode(normalizedCode)) {
            throw new BusinessException("Un logiciel avec ce code existe déjà.", HttpStatus.CONFLICT);
        }

        // Génération automatique de la paire de clés RSA 2048 bits propre à ce logiciel
        var keys = cryptoService.generateProductKeys();

        Product product = Product.builder()
                .code(normalizedCode)
                .name(request.name().trim())
                .publicKeyPem(keys.publicKeyPem())
                .encryptedPrivateKey(keys.encryptedPrivateKey())
                .active(true)
                .build();

        product = productRepository.save(product);
        return toAdminResponse(product);
    }

    @Transactional
    public PlanResponse createPlan(Long productId, CreatePlanRequest request) {
        Product product = getProductById(productId);

        Plan plan = Plan.builder()
                .product(product)
                .name(request.name().trim())
                .billingCycle(request.billingCycle())
                .price(request.price())
                .currency(request.currency().toUpperCase().trim())
                .maxDevices(request.maxDevices())
                .gracePeriodDays(request.gracePeriodDays())
                .featuresJson(request.featuresJson())
                .active(true)
                .build();

        return toPlanResponse(planRepository.save(plan));
    }

    @Transactional
    public void toggleProductStatus(Long productId, boolean active) {
        Product product = getProductById(productId);
        product.setActive(active);
        productRepository.save(product);
    }

    @Transactional
    public void togglePlanStatus(Long planId, boolean active) {
        Plan plan = getPlanById(planId);
        plan.setActive(active);
        planRepository.save(plan);
    }

    @Transactional(readOnly = true)
    public List<ProductPublicResponse> getPublicCatalog() {
        return productRepository.findByActiveTrue().stream()
                .map(product -> new ProductPublicResponse(
                        product.getId(),
                        product.getCode(),
                        product.getName(),
                        planRepository.findByProductIdAndActiveTrue(product.getId()).stream()
                                .map(this::toPlanResponse)
                                .toList()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductAdminResponse> getAdminCatalog() {
        return productRepository.findAll().stream()
                .map(this::toAdminResponse)
                .toList();
    }

    // Méthodes exposées aux autres features (subscription, activation)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Logiciel introuvable", HttpStatus.NOT_FOUND));
    }

    public Product getProductByCode(String code) {
        return productRepository.findByCode(code.toUpperCase().trim())
                .orElseThrow(() -> new BusinessException("Code logiciel inconnu", HttpStatus.NOT_FOUND));
    }

    public Plan getPlanById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Plan d'abonnement introuvable", HttpStatus.NOT_FOUND));
    }

    private ProductAdminResponse toAdminResponse(Product product) {
        List<PlanResponse> plans = planRepository.findByProductId(product.getId()).stream()
                .map(this::toPlanResponse)
                .toList();
        return new ProductAdminResponse(
                product.getId(),
                product.getCode(),
                product.getName(),
                product.getPublicKeyPem(),
                product.isActive(),
                product.getCreatedAt(),
                plans
        );
    }

    private PlanResponse toPlanResponse(Plan plan) {
        return new PlanResponse(
                plan.getId(),
                plan.getProduct().getId(),
                plan.getProduct().getName(),
                plan.getName(),
                plan.getBillingCycle(),
                plan.getPrice(),
                plan.getCurrency(),
                plan.getMaxDevices(),
                plan.getGracePeriodDays(),
                plan.getFeaturesJson(),
                plan.isActive()
        );
    }
}
