package br.com.leveomar.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "newsletter_subscribers")
public class NewsletterSubscriber {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "subscribed_at", nullable = false)
    private Instant subscribedAt = Instant.now();

    @PrePersist
    public void prePersist() {
        if (id == null) id = "news-" + UUID.randomUUID();
        if (subscribedAt == null) subscribedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Instant getSubscribedAt() { return subscribedAt; }
    public void setSubscribedAt(Instant subscribedAt) { this.subscribedAt = subscribedAt; }
}
