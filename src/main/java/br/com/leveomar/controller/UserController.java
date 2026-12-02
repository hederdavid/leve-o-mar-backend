package br.com.leveomar.controller;

import br.com.leveomar.dto.AuthDtos.*;
import br.com.leveomar.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping
    public UserResponse updateProfile(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return userService.updateProfile(principal.getUsername(), request);
    }

    @GetMapping("/addresses")
    public List<AddressResponse> listAddresses(@AuthenticationPrincipal UserDetails principal) {
        return userService.listAddresses(principal.getUsername());
    }

    @PostMapping("/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse createAddress(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody AddressRequest request
    ) {
        return userService.createAddress(principal.getUsername(), request);
    }

    @PutMapping("/addresses/{addressId}")
    public AddressResponse updateAddress(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String addressId,
            @Valid @RequestBody AddressRequest request
    ) {
        return userService.updateAddress(principal.getUsername(), addressId, request);
    }

    @PatchMapping("/addresses/{addressId}/default")
    public List<AddressResponse> setDefaultAddress(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String addressId
    ) {
        return userService.setDefaultAddress(principal.getUsername(), addressId);
    }

    @DeleteMapping("/addresses/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAddress(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String addressId
    ) {
        userService.deleteAddress(principal.getUsername(), addressId);
    }

    @GetMapping("/passport")
    public PassportResponse getPassport(@AuthenticationPrincipal UserDetails principal) {
        return userService.getPassport(principal.getUsername());
    }
}
