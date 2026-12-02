package br.com.leveomar.service;

import br.com.leveomar.domain.Beach;
import br.com.leveomar.dto.BeachDtos.AdminBeachRequest;
import br.com.leveomar.dto.BeachDtos.BeachResponse;
import br.com.leveomar.exception.ConflictException;
import br.com.leveomar.exception.NotFoundException;
import br.com.leveomar.repository.BeachRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class BeachService {

    private final BeachRepository beachRepository;
    private final DtoMapper mapper;

    public BeachService(BeachRepository beachRepository, DtoMapper mapper) {
        this.beachRepository = beachRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<BeachResponse> getAllActive() {
        return beachRepository.findByActiveTrueOrderByFeaturedDescNameAsc().stream()
                .map(mapper::toBeachResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BeachResponse> getAllAdmin() {
        return beachRepository.findAll().stream()
                .map(mapper::toBeachResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BeachResponse> getFeatured() {
        return beachRepository.findByActiveTrueAndFeaturedTrueOrderByNameAsc().stream()
                .map(mapper::toBeachResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BeachResponse getById(String id) {
        Beach beach = beachRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Praia não encontrada com o ID: " + id));
        return mapper.toBeachResponse(beach);
    }

    @Transactional(readOnly = true)
    public BeachResponse getBySlug(String slug) {
        Beach beach = beachRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Praia não encontrada com o slug: " + slug));
        return mapper.toBeachResponse(beach);
    }

    @Transactional
    public BeachResponse createBeach(AdminBeachRequest req) {
        String slug = buildUniqueSlug(req.slug(), req.name() + "-" + req.uf(), null);
        Beach b = new Beach();
        applyRequest(b, req, slug);
        return mapper.toBeachResponse(beachRepository.save(b));
    }

    @Transactional
    public BeachResponse updateBeach(String id, AdminBeachRequest req) {
        Beach b = beachRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Praia não encontrada com o ID: " + id));
        String slug = buildUniqueSlug(req.slug(), req.name() + "-" + req.uf(), b.getId());
        applyRequest(b, req, slug);
        return mapper.toBeachResponse(beachRepository.save(b));
    }

    @Transactional
    public void deactivateBeach(String id) {
        Beach b = beachRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Praia não encontrada com o ID: " + id));
        b.setActive(false);
        beachRepository.save(b);
    }

    private void applyRequest(Beach b, AdminBeachRequest req, String slug) {
        b.setName(req.name().trim());
        b.setSlug(slug);
        b.setCity(req.city().trim());
        b.setState(req.state().trim());
        b.setUf(req.uf().trim().toUpperCase());
        b.setRegion(req.region().trim());
        b.setLat(req.lat());
        b.setLng(req.lng());
        b.setWaterType(req.waterType().trim());
        b.setHeadline(req.headline().trim());
        b.setDescription(req.description().trim());
        b.setHistory(req.history().trim());
        b.setCuriositiesJson(mapper.toJson(req.curiosities()));
        b.setCoverImage(req.coverImage().trim());
        b.setGalleryImagesJson(mapper.toJson(req.galleryImages()));
        b.setWaterColor(req.waterColor().trim());
        b.setSandTexture(req.sandTexture().trim());
        b.setAromaProfileJson(mapper.toJson(req.aromaProfile()));
        b.setTemperatureAvg(req.temperatureAvg().trim());
        b.setFeatured(req.featured());
        b.setActive(req.active() == null || req.active());
    }

    private String buildUniqueSlug(String providedSlug, String fallbackSource, String currentId) {
        String base = slugify((providedSlug != null && !providedSlug.isBlank()) ? providedSlug : fallbackSource);
        var existing = beachRepository.findBySlug(base);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new ConflictException("Já existe uma praia com o slug: " + base);
        }
        return base;
    }

    private String slugify(String input) {
        String norm = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        return norm.isBlank() ? "praia" : norm;
    }
}
