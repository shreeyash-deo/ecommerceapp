package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.repositories.CartItemRepository;
import com.ecommerce.project.repositories.CartRepository;
import com.ecommerce.project.repositories.ProductRepository;
import com.ecommerce.project.util.AuthUtil;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CartServiceImpl implements CartService {
    @Autowired
    CartRepository cartRepository;
    @Autowired
    AuthUtil authUtil;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    CartItemRepository cartItemRepository;
    @Autowired
    ModelMapper modelMapper;
    @Override
    public CartDto addProductToCart(Long productId, Integer quantity) {
          Cart cart=createCart();
        Product product=productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));
        CartItem cartItem=cartItemRepository.findCartItemByProductIdAndCartId(cart.getCartId(),productId);
        if(cartItem!=null){
            throw new APIException("Product"+product.getProductName()+"already exists in the cart");
        }
        if(product.getQuantity()==0){
            throw new APIException(product.getProductName() +"is not available");
        }
        if(product.getQuantity()<quantity){
            throw new APIException("pls make an order of the"+product.getProductName()+"less then or equal to the quantity "+product.getQuantity());
        }
        CartItem newCartItem=new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setCart(cart);
        newCartItem.setQuantity(quantity);
        newCartItem.setDiscount(product.getDiscount());
        newCartItem.setProductPrice(product.getSpecialPrice());
        cartItemRepository.save(newCartItem);
        product.setQuantity(product.getQuantity());
        cart.setTotalPrice(cart.getTotalPrice()+(product.getSpecialPrice()*quantity));
       Cart updatedcart= cartRepository.save(cart);
        List<CartItem> cartItems=cartItemRepository.findCartItemByCartId(updatedcart.getCartId());
        CartDto cartDto= modelMapper.map(cart,CartDto.class);
        Stream<ProductDto> productDtoStream=cartItems.stream().map(item->{
            ProductDto map=modelMapper.map(item.getProduct(),ProductDto.class);
            map.setQuantity(item.getQuantity());
            return map;
        });
        cartDto.setProductDtos(productDtoStream.toList());
        return cartDto;
    }

    @Override
    public List<CartDto> getAllCarts() {
        List<Cart> carts=cartRepository.findAll();
        if(carts.isEmpty()){
            throw new APIException("No cart exists");
        }
        List<CartDto> cartDtos=carts.stream().
                map(cart -> {
                    CartDto cartdto = modelMapper.map(cart, CartDto.class);
                    List<ProductDto> productDtos=cart.getCartItems().stream()
                            .map(p-> modelMapper.map(p.getProduct(),ProductDto.class))
                            .collect(Collectors.toList()) ;
                    cartdto.setProductDtos(productDtos);
                    return cartdto;
                }).toList();
        return cartDtos;
    }

    @Override
    public CartDto getCart(String emailId, Long cartID) {
        Cart cart=cartRepository.findCartByEmailAndCartId(emailId,cartID);
        if(cart==null){
            throw new ResourceNotFoundException("Cart","CartId",cartID);
        }
        CartDto cartDto=modelMapper.map(cart,CartDto.class);
        cart.getCartItems().forEach(cartItem -> cartItem.getProduct().setQuantity(cartItem.getQuantity()));
        List<ProductDto> productDtos=cart.getCartItems().stream()
                .map(pro-> modelMapper.map(pro.getProduct(),ProductDto.class))
                .toList();
        cartDto.setProductDtos(productDtos);
        return cartDto;
    }

    private  Cart createCart(){
        Cart userCart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
        if(userCart!=null){
            return userCart;
        }
        Cart cart=new Cart();
        cart.setTotalPrice(0.0);
        cart.setUser(authUtil.loggedInUser());
        return cartRepository.save(cart);
    }
}
