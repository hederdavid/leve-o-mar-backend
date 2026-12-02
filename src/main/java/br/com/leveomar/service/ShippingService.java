package br.com.leveomar.service;

import br.com.leveomar.dto.OrderDtos.ShippingAddressInfoDto;
import br.com.leveomar.dto.OrderDtos.ShippingCalculationResponse;
import br.com.leveomar.dto.OrderDtos.ShippingOptionDto;
import br.com.leveomar.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

@Service
public class ShippingService {

    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("79.90");

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public ShippingService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(2500))
                .build();
    }

    public ShippingCalculationResponse calculateByCep(String cep) {
        String cleanCep = cep == null ? "" : cep.replaceAll("\\D", "");
        if (cleanCep.length() != 8) {
            throw new BusinessException("CEP inválido. Por favor, digite 8 números.");
        }

        String formattedCep = cleanCep.substring(0, 5) + "-" + cleanCep.substring(5);
        String street = "";
        String neighborhood = "";
        String city = "";
        String state = estimateUfFromCepPrefix(cleanCep);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://viacep.com.br/ws/" + cleanCep + "/json/"))
                    .timeout(Duration.ofMillis(3000))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode node = objectMapper.readTree(response.body());
                if (node.has("erro") && node.get("erro").asBoolean(false)) {
                    throw new BusinessException("CEP não localizado nas agências postais. Verifique o número informado.");
                }
                if (node.hasNonNull("cep")) formattedCep = node.get("cep").asText();
                if (node.hasNonNull("logradouro")) street = node.get("logradouro").asText();
                if (node.hasNonNull("bairro")) neighborhood = node.get("bairro").asText();
                if (node.hasNonNull("localidade")) city = node.get("localidade").asText();
                if (node.hasNonNull("uf")) state = node.get("uf").asText();
            }
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ignored) {
            if (city.isBlank()) city = "Sua Região";
        }

        if (city.isBlank()) {
            city = "Sua Região";
        }

        return new ShippingCalculationResponse(
                new ShippingAddressInfoDto(formattedCep, street, neighborhood, city, state),
                buildShippingOptions(state)
        );
    }

    public ShippingOptionDto resolveOptionForState(String optionId, String uf) {
        List<ShippingOptionDto> options = buildShippingOptions(uf);
        return options.stream()
                .filter(o -> o.id().equalsIgnoreCase(optionId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Modalidade de frete inválida: " + optionId));
    }

    public List<ShippingOptionDto> buildShippingOptions(String uf) {
        String region = getRegionFromUf(uf);
        return switch (region) {
            case "sudeste" -> List.of(
                    new ShippingOptionDto("pac-seguro", "Entrega Padrão Marítima (PAC Protegido)", "Correios com Seguro Vidro", new BigDecimal("18.90"), 4, true),
                    new ShippingOptionDto("sedex-expresso", "Sedex Expresso Brisa", "Sedex Direto com Embalagem Antichoque", new BigDecimal("32.50"), 2, true),
                    new ShippingOptionDto("loggi-eco", "Transportadora Especial Frágil Eco", "Jadlog Blue Antichoque", new BigDecimal("24.90"), 3, true)
            );
            case "sul" -> List.of(
                    new ShippingOptionDto("pac-seguro", "Entrega Padrão Marítima (PAC Protegido)", "Correios com Seguro Vidro", new BigDecimal("23.90"), 5, true),
                    new ShippingOptionDto("sedex-expresso", "Sedex Expresso Brisa", "Sedex Direto com Embalagem Antichoque", new BigDecimal("38.90"), 2, true),
                    new ShippingOptionDto("loggi-eco", "Transportadora Especial Frágil Eco", "Jadlog Blue Antichoque", new BigDecimal("28.50"), 4, true)
            );
            case "centro-oeste" -> List.of(
                    new ShippingOptionDto("pac-seguro", "Entrega Padrão Marítima (PAC Protegido)", "Correios com Seguro Vidro", new BigDecimal("27.90"), 6, true),
                    new ShippingOptionDto("sedex-expresso", "Sedex Expresso Brisa", "Sedex Direto com Embalagem Antichoque", new BigDecimal("44.90"), 3, true),
                    new ShippingOptionDto("loggi-eco", "Transportadora Especial Frágil Eco", "Jadlog Blue Antichoque", new BigDecimal("33.90"), 5, true)
            );
            case "nordeste" -> List.of(
                    new ShippingOptionDto("pac-seguro", "Entrega Padrão Marítima (PAC Protegido)", "Correios com Seguro Vidro", new BigDecimal("29.90"), 7, true),
                    new ShippingOptionDto("sedex-expresso", "Sedex Expresso Brisa", "Sedex Direto com Embalagem Antichoque", new BigDecimal("49.90"), 3, true),
                    new ShippingOptionDto("loggi-eco", "Transportadora Especial Frágil Eco", "Jadlog Blue Antichoque", new BigDecimal("36.50"), 5, true)
            );
            default -> List.of(
                    new ShippingOptionDto("pac-seguro", "Entrega Padrão Marítima (PAC Protegido)", "Correios com Seguro Vidro", new BigDecimal("36.90"), 9, true),
                    new ShippingOptionDto("sedex-expresso", "Sedex Expresso Brisa", "Sedex Direto com Embalagem Antichoque", new BigDecimal("62.90"), 4, true),
                    new ShippingOptionDto("loggi-eco", "Transportadora Especial Frágil Eco", "Jadlog Blue Antichoque", new BigDecimal("45.00"), 6, true)
            );
        };
    }

    private String getRegionFromUf(String uf) {
        String cleanUf = uf == null ? "SP" : uf.trim().toUpperCase(Locale.ROOT);
        if (List.of("SP", "RJ", "MG", "ES").contains(cleanUf)) return "sudeste";
        if (List.of("PR", "SC", "RS").contains(cleanUf)) return "sul";
        if (List.of("DF", "GO", "MT", "MS").contains(cleanUf)) return "centro-oeste";
        if (List.of("BA", "SE", "AL", "PE", "PB", "RN", "CE", "PI", "MA").contains(cleanUf)) return "nordeste";
        return "norte";
    }

    private String estimateUfFromCepPrefix(String cleanCep) {
        int prefix = Integer.parseInt(cleanCep.substring(0, 2));
        if (prefix >= 1 && prefix <= 19) return "SP";
        if (prefix >= 20 && prefix <= 28) return "RJ";
        if (prefix == 29) return "ES";
        if (prefix >= 30 && prefix <= 39) return "MG";
        if (prefix >= 40 && prefix <= 48) return "BA";
        if (prefix == 49) return "SE";
        if (prefix >= 50 && prefix <= 56) return "PE";
        if (prefix == 57) return "AL";
        if (prefix == 58) return "PB";
        if (prefix == 59) return "RN";
        if (prefix >= 60 && prefix <= 63) return "CE";
        if (prefix == 64) return "PI";
        if (prefix == 65) return "MA";
        if (prefix >= 66 && prefix <= 68) return "PA";
        if (prefix == 69) return "AM";
        if (prefix >= 70 && prefix <= 73) return "DF";
        if (prefix >= 74 && prefix <= 76) return "GO";
        if (prefix == 77) return "TO";
        if (prefix == 78) return "MT";
        if (prefix == 79) return "MS";
        if (prefix >= 80 && prefix <= 87) return "PR";
        if (prefix >= 88 && prefix <= 89) return "SC";
        if (prefix >= 90 && prefix <= 99) return "RS";
        return "SP";
    }
}
