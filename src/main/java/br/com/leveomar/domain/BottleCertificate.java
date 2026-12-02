package br.com.leveomar.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "bottle_certificates")
public class BottleCertificate {

    @Id
    @Column(length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "certificate_number", nullable = false, unique = true, length = 80)
    private String certificateNumber;

    @Column(name = "beach_name", nullable = false, length = 150)
    private String beachName;

    @Column(nullable = false, length = 80)
    private String state;

    @Column(nullable = false)
    private double lat;

    @Column(nullable = false)
    private double lng;

    @Column(name = "collection_date", nullable = false, length = 80)
    private String collectionDate;

    @Column(name = "batch_number", nullable = false, length = 80)
    private String batchNumber;

    @Column(name = "water_tone", nullable = false, length = 120)
    private String waterTone;

    @Column(name = "tide_condition", nullable = false, length = 120)
    private String tideCondition;

    @Column(name = "dedication_text", columnDefinition = "TEXT")
    private String dedicationText;

    @Column(name = "curator_signature", nullable = false, length = 200)
    private String curatorSignature;

    @PrePersist
    public void prePersist() {
        if (id == null) id = "cert-" + UUID.randomUUID();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public String getCertificateNumber() { return certificateNumber; }
    public void setCertificateNumber(String certificateNumber) { this.certificateNumber = certificateNumber; }
    public String getBeachName() { return beachName; }
    public void setBeachName(String beachName) { this.beachName = beachName; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public String getCollectionDate() { return collectionDate; }
    public void setCollectionDate(String collectionDate) { this.collectionDate = collectionDate; }
    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
    public String getWaterTone() { return waterTone; }
    public void setWaterTone(String waterTone) { this.waterTone = waterTone; }
    public String getTideCondition() { return tideCondition; }
    public void setTideCondition(String tideCondition) { this.tideCondition = tideCondition; }
    public String getDedicationText() { return dedicationText; }
    public void setDedicationText(String dedicationText) { this.dedicationText = dedicationText; }
    public String getCuratorSignature() { return curatorSignature; }
    public void setCuratorSignature(String curatorSignature) { this.curatorSignature = curatorSignature; }
}
