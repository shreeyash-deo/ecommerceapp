package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.payload.CartDto;

import java.util.List;

public interface CartService {
     CartDto addProductToCart(Long productId, Integer quantity);

     List<CartDto> getAllCarts();

     CartDto getCart(String emailId, Long cartID);
}
