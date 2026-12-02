package br.com.leveomar.controller;

import br.com.leveomar.domain.ProductType;
import br.com.leveomar.dto.ProductDtos.ProductPageResponse;
import br.com.leveomar.dto.ProductDtos.ProductResponse;
import br.com.leveomar.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ProductPageResponse getAll(
            @RequestParam(required = false) ProductType type,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String waterType,
            @RequestParam(required = false) Boolean isLimitedEdition,
            @RequestParam(required = false) Boolean isBestSeller,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit
    ) {
        return productService.findCatalog(
                type, region, waterType, isLimitedEdition, isBestSeller,
                minPrice, maxPrice, search, sortBy, page, limit
        );
    }

    @GetMapping("/accessories")
    public List<ProductResponse> getAccessories() {
        return productService.getAccessories();
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable String id) {
        return productService.getById(id);
    }

    @GetMapping("/slug/{slug}")
    public ProductResponse getBySlug(@PathVariable String slug) {
        return productService.getBySlug(slug);
    }

    @GetMapping("/beach/{beachId}")
    public ProductResponse getByBeachId(@PathVariable String beachId) {
        return productService.getByBeachId(beachId);
    }

    @GetMapping("/{id}/related")
    public List<ProductResponse> getRelated(
            @PathVariable String id,
            @RequestParam(defaultValue = "3") int limit
    ) {
        return productService.getRelated(id, limit);
    }
}
