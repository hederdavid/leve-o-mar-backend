package br.com.leveomar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "order_number", nullable = false, unique = true, length = 40)
    private String orderNumber;

    @Column(name = "tracking_code", nullable = false, unique = true, length = 50)
    private String trackingCode;

    @Column(name = "user_id", length = 64)
    private String userId;

    @Column(name = "customer_name", nullable = false, length = 150)
    private String customerName;

    @Column(name = "customer_email", nullable = false, length = 180)
    private String customerEmail;

    @Column(name = "customer_phone", nullable = false, length = 30)
    private String customerPhone;

    @Column(name = "customer_cpf", nullable = false, length = 20)
    private String customerCpf;

    @Column(name = "ship_cep", nullable = false, length = 15)
    private String shipCep;

    @Column(name = "ship_street", nullable = false, length = 200)
    private String shipStreet;

    @Column(name = "ship_number", nullable = false, length = 30)
    private String shipNumber;

    @Column(name = "ship_complement", length = 120)
    private String shipComplement;

    @Column(name = "ship_neighborhood", nullable = false, length = 120)
    private String shipNeighborhood;

    @Column(name = "ship_city", nullable = false, length = 120)
    private String shipCity;

    @Column(name = "ship_state", nullable = false, length = 10)
    private String shipState;

    @Column(name = "shipping_option_id", nullable = false, length = 64)
    private String shippingOptionId;

    @Column(name = "shipping_option_name", nullable = false, length = 160)
    private String shippingOptionName;

    @Column(name = "shipping_carrier", nullable = false, length = 160)
    private String shippingCarrier;

    @Column(name = "shipping_estimated_days", nullable = false)
    private int shippingEstimatedDays;

    @Column(name = "shipping_fragile_protected", nullable = false)
    private boolean shippingFragileProtected = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "shipping_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingTotal;

    @Column(name = "coupon_code", length = 40)
    private String couponCode;

    @Column(name = "coupon_discount", nullable = false, precision = 10, scale = 2)
    private BigDecimal couponDiscount = BigDecimal.ZERO;

    @Column(name = "pix_discount", nullable = false, precision = 10, scale = 2)
    private BigDecimal pixDiscount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(name = "qr_code_pix", columnDefinition = "TEXT")
    private String qrCodePix;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "estimated_delivery_date", nullable = false)
    private Instant estimatedDeliveryDate;

    @PrePersist
    public void prePersist() {
        if (id == null) id = "order-" + UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getTrackingCode() { return trackingCode; }
    public void setTrackingCode(String trackingCode) { this.trackingCode = trackingCode; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getCustomerCpf() { return customerCpf; }
    public void setCustomerCpf(String customerCpf) { this.customerCpf = customerCpf; }
    public String getShipCep() { return shipCep; }
    public void setShipCep(String shipCep) { this.shipCep = shipCep; }
    public String getShipStreet() { return shipStreet; }
    public void setShipStreet(String shipStreet) { this.shipStreet = shipStreet; }
    public String getShipNumber() { return shipNumber; }
    public void setShipNumber(String shipNumber) { this.shipNumber = shipNumber; }
    public String getShipComplement() { return shipComplement; }
    public void setShipComplement(String shipComplement) { this.shipComplement = shipComplement; }
    public String getShipNeighborhood() { return shipNeighborhood; }
    public void setShipNeighborhood(String shipNeighborhood) { this.shipNeighborhood = shipNeighborhood; }
    public String getShipCity() { return shipCity; }
    public void setShipCity(String shipCity) { this.shipCity = shipCity; }
    public String getShipState() { return shipState; }
    public void setShipState(String shipState) { this.shipState = shipState; }
    public String getShippingOptionId() { return shippingOptionId; }
    public void setShippingOptionId(String shippingOptionId) { this.shippingOptionId = shippingOptionId; }
    public String getShippingOptionName() { return shippingOptionName; }
    public void setShippingOptionName(String shippingOptionName) { this.shippingOptionName = shippingOptionName; }
    public String getShippingCarrier() { return shippingCarrier; }
    public void setShippingCarrier(String shippingCarrier) { this.shippingCarrier = shippingCarrier; }
    public int getShippingEstimatedDays() { return shippingEstimatedDays; }
    public void setShippingEstimatedDays(int shippingEstimatedDays) { this.shippingEstimatedDays = shippingEstimatedDays; }
    public boolean isShippingFragileProtected() { return shippingFragileProtected; }
    public void setShippingFragileProtected(boolean shippingFragileProtected) { this.shippingFragileProtected = shippingFragileProtected; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getShippingTotal() { return shippingTotal; }
    public void setShippingTotal(BigDecimal shippingTotal) { this.shippingTotal = shippingTotal; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public BigDecimal getCouponDiscount() { return couponDiscount; }
    public void setCouponDiscount(BigDecimal couponDiscount) { this.couponDiscount = couponDiscount; }
    public BigDecimal getPixDiscount() { return pixDiscount; }
    public void setPixDiscount(BigDecimal pixDiscount) { this.pixDiscount = pixDiscount; }
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public String getQrCodePix() { return qrCodePix; }
    public void setQrCodePix(String qrCodePix) { this.qrCodePix = qrCodePix; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
    public void setEstimatedDeliveryDate(Instant estimatedDeliveryDate) { this.estimatedDeliveryDate = estimatedDeliveryDate; }
}
