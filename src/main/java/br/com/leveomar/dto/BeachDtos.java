package br.com.leveomar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class BeachDtos {
    private BeachDtos() {}

    public record CoordinatesDto(double lat, double lng) {}

    public record BeachSensoryDto(
            String waterColor,
            String sandTexture,
            List<String> aromaProfile,
            String temperatureAvg
    ) {}

    public record BeachResponse(
            String id,
            String name,
            String slug,
            String city,
            String state,
            String uf,
            String region,
            CoordinatesDto coordinates,
            String waterType,
            String headline,
            String description,
            String history,
            List<String> curiosities,
            String coverImage,
            List<String> galleryImages,
            BeachSensoryDto sensory,
            boolean featured,
            boolean active
    ) {}

    public record AdminBeachRequest(
            @NotBlank String name,
            String slug,
            @NotBlank String city,
            @NotBlank String state,
            @NotBlank String uf,
            @NotBlank String region,
            @NotNull Double lat,
            @NotNull Double lng,
            @NotBlank String waterType,
            @NotBlank String headline,
            @NotBlank String description,
            @NotBlank String history,
            List<String> curiosities,
            @NotBlank String coverImage,
            List<String> galleryImages,
            @NotBlank String waterColor,
            @NotBlank String sandTexture,
            List<String> aromaProfile,
            @NotBlank String temperatureAvg,
            boolean featured,
            Boolean active
    ) {}
}
