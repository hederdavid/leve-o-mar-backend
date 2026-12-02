package br.com.leveomar.controller;

import br.com.leveomar.dto.BeachDtos.BeachResponse;
import br.com.leveomar.service.BeachService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/beaches")
public class BeachController {

    private final BeachService beachService;

    public BeachController(BeachService beachService) {
        this.beachService = beachService;
    }

    @GetMapping
    public List<BeachResponse> getAll() {
        return beachService.getAllActive();
    }

    @GetMapping("/featured")
    public List<BeachResponse> getFeatured() {
        return beachService.getFeatured();
    }

    @GetMapping("/{id}")
    public BeachResponse getById(@PathVariable String id) {
        return beachService.getById(id);
    }

    @GetMapping("/slug/{slug}")
    public BeachResponse getBySlug(@PathVariable String slug) {
        return beachService.getBySlug(slug);
    }
}
