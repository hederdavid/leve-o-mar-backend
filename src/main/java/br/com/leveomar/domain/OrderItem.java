package br.com.leveomar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @Column(length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "is_bundle_item", nullable = false)
    private boolean isBundleItem;

    @Column(name = "gift_message", columnDefinition = "TEXT")
    private String giftMessage;

    @Column(name = "recipient_name", length = 150)
    private String recipientName;

    @Column(name = "dedication_text", columnDefinition = "TEXT")
    private String dedicationText;

    @Column(name = "include_collector_certificate", nullable = false)
    private boolean includeCollectorCertificate = true;

    @Column(name = "glass_type", length = 100)
    private String glassType;

    @Column(name = "font_style", length = 30)
    private String fontStyle;

    @Column(name = "cork_type", length = 120)
    private String corkType;

    @Column(name = "wax_seal_color", length = 40)
    private String waxSealColor;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt = Instant.now();

    @PrePersist
    public void prePersist() {
        if (id == null) id = "item-" + UUID.randomUUID();
        if (addedAt == null) addedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public boolean isBundleItem() { return isBundleItem; }
    public void setBundleItem(boolean bundleItem) { isBundleItem = bundleItem; }
    public String getGiftMessage() { return giftMessage; }
    public void setGiftMessage(String giftMessage) { this.giftMessage = giftMessage; }
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public String getDedicationText() { return dedicationText; }
    public void setDedicationText(String dedicationText) { this.dedicationText = dedicationText; }
    public boolean isIncludeCollectorCertificate() { return includeCollectorCertificate; }
    public void setIncludeCollectorCertificate(boolean includeCollectorCertificate) { this.includeCollectorCertificate = includeCollectorCertificate; }
    public String getGlassType() { return glassType; }
    public void setGlassType(String glassType) { this.glassType = glassType; }
    public String getFontStyle() { return fontStyle; }
    public void setFontStyle(String fontStyle) { this.fontStyle = fontStyle; }
    public String getCorkType() { return corkType; }
    public void setCorkType(String corkType) { this.corkType = corkType; }
    public String getWaxSealColor() { return waxSealColor; }
    public void setWaxSealColor(String waxSealColor) { this.waxSealColor = waxSealColor; }
    public Instant getAddedAt() { return addedAt; }
    public void setAddedAt(Instant addedAt) { this.addedAt = addedAt; }
}
