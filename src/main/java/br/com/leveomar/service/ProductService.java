package br.com.leveomar.service;

import br.com.leveomar.domain.Product;
import br.com.leveomar.domain.ProductType;
import br.com.leveomar.dto.ProductDtos.*;
import br.com.leveomar.exception.ConflictException;
import br.com.leveomar.exception.NotFoundException;
import br.com.leveomar.repository.BeachRepository;
import br.com.leveomar.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BeachRepository beachRepository;
    private final DtoMapper mapper;

    public ProductService(ProductRepository productRepository, BeachRepository beachRepository, DtoMapper mapper) {
        this.productRepository = productRepository;
        this.beachRepository = beachRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findCatalog(
            ProductType type,
            String region,
            String waterType,
            Boolean isLimitedEdition,
            Boolean isBestSeller,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String search,
            String sortBy,
            Integer page,
            Integer limit
    ) {
        ProductType effectiveType = type != null ? type : ProductType.BOTTLE;

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            preds.add(cb.isTrue(root.get("active")));
            preds.add(cb.equal(root.get("productType"), effectiveType));

            if (region != null && !region.isBlank()) {
                preds.add(cb.equal(cb.lower(root.get("region")), region.trim().toLowerCase(Locale.ROOT)));
            }
            if (waterType != null && !waterType.isBlank()) {
                preds.add(cb.equal(cb.lower(root.get("waterType")), waterType.trim().toLowerCase(Locale.ROOT)));
            }
            if (isLimitedEdition != null) {
                preds.add(cb.equal(root.get("isLimitedEdition"), isLimitedEdition));
            }
            if (isBestSeller != null) {
                preds.add(cb.equal(root.get("isBestSeller"), isBestSeller));
            }
            if (minPrice != null) {
                preds.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                preds.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                preds.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("beachName")), pattern),
                        cb.like(cb.lower(root.get("city")), pattern),
                        cb.like(cb.lower(root.get("state")), pattern),
                        cb.like(cb.lower(root.get("tagline")), pattern),
                        cb.like(cb.lower(root.get("categoryTag")), pattern),
                        cb.like(cb.lower(root.get("waterType")), pattern)
                ));
            }
            return cb.and(preds.toArray(new Predicate[0]));
        };

        Sort sort = resolveSort(sortBy);

        if (page != null && limit != null && page >= 1 && limit >= 1) {
            var res = productRepository.findAll(spec, PageRequest.of(page - 1, limit, sort));
            return new ProductPageResponse(res.getContent().stream().map(mapper::toProductResponse).toList(), res.getTotalElements());
        }

        List<ProductResponse> items = productRepository.findAll(spec, sort).stream()
                .map(mapper::toProductResponse)
                .toList();
        return new ProductPageResponse(items, items.size());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAccessories() {
        return productRepository.findByActiveTrueAndProductTypeOrderByCreatedAtAsc(ProductType.ACCESSORY).stream()
                .map(mapper::toProductResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(String id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Garrafa não encontrada com o ID: " + id));
        return mapper.toProductResponse(p);
    }

    @Transactional(readOnly = true)
    public ProductResponse getBySlug(String slug) {
        Product p = productRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Garrafa não encontrada com o slug: " + slug));
        return mapper.toProductResponse(p);
    }

    @Transactional(readOnly = true)
    public ProductResponse getByBeachId(String beachId) {
        return productRepository.findFirstByBeachIdAndActiveTrueAndProductType(beachId, ProductType.BOTTLE)
                .map(mapper::toProductResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getRelated(String currentProductId, int limit) {
        return productRepository.findByActiveTrueAndProductTypeAndIdNot(ProductType.BOTTLE, currentProductId)
                .stream()
                .limit(Math.max(1, limit))
                .map(mapper::toProductResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllAdmin() {
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(mapper::toProductResponse)
                .toList();
    }

    @Transactional
    public ProductResponse createProduct(AdminProductRequest req) {
        if (!beachRepository.existsById(req.beachId())) {
            throw new NotFoundException("Praia não encontrada para vincular ao produto: " + req.beachId());
        }
        String slug = buildUniqueSlug(req.slug(), req.beachName() + "-" + req.uf(), null);
        Product p = new Product();
        applyRequest(p, req, slug);
        return mapper.toProductResponse(productRepository.save(p));
    }

    @Transactional
    public ProductResponse updateProduct(String id, AdminProductRequest req) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado com o ID: " + id));
        if (!beachRepository.existsById(req.beachId())) {
            throw new NotFoundException("Praia não encontrada para vincular ao produto: " + req.beachId());
        }
        String slug = buildUniqueSlug(req.slug(), req.beachName() + "-" + req.uf(), p.getId());
        applyRequest(p, req, slug);
        return mapper.toProductResponse(productRepository.save(p));
    }

    @Transactional
    public ProductResponse updateStock(String id, int stock) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado com o ID: " + id));
        p.setStock(stock);
        return mapper.toProductResponse(productRepository.save(p));
    }

    @Transactional
    public void deactivateProduct(String id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado com o ID: " + id));
        p.setActive(false);
        productRepository.save(p);
    }

    private void applyRequest(Product p, AdminProductRequest req, String slug) {
        p.setBeachId(req.beachId());
        p.setProductType(req.productType() != null ? req.productType() : ProductType.BOTTLE);
        p.setBeachName(req.beachName().trim());
        p.setCity(req.city().trim());
        p.setState(req.state().trim());
        p.setUf(req.uf().trim().toUpperCase());
        p.setRegion(req.region().trim());
        p.setWaterType(req.waterType().trim());
        p.setCategoryTag(req.categoryTag().trim());
        p.setHighlightTag(req.highlightTag().trim());
        p.setLat(req.lat());
        p.setLng(req.lng());
        p.setName(req.name().trim());
        p.setSlug(slug);
        p.setTagline(req.tagline().trim());
        p.setPrice(req.price());
        p.setOriginalPrice(req.originalPrice());
        p.setVolume(req.volume().trim());
        p.setGlassFinish(req.glassFinish().trim());
        p.setEditionNumber(req.editionNumber().trim());
        p.setTotalBatchQuantity(req.totalBatchQuantity());
        p.setStock(req.stock());
        p.setLimitedEdition(req.isLimitedEdition());
        p.setBestSeller(req.isBestSeller());
        p.setNewRelease(req.isNewRelease());
        p.setSensoryTop(req.sensoryTop().trim());
        p.setSensoryHeart(req.sensoryHeart().trim());
        p.setSensoryBase(req.sensoryBase().trim());
        p.setSandOrigin(req.sandOrigin().trim());
        p.setSandColor(req.sandColor().trim());
        p.setSandGranulometry(req.sandGranulometry().trim());
        p.setSandCollectionDate(req.sandCollectionDate().trim());
        p.setStory(req.story().trim());
        p.setBottleImage(req.bottleImage().trim());
        p.setImgPrimary((req.imgPrimary() != null && !req.imgPrimary().isBlank()) ? req.imgPrimary().trim() : req.bottleImage().trim());
        p.setImgSecondary((req.imgSecondary() != null && !req.imgSecondary().isBlank()) ? req.imgSecondary().trim() : req.bottleImage().trim());
        p.setImgSensory((req.imgSensory() != null && !req.imgSensory().isBlank()) ? req.imgSensory().trim() : req.bottleImage().trim());
        p.setImgLabelCloseup((req.imgLabelCloseup() != null && !req.imgLabelCloseup().isBlank()) ? req.imgLabelCloseup().trim() : req.bottleImage().trim());
        p.setModel3dUrl(req.model3dUrl());
        p.setHeightCm(req.heightCm() > 0 ? req.heightCm() : 24.5);
        p.setDiameterCm(req.diameterCm() > 0 ? req.diameterCm() : 7.8);
        p.setWeightGrams(req.weightGrams() > 0 ? req.weightGrams() : 600);
        p.setActive(req.active() == null || req.active());
    }

    private Sort resolveSort(String sortBy) {
        if (sortBy == null) return Sort.by(Sort.Direction.ASC, "createdAt");
        return switch (sortBy) {
            case "price-asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price-desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "rating" -> Sort.by(Sort.Direction.DESC, "rating");
            case "popular" -> Sort.by(Sort.Direction.DESC, "reviewCount");
            case "newest" -> Sort.by(Sort.Direction.DESC, "isNewRelease", "createdAt");
            default -> Sort.by(Sort.Direction.ASC, "createdAt");
        };
    }

    private String buildUniqueSlug(String providedSlug, String fallbackSource, String currentId) {
        String base = slugify((providedSlug != null && !providedSlug.isBlank()) ? providedSlug : fallbackSource);
        var existing = productRepository.findBySlug(base);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new ConflictException("Já existe um produto com o slug: " + base);
        }
        return base;
    }

    private String slugify(String input) {
        String norm = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        return norm.isBlank() ? "produto" : norm;
    }
}
