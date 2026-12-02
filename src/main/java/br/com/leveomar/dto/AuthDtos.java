package br.com.leveomar.dto;

import br.com.leveomar.domain.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "Senha é obrigatória.") String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Nome é obrigatório.") @Size(min = 2, max = 150) String name,
            @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "Senha é obrigatória.") @Size(min = 6, max = 100, message = "A senha deve ter no mínimo 6 caracteres.") String password,
            String phone,
            String cpf
    ) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "Nome é obrigatório.") @Size(min = 2, max = 150) String name,
            String phone,
            String cpf,
            String avatarUrl
    ) {}

    public record AddressRequest(
            String label,
            boolean isDefault,
            @NotBlank(message = "CEP é obrigatório.") String cep,
            @NotBlank(message = "Rua é obrigatória.") String street,
            @NotBlank(message = "Número é obrigatório.") String number,
            String complement,
            @NotBlank(message = "Bairro é obrigatório.") String neighborhood,
            @NotBlank(message = "Cidade é obrigatória.") String city,
            @NotBlank(message = "UF é obrigatória.") @Size(min = 2, max = 10) String state
    ) {}

    public record AddressResponse(
            String id,
            String label,
            boolean isDefault,
            String cep,
            String street,
            String number,
            String complement,
            String neighborhood,
            String city,
            String state
    ) {}

    public record BadgeResponse(
            String id,
            String title,
            String description,
            String category,
            String unlockedAt
    ) {}

    public record UserResponse(
            String id,
            String name,
            String email,
            String phone,
            String cpf,
            String avatarUrl,
            UserRole role,
            Instant createdAt,
            String collectorTier,
            int beachesCount,
            List<BadgeResponse> badges,
            List<AddressResponse> addresses
    ) {}

    public record AuthResponse(
            String token,
            UserResponse user
    ) {}

    public record PassportStampResponse(
            String id,
            String beachId,
            String beachName,
            String state,
            String region,
            BeachDtos.CoordinatesDto coordinates,
            String waterTone,
            String collectedAt,
            String orderNumber,
            String batchNumber
    ) {}

    public record PassportResponse(
            int totalCoastBeaches,
            int collectedCount,
            int percentageExplored,
            List<String> regionsRepresented,
            List<PassportStampResponse> stamps
    ) {}
}
