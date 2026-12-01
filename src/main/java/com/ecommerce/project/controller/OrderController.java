package com.ecommerce.project.controller;

import com.ecommerce.project.model.Order;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.OrderDto;
import com.ecommerce.project.payload.OrderItemDto;
import com.ecommerce.project.payload.OrderRequestDto;
import com.ecommerce.project.security.services.CategoryService.OrderService;
import com.ecommerce.project.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {
    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private OrderService orderService;
    @PostMapping("/order/users/payments/{paymentMethod}")
    public ResponseEntity<OrderDto> orderProducts(@PathVariable String paymentMethod, @RequestBody OrderRequestDto orderRequestDto){
        String emailId=authUtil.loggedInEmail();
        OrderDto orderDto= orderService.placeorder(emailId,
                orderRequestDto.getAddressId(),
                paymentMethod,
                orderRequestDto.getPgName(),
                orderRequestDto.getPgPaymentId(),
                orderRequestDto.getPgStatus(),
                orderRequestDto.getPgResponseMessage());
        return new ResponseEntity<>(orderDto, HttpStatus.CREATED);
    }
}
