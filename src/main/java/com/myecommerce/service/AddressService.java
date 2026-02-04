package com.myecommerce.service;

import com.myecommerce.dto.AddressDto;
import com.myecommerce.model.Address;
import com.myecommerce.model.User;
import com.myecommerce.repository.AddressRepository;
import com.myecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {
        private final AddressRepository addressRepository;
        private final UserRepository userRepository;

        public List<Address> getAddressesForUser(Long userId) {
                userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));
                return addressRepository.findByUserId(userId);
        }

        public Address addAddress(AddressDto dto) {
                User user = userRepository.findById(dto.getUserId())
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                Address a = Address.builder()
                                .userId(user.getId())
                                .name(dto.getName())
                                .phone(dto.getPhone())
                                .street(dto.getStreet())
                                .city(dto.getCity())
                                .state(dto.getState())
                                .pincode(dto.getPincode())
                                .build();

                return addressRepository.save(a);
        }

        public Address updateAddress(Long userId, Long addressId, AddressDto dto) {
                userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                Address a = addressRepository.findByIdAndUserId(addressId, userId)
                                .orElseThrow(() -> new IllegalArgumentException("Address not found"));

                a.setName(dto.getName());
                a.setPhone(dto.getPhone());
                a.setStreet(dto.getStreet());
                a.setCity(dto.getCity());
                a.setState(dto.getState());
                a.setPincode(dto.getPincode());

                return addressRepository.save(a);
        }

        public void deleteAddress(Long userId, Long addressId) {
                userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                addressRepository.deleteByIdAndUserId(addressId, userId);
        }

        public AddressDto toDto(Address a) {
                return AddressDto.builder()
                                .id(a.getId())
                                .userId(a.getUserId())
                                .name(a.getName())
                                .phone(a.getPhone())
                                .street(a.getStreet())
                                .city(a.getCity())
                                .state(a.getState())
                                .pincode(a.getPincode())
                                .build();
        }

        public Address getAddress(Long addressId) {
                return addressRepository.findById(addressId)
                                .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        }
}
