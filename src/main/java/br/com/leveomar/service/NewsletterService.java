package br.com.leveomar.service;

import br.com.leveomar.domain.NewsletterSubscriber;
import br.com.leveomar.dto.AdminDtos.NewsletterSubscriberResponse;
import br.com.leveomar.repository.NewsletterSubscriberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class NewsletterService {

    private final NewsletterSubscriberRepository repository;

    public NewsletterService(NewsletterSubscriberRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public NewsletterSubscriberResponse subscribe(String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        NewsletterSubscriber sub = repository.findByEmailIgnoreCase(normalized)
                .orElseGet(() -> {
                    NewsletterSubscriber s = new NewsletterSubscriber();
                    s.setEmail(normalized);
                    return repository.save(s);
                });
        return new NewsletterSubscriberResponse(sub.getId(), sub.getEmail(), sub.getSubscribedAt());
    }

    @Transactional(readOnly = true)
    public List<NewsletterSubscriberResponse> listAll() {
        return repository.findAllByOrderBySubscribedAtDesc().stream()
                .map(s -> new NewsletterSubscriberResponse(s.getId(), s.getEmail(), s.getSubscribedAt()))
                .toList();
    }
}
