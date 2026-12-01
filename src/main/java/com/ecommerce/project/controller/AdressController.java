package com.ecommerce.project.controller;

import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDto;
import com.ecommerce.project.payload.AddressResponse;
import com.ecommerce.project.security.services.CategoryService.AddressService;
import com.ecommerce.project.security.services.CategoryService.AddressServiceimpl;
import com.ecommerce.project.util.AuthUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController

@RequestMapping("/api")
public class AdressController {
    @Autowired
    AuthUtil authUtil;
    @Autowired
    AddressService addressService;
    @PostMapping("/address")
    public ResponseEntity<AddressDto> postAddress(@Valid @RequestBody AddressDto addressDto){
        User user=authUtil.loggedInUser();
        AddressDto addressDto1=addressService.createAddress(addressDto,user);
        return new ResponseEntity<>(addressDto1, HttpStatus.CREATED);

    }
    @GetMapping("/address")
    public ResponseEntity<List<AddressDto>> getAllAddress(){
        List<AddressDto> addressDtoList=addressService.getAllAddress();
        return new ResponseEntity<>(addressDtoList,HttpStatus.FOUND);
    }
    @GetMapping("/address/{address}")
    public  ResponseEntity<AddressDto> getAdress(@PathVariable long address){
        AddressDto addressDto=addressService.getAddressById(address);
        return new ResponseEntity<>(addressDto,HttpStatus.FOUND);
    }
    @GetMapping("/user/address")
    public ResponseEntity<List<AddressDto>> getUserAddress(){
        User user=authUtil.loggedInUser();
        List<AddressDto> useraddress=addressService.getAddressByUser(user);
        return new ResponseEntity<>(useraddress,HttpStatus.FOUND);
    }
    @PutMapping("address/{addressid}")
    public ResponseEntity<AddressDto> updateAddress(@PathVariable long addressid,@RequestBody AddressDto addressDto){
        User user=authUtil.loggedInUser();
        AddressDto addressDto1=addressService.updateAddress(addressid,addressDto,user);
        return  new ResponseEntity<>(addressDto1,HttpStatus.OK);
    }
    @DeleteMapping("address/{addressid}")
    public ResponseEntity<AddressDto> delteAddress(@PathVariable long addressid){
        User user=authUtil.loggedInUser();
        AddressDto addressDto=addressService.delteAddress(addressid,user);
        return new ResponseEntity<>(addressDto,HttpStatus.OK);

    }
}
