package br.com.leveomar.controller;

import br.com.leveomar.dto.AdminDtos.*;
import br.com.leveomar.dto.BeachDtos.AdminBeachRequest;
import br.com.leveomar.dto.BeachDtos.BeachResponse;
import br.com.leveomar.dto.OrderDtos.AdvanceTrackingRequest;
import br.com.leveomar.dto.OrderDtos.OrderResponse;
import br.com.leveomar.dto.OrderDtos.UpdateOrderStatusRequest;
import br.com.leveomar.dto.ProductDtos.AdminProductRequest;
import br.com.leveomar.dto.ProductDtos.ProductResponse;
import br.com.leveomar.dto.ProductDtos.StockUpdateRequest;
import br.com.leveomar.dto.ReviewDtos.ReviewResponse;
import br.com.leveomar.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ProductService productService;
    private final BeachService beachService;
    private final OrderService orderService;
    private final CouponService couponService;
    private final ReviewService reviewService;
    private final NewsletterService newsletterService;

    public AdminController(
            AdminService adminService,
            ProductService productService,
            BeachService beachService,
            OrderService orderService,
            CouponService couponService,
            ReviewService reviewService,
            NewsletterService newsletterService
    ) {
        this.adminService = adminService;
        this.productService = productService;
        this.beachService = beachService;
        this.orderService = orderService;
        this.couponService = couponService;
        this.reviewService = reviewService;
        this.newsletterService = newsletterService;
    }

    @GetMapping("/dashboard")
    public DashboardSummaryResponse dashboard() {
        return adminService.getDashboardSummary();
    }

    @PostMapping("/uploads")
    @ResponseStatus(HttpStatus.CREATED)
    public UploadResponse uploadImage(@RequestParam("file") MultipartFile file) {
        return adminService.storeImage(file);
    }

    @GetMapping("/products")
    public List<ProductResponse> listProducts() {
        return productService.getAllAdmin();
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody AdminProductRequest request) {
        return productService.createProduct(request);
    }

    @PutMapping("/products/{id}")
    public ProductResponse updateProduct(@PathVariable String id, @Valid @RequestBody AdminProductRequest request) {
        return productService.updateProduct(id, request);
    }

    @PatchMapping("/products/{id}/stock")
    public ProductResponse updateStock(@PathVariable String id, @Valid @RequestBody StockUpdateRequest request) {
        return productService.updateStock(id, request.stock());
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable String id) {
        productService.deactivateProduct(id);
    }

    @GetMapping("/beaches")
    public List<BeachResponse> listBeaches() {
        return beachService.getAllAdmin();
    }

    @PostMapping("/beaches")
    @ResponseStatus(HttpStatus.CREATED)
    public BeachResponse createBeach(@Valid @RequestBody AdminBeachRequest request) {
        return beachService.createBeach(request);
    }

    @PutMapping("/beaches/{id}")
    public BeachResponse updateBeach(@PathVariable String id, @Valid @RequestBody AdminBeachRequest request) {
        return beachService.updateBeach(id, request);
    }

    @DeleteMapping("/beaches/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBeach(@PathVariable String id) {
        beachService.deactivateBeach(id);
    }

    @GetMapping("/orders")
    public List<OrderResponse> listOrders() {
        return orderService.getAllAdmin();
    }

    @PatchMapping("/orders/{id}/status")
    public OrderResponse updateOrderStatus(@PathVariable String id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateStatus(id, request.status());
    }

    @PostMapping("/orders/{id}/tracking/advance")
    public OrderResponse advanceTracking(
            @PathVariable String id,
            @RequestBody(required = false) AdvanceTrackingRequest request
    ) {
        return orderService.advanceTracking(id, request);
    }

    @GetMapping("/coupons")
    public List<CouponResponse> listCoupons() {
        return couponService.listAll();
    }

    @PostMapping("/coupons")
    @ResponseStatus(HttpStatus.CREATED)
    public CouponResponse createCoupon(@Valid @RequestBody AdminCouponRequest request) {
        return couponService.create(request);
    }

    @PutMapping("/coupons/{id}")
    public CouponResponse updateCoupon(@PathVariable String id, @Valid @RequestBody AdminCouponRequest request) {
        return couponService.update(id, request);
    }

    @DeleteMapping("/coupons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCoupon(@PathVariable String id) {
        couponService.delete(id);
    }

    @GetMapping("/reviews")
    public List<ReviewResponse> listReviews() {
        return reviewService.getAllAdmin();
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable String id) {
        reviewService.deleteReview(id);
    }

    @GetMapping("/users")
    public List<AdminUserSummaryResponse> listUsers() {
        return adminService.listUsers();
    }

    @GetMapping("/newsletter")
    public List<NewsletterSubscriberResponse> listNewsletter() {
        return newsletterService.listAll();
    }
}
