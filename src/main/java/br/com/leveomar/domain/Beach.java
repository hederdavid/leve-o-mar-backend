package br.com.leveomar.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "beaches")
public class Beach {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String slug;

    @Column(nullable = false, length = 120)
    private String city;

    @Column(nullable = false, length = 80)
    private String state;

    @Column(nullable = false, length = 4)
    private String uf;

    @Column(nullable = false, length = 40)
    private String region;

    @Column(nullable = false)
    private double lat;

    @Column(nullable = false)
    private double lng;

    @Column(name = "water_type", nullable = false, length = 80)
    private String waterType;

    @Column(nullable = false, length = 300)
    private String headline;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String history;

    @Column(name = "curiosities_json", nullable = false, columnDefinition = "TEXT")
    private String curiositiesJson = "[]";

    @Column(name = "cover_image", nullable = false, length = 500)
    private String coverImage;

    @Column(name = "gallery_images_json", nullable = false, columnDefinition = "TEXT")
    private String galleryImagesJson = "[]";

    @Column(name = "water_color", nullable = false, length = 150)
    private String waterColor;

    @Column(name = "sand_texture", nullable = false, length = 200)
    private String sandTexture;

    @Column(name = "aroma_profile_json", nullable = false, columnDefinition = "TEXT")
    private String aromaProfileJson = "[]";

    @Column(name = "temperature_avg", nullable = false, length = 30)
    private String temperatureAvg;

    @Column(nullable = false)
    private boolean featured;

    @Column(nullable = false)
    private boolean active = true;

    @PrePersist
    public void prePersist() {
        if (id == null) id = "beach-" + UUID.randomUUID();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public String getWaterType() { return waterType; }
    public void setWaterType(String waterType) { this.waterType = waterType; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getHistory() { return history; }
    public void setHistory(String history) { this.history = history; }
    public String getCuriositiesJson() { return curiositiesJson; }
    public void setCuriositiesJson(String curiositiesJson) { this.curiositiesJson = curiositiesJson; }
    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
    public String getGalleryImagesJson() { return galleryImagesJson; }
    public void setGalleryImagesJson(String galleryImagesJson) { this.galleryImagesJson = galleryImagesJson; }
    public String getWaterColor() { return waterColor; }
    public void setWaterColor(String waterColor) { this.waterColor = waterColor; }
    public String getSandTexture() { return sandTexture; }
    public void setSandTexture(String sandTexture) { this.sandTexture = sandTexture; }
    public String getAromaProfileJson() { return aromaProfileJson; }
    public void setAromaProfileJson(String aromaProfileJson) { this.aromaProfileJson = aromaProfileJson; }
    public String getTemperatureAvg() { return temperatureAvg; }
    public void setTemperatureAvg(String temperatureAvg) { this.temperatureAvg = temperatureAvg; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
