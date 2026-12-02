package br.com.leveomar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "beach_id", nullable = false, length = 64)
    private String beachId;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false, length = 20)
    private ProductType productType = ProductType.BOTTLE;

    @Column(name = "beach_name", nullable = false, length = 150)
    private String beachName;

    @Column(nullable = false, length = 120)
    private String city;

    @Column(nullable = false, length = 80)
    private String state;

    @Column(nullable = false, length = 4)
    private String uf;

    @Column(nullable = false, length = 40)
    private String region;

    @Column(name = "water_type", nullable = false, length = 80)
    private String waterType;

    @Column(name = "category_tag", nullable = false, length = 100)
    private String categoryTag;

    @Column(name = "highlight_tag", nullable = false, length = 120)
    private String highlightTag;

    @Column(nullable = false)
    private double lat;

    @Column(nullable = false)
    private double lng;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(nullable = false, unique = true, length = 180)
    private String slug;

    @Column(nullable = false, length = 350)
    private String tagline;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(nullable = false, length = 20)
    private String volume;

    @Column(name = "glass_finish", nullable = false, length = 100)
    private String glassFinish;

    @Column(name = "edition_number", nullable = false, length = 40)
    private String editionNumber;

    @Column(name = "total_batch_quantity", nullable = false)
    private int totalBatchQuantity;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.valueOf(5.00);

    @Column(name = "review_count", nullable = false)
    private int reviewCount;

    @Column(name = "is_limited_edition", nullable = false)
    private boolean isLimitedEdition;

    @Column(name = "is_best_seller", nullable = false)
    private boolean isBestSeller;

    @Column(name = "is_new_release", nullable = false)
    private boolean isNewRelease;

    @Column(name = "sensory_top", nullable = false, length = 250)
    private String sensoryTop;

    @Column(name = "sensory_heart", nullable = false, length = 250)
    private String sensoryHeart;

    @Column(name = "sensory_base", nullable = false, length = 250)
    private String sensoryBase;

    @Column(name = "sand_origin", nullable = false, length = 200)
    private String sandOrigin;

    @Column(name = "sand_color", nullable = false, length = 200)
    private String sandColor;

    @Column(name = "sand_granulometry", nullable = false, length = 150)
    private String sandGranulometry;

    @Column(name = "sand_collection_date", nullable = false, length = 80)
    private String sandCollectionDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String story;

    @Column(name = "bottle_image", nullable = false, length = 500)
    private String bottleImage;

    @Column(name = "img_primary", nullable = false, length = 500)
    private String imgPrimary;

    @Column(name = "img_secondary", nullable = false, length = 500)
    private String imgSecondary;

    @Column(name = "img_sensory", nullable = false, length = 500)
    private String imgSensory;

    @Column(name = "img_label_closeup", nullable = false, length = 500)
    private String imgLabelCloseup;

    @Column(name = "model_3d_url", length = 500)
    private String model3dUrl;

    @Column(name = "height_cm", nullable = false)
    private double heightCm;

    @Column(name = "diameter_cm", nullable = false)
    private double diameterCm;

    @Column(name = "weight_grams", nullable = false)
    private int weightGrams;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @PrePersist
    public void prePersist() {
        if (id == null) id = "prod-" + UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBeachId() { return beachId; }
    public void setBeachId(String beachId) { this.beachId = beachId; }
    public ProductType getProductType() { return productType; }
    public void setProductType(ProductType productType) { this.productType = productType; }
    public String getBeachName() { return beachName; }
    public void setBeachName(String beachName) { this.beachName = beachName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getWaterType() { return waterType; }
    public void setWaterType(String waterType) { this.waterType = waterType; }
    public String getCategoryTag() { return categoryTag; }
    public void setCategoryTag(String categoryTag) { this.categoryTag = categoryTag; }
    public String getHighlightTag() { return highlightTag; }
    public void setHighlightTag(String highlightTag) { this.highlightTag = highlightTag; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }
    public String getGlassFinish() { return glassFinish; }
    public void setGlassFinish(String glassFinish) { this.glassFinish = glassFinish; }
    public String getEditionNumber() { return editionNumber; }
    public void setEditionNumber(String editionNumber) { this.editionNumber = editionNumber; }
    public int getTotalBatchQuantity() { return totalBatchQuantity; }
    public void setTotalBatchQuantity(int totalBatchQuantity) { this.totalBatchQuantity = totalBatchQuantity; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public boolean isLimitedEdition() { return isLimitedEdition; }
    public void setLimitedEdition(boolean limitedEdition) { isLimitedEdition = limitedEdition; }
    public boolean isBestSeller() { return isBestSeller; }
    public void setBestSeller(boolean bestSeller) { isBestSeller = bestSeller; }
    public boolean isNewRelease() { return isNewRelease; }
    public void setNewRelease(boolean newRelease) { isNewRelease = newRelease; }
    public String getSensoryTop() { return sensoryTop; }
    public void setSensoryTop(String sensoryTop) { this.sensoryTop = sensoryTop; }
    public String getSensoryHeart() { return sensoryHeart; }
    public void setSensoryHeart(String sensoryHeart) { this.sensoryHeart = sensoryHeart; }
    public String getSensoryBase() { return sensoryBase; }
    public void setSensoryBase(String sensoryBase) { this.sensoryBase = sensoryBase; }
    public String getSandOrigin() { return sandOrigin; }
    public void setSandOrigin(String sandOrigin) { this.sandOrigin = sandOrigin; }
    public String getSandColor() { return sandColor; }
    public void setSandColor(String sandColor) { this.sandColor = sandColor; }
    public String getSandGranulometry() { return sandGranulometry; }
    public void setSandGranulometry(String sandGranulometry) { this.sandGranulometry = sandGranulometry; }
    public String getSandCollectionDate() { return sandCollectionDate; }
    public void setSandCollectionDate(String sandCollectionDate) { this.sandCollectionDate = sandCollectionDate; }
    public String getStory() { return story; }
    public void setStory(String story) { this.story = story; }
    public String getBottleImage() { return bottleImage; }
    public void setBottleImage(String bottleImage) { this.bottleImage = bottleImage; }
    public String getImgPrimary() { return imgPrimary; }
    public void setImgPrimary(String imgPrimary) { this.imgPrimary = imgPrimary; }
    public String getImgSecondary() { return imgSecondary; }
    public void setImgSecondary(String imgSecondary) { this.imgSecondary = imgSecondary; }
    public String getImgSensory() { return imgSensory; }
    public void setImgSensory(String imgSensory) { this.imgSensory = imgSensory; }
    public String getImgLabelCloseup() { return imgLabelCloseup; }
    public void setImgLabelCloseup(String imgLabelCloseup) { this.imgLabelCloseup = imgLabelCloseup; }
    public String getModel3dUrl() { return model3dUrl; }
    public void setModel3dUrl(String model3dUrl) { this.model3dUrl = model3dUrl; }
    public double getHeightCm() { return heightCm; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }
    public double getDiameterCm() { return diameterCm; }
    public void setDiameterCm(double diameterCm) { this.diameterCm = diameterCm; }
    public int getWeightGrams() { return weightGrams; }
    public void setWeightGrams(int weightGrams) { this.weightGrams = weightGrams; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
