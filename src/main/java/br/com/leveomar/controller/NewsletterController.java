package br.com.leveomar.controller;

import br.com.leveomar.dto.AdminDtos.NewsletterSubscribeRequest;
import br.com.leveomar.dto.AdminDtos.NewsletterSubscriberResponse;
import br.com.leveomar.service.NewsletterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/newsletter")
public class NewsletterController {

    private final NewsletterService newsletterService;

    public NewsletterController(NewsletterService newsletterService) {
        this.newsletterService = newsletterService;
    }

    @PostMapping("/subscribe")
    @ResponseStatus(HttpStatus.CREATED)
    public NewsletterSubscriberResponse subscribe(@Valid @RequestBody NewsletterSubscribeRequest request) {
        return newsletterService.subscribe(request.email());
    }
}
