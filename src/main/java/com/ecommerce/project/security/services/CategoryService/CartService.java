package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.payload.CartDto;

public interface CartService {
     CartDto addProductToCart(Long productId, Integer quantity);
}
