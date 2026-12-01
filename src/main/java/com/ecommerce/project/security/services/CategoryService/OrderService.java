package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.payload.OrderDto;

public interface OrderService {
    OrderDto placeorder(String emailId, Long addressId, String paymentMethod, String pgName, String pgPaymentId, String pgStatus, String pgResponseMessage);
}
