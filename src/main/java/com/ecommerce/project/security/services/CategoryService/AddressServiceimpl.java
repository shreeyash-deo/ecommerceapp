package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Address;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDto;
import com.ecommerce.project.repositories.AddressRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressServiceimpl implements AddressService {
    @Autowired
    AddressRepository addressRepository;
    @Autowired
    ModelMapper modelMapper;
    @Override
    public AddressDto createAddress(AddressDto addressDto, User user) {
        Address address=modelMapper.map(addressDto,Address.class);
        List<Address> addressesList=user.getAddresses();
        addressesList.add(address);
        user.setAddresses(addressesList);
        address.setUser(user);
        addressRepository.save(address);
        return modelMapper.map(address,AddressDto.class);
    }

    @Override
    public List<AddressDto> getAllAddress() {
        List<Address> addresses=addressRepository.findAll();
        List<AddressDto> addressDtoList=addresses.stream()
                .map(adress->modelMapper.map(adress,AddressDto.class))
                .toList();
        return addressDtoList;
    }

    @Override
    public AddressDto getAddressById(long address) {
        Address address1=addressRepository.findById(address)
                .orElseThrow(()-> new ResourceNotFoundException("Address","adressid",address));
        return modelMapper.map(address1,AddressDto.class);

    }

    @Override
    public List<AddressDto> getAddressByUser(User user) {
        List<Address> addresses=user.getAddresses();
        List<AddressDto> addressDtoList=addresses.stream()
                .map(address -> modelMapper.map(address,AddressDto.class))
                .toList();
        return addressDtoList;
    }

    @Override
    public AddressDto updateAddress(long addressid, AddressDto addressDto, User user) {
        Address address1=addressRepository.findById(addressid)
                .orElseThrow(()-> new ResourceNotFoundException("Address","adressid",addressid));
        if(!address1.getUser().getUserId().equals(user.getUserId())){
            throw new ResourceNotFoundException("Address","user",address1.getAdressId());
        }
        address1.setCity(addressDto.getCity());
        address1.setState(addressDto.getState());
        address1.setPincode(addressDto.getPincode());
        address1.setBuildingName(addressDto.getBuildingName());
        address1.setCountry(addressDto.getCountry());
        Address updatedAddress=addressRepository.save(address1);
        return modelMapper.map(updatedAddress,AddressDto.class);
    }

    @Override
    public AddressDto delteAddress(long addressid, User user) {
        Address address=addressRepository.findById(addressid)
                .orElseThrow(()-> new ResourceNotFoundException("Address","adressid",addressid));
        if(!address.getUser().getUserId().equals(user.getUserId())) {
            throw new ResourceNotFoundException("Address", "user", address.getAdressId());
        }
        addressRepository.delete(address);
        return modelMapper.map(address,AddressDto.class);
    }
}
