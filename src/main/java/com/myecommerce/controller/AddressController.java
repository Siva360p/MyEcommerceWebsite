package com.myecommerce.controller;

import com.myecommerce.dto.AddressDto;
import com.myecommerce.model.Address;
import com.myecommerce.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressDto>> getAddresses(@RequestParam Long userId) {
        List<Address> addresses;
        try {
            addresses = addressService.getAddressesForUser(userId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }

        List<AddressDto> dtos = addresses.stream()
                .map(addressService::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressDto> getAddress(@PathVariable Long addressId) {
        Address address;
        try {
            address = addressService.getAddress(addressId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }

        return ResponseEntity.ok(addressService.toDto(address));
    }

    @PostMapping
    public ResponseEntity<AddressDto> createAddress(@RequestBody AddressDto dto) {
        Address created;
        try {
            created = addressService.addAddress(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
        return ResponseEntity.ok(addressService.toDto(created));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressDto> updateAddress(@RequestParam Long userId,
            @PathVariable Long addressId,
            @RequestBody AddressDto dto) {
        Address updated;
        try {
            updated = addressService.updateAddress(userId, addressId, dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }

        return ResponseEntity.ok(addressService.toDto(updated));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<?> deleteAddress(@RequestParam Long userId, @PathVariable Long addressId) {
        try {
            addressService.deleteAddress(userId, addressId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.noContent().build();
    }
}
