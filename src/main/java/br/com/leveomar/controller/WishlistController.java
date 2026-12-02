package br.com.leveomar.controller;

import br.com.leveomar.dto.WishlistDtos.WishlistItemResponse;
import br.com.leveomar.service.WishlistService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public List<WishlistItemResponse> list(@AuthenticationPrincipal UserDetails principal) {
        return wishlistService.listByUser(principal.getUsername());
    }

    @PostMapping("/{productId}")
    public List<WishlistItemResponse> add(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String productId
    ) {
        return wishlistService.add(principal.getUsername(), productId);
    }

    @DeleteMapping("/{productId}")
    public List<WishlistItemResponse> remove(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String productId
    ) {
        return wishlistService.remove(principal.getUsername(), productId);
    }
}
