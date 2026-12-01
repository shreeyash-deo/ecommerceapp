package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDto;

import java.util.List;

public interface AddressService {

    AddressDto createAddress(AddressDto addressDto, User user);

    List<AddressDto> getAllAddress();

    AddressDto getAddressById(long address);

    List<AddressDto> getAddressByUser(User user);

    AddressDto updateAddress(long addressid,AddressDto addressDto, User user);

    AddressDto delteAddress(long addressid, User user);
}
