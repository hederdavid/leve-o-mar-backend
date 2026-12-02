package br.com.leveomar.service;

import br.com.leveomar.domain.Product;
import br.com.leveomar.domain.WishlistItem;
import br.com.leveomar.dto.WishlistDtos.WishlistItemResponse;
import br.com.leveomar.exception.NotFoundException;
import br.com.leveomar.repository.ProductRepository;
import br.com.leveomar.repository.WishlistItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final ProductRepository productRepository;

    public WishlistService(WishlistItemRepository wishlistRepository, ProductRepository productRepository) {
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<WishlistItemResponse> listByUser(String userId) {
        return wishlistRepository.findByUserIdWithProduct(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<WishlistItemResponse> add(String userId, String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado: " + productId));

        if (wishlistRepository.findByUserIdAndProductId(userId, productId).isEmpty()) {
            WishlistItem item = new WishlistItem();
            item.setUserId(userId);
            item.setProduct(product);
            wishlistRepository.save(item);
        }
        return listByUser(userId);
    }

    @Transactional
    public List<WishlistItemResponse> remove(String userId, String productId) {
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
        return listByUser(userId);
    }

    private WishlistItemResponse toResponse(WishlistItem w) {
        Product p = w.getProduct();
        String img = (p.getBottleImage() != null && !p.getBottleImage().isBlank())
                ? p.getBottleImage()
                : p.getImgPrimary();
        return new WishlistItemResponse(
                p.getId(),
                p.getSlug(),
                p.getBeachName(),
                p.getState(),
                p.getRegion(),
                p.getPrice(),
                img,
                p.getWaterType(),
                w.getAddedAt()
        );
    }
}
