package com.r24253.vbap.address;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressDto(
        @NotBlank @Size(max = 255) String street,
        @NotBlank @Size(max = 255) String city,
        @Size(max = 255) String state,
        @NotBlank @Size(max = 255) String postalCode,
        @NotBlank @Size(max = 255) String country) {

    public static AddressDto from(Address address) {
        if (address == null) {
            return null;
        }
        return new AddressDto(address.getStreet(), address.getCity(), address.getState(),
                address.getPostalCode(), address.getCountry());
    }

    public void applyTo(Address address) {
        address.setStreet(street);
        address.setCity(city);
        address.setState(state);
        address.setPostalCode(postalCode);
        address.setCountry(country);
    }
}
