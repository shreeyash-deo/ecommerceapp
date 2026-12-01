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
import jakarta.transaction.Transactional;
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
    @Transactional
    @Override
    public CartDto updateProductQuantityInCart(Long productId, Integer quantity) {
        String emailId=authUtil.loggedInEmail();
        Cart usercart=cartRepository.findCartByEmail(emailId);
        Long cartid=usercart.getCartId();
        Cart cart=cartRepository.findById(cartid).orElseThrow(()->new ResourceNotFoundException("cart","cartid",cartid));
        Product product=productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));
        if(product.getQuantity()==0){
            throw new APIException(product.getProductName() +"is not available");
        }
        if(product.getQuantity()<quantity){
            throw new APIException("pls make an order of the"+product.getProductName()+"less then or equal to the quantity "+product.getQuantity());
        }
        CartItem cartItem=cartItemRepository.findCartItemByProductIdAndCartId(cartid,productId);
        if(cartItem==null){
            throw new APIException("Product"+product.getProductName()+"not available in the cart");
        }
        int newquant=cartItem.getQuantity()+quantity;
        if(newquant<0){
            throw new APIException("THE resulting quant canot be negative");
        }
        if(newquant==0){
            deleteProductFromCart(cartid,productId);
        }
        else {
            cartItem.setProductPrice(product.getSpecialPrice());
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItem.setDiscount(product.getDiscount());
            cart.setTotalPrice(cart.getTotalPrice() + (cartItem.getProductPrice() * quantity));
            cartRepository.save(cart);
        }
        CartItem updatedCartItem=cartItemRepository.save(cartItem);
        if(updatedCartItem.getQuantity()==0){
            cartItemRepository.deleteById(updatedCartItem.getCartItemId());
        }
        CartDto cartDto=modelMapper.map(cart,CartDto.class);
        List<CartItem> cartItems=cart.getCartItems();
        Stream<ProductDto> productDtoSystem=cartItems.stream().map(item->{ProductDto prd=modelMapper.map(item.getProduct(),ProductDto.class);
        prd.setQuantity(item.getQuantity());
        return prd;});
         cartDto.setProductDtos(productDtoSystem.toList());
        return cartDto;
    }
    @Transactional
    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart=cartRepository.findById(cartId).orElseThrow(()->new ResourceNotFoundException("Cart","cartId",cartId));
        CartItem cartItem=cartItemRepository.findCartItemByProductIdAndCartId(cartId,productId);
        if(cartItem==null){
            throw new ResourceNotFoundException("Product","productid",productId);
        }
        cart.setTotalPrice(cart.getTotalPrice()-(cartItem.getProductPrice()*cartItem.getQuantity()));
        cartRepository.save(cart);
        cartItemRepository.deleteCartItemByProductIdAndCartId(cartId,productId);

        return "Product"+cartItem.getProduct().getProductName()+"removed from the cart";
    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {
        Cart cart=cartRepository.findById(cartId).orElseThrow(()->new ResourceNotFoundException("cart","cartid",cartId));
        Product product=productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));
        CartItem cartItem=cartItemRepository.findCartItemByProductIdAndCartId(cartId,productId);
        if(cartItem==null){
            throw new APIException("Product "+ product.getProductName()+" not available in the cart!!!");
        }
        double cartprice=cart.getTotalPrice()-(cartItem.getProductPrice()*cartItem.getQuantity());
        cartItem.setProductPrice(product.getSpecialPrice());
        cart.setTotalPrice(cartprice+(cartItem.getProductPrice()*cartItem.getQuantity()));
        cartItem=cartItemRepository.save(cartItem);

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
