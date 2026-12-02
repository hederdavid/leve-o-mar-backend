package br.com.leveomar.controller;

import br.com.leveomar.dto.ReviewDtos.*;
import br.com.leveomar.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products/{productId}/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<ReviewResponse> getReviews(
            @PathVariable String productId,
            @RequestParam(required = false) Integer starFilter
    ) {
        return reviewService.getByProductId(productId, starFilter);
    }

    @GetMapping("/stats")
    public ReviewStatsResponse getStats(@PathVariable String productId) {
        return reviewService.getStatsByProductId(productId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse addReview(
            @PathVariable String productId,
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal UserDetails principal
    ) {
        String userId = principal != null ? principal.getUsername() : null;
        return reviewService.addReview(productId, request, userId);
    }
}
