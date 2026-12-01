package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.payload.ProductResponse;
import com.ecommerce.project.repositories.CartItemRepository;
import com.ecommerce.project.repositories.CartRepository;
import com.ecommerce.project.repositories.CategoryRepository;
import com.ecommerce.project.repositories.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    ProductRepository productRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    CartRepository cartRepository;
    @Autowired
    CartService cartService;
    @Autowired
    CartItemRepository cartItemRepository;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    private FileService fileService;
    @Value("${project.image}")
    private String path;

    @Override
    public ProductDto addProduct(Long categoryId, ProductDto productDto) {
        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("cateogry","categoryId",categoryId));
        List<Product> products=productRepository.findByProductNameLikeIgnoreCase(productDto.getProductName());
        if (!products.isEmpty()) {
            throw new APIException("Product already exists");
        }
        Product product1 =modelMapper.map(productDto,Product.class);
            product1.setCategory(category);
            product1.setImage("product.png");
            double specialprice = product1.getPrice() - ((product1.getDiscount() * 0.01) * product1.getPrice());
            product1.setSpecialPrice(specialprice);
            Product savedProduct = productRepository.save(product1);
            return modelMapper.map(savedProduct, ProductDto.class);
        }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Sort sort=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pagedeatails= PageRequest.of(pageNumber,pageSize,sort);
        Page<Product> productPage=productRepository.findAll(pagedeatails);
        List<Product> products=productPage.getContent();
        if(products.isEmpty()){
            throw new APIException("no products have been added yet");
        }
        List<ProductDto> productDtos=products.stream()
                .map(product -> modelMapper.map(product,ProductDto.class))
                .toList();
        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDtos);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        productResponse.setTotalElements(productPage.getTotalElements());
        return productResponse;
    }

    @Override
    public ProductResponse searchByCategory(Long categoryId,Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("cateogry","categoryId",categoryId));
        Sort sort=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pagedeatails= PageRequest.of(pageNumber,pageSize,sort);
        Page<Product> productPage= productRepository.findByCategoryOrderByPriceAsc(category,pagedeatails);
        List<Product> products=productPage.getContent();

        List<ProductDto> productDtos=products.stream()
                .map(product -> modelMapper.map(product,ProductDto.class))
                .toList();
        if(products.isEmpty()){
            throw new APIException(category.getCategoryName() + " category does not have any products");
        }

        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDtos);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        productResponse.setTotalElements(productPage.getTotalElements());
        return productResponse;

    }

    @Override
    public ProductResponse searchProductByKeyword(String keyword,Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Sort sort=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pagedeatails= PageRequest.of(pageNumber,pageSize,sort);
        Page<Product> productPage= productRepository.findByProductNameLikeIgnoreCase('%'+keyword+'%',pagedeatails);
        List<Product> products=productPage.getContent();
        List<ProductDto> productDtos=products.stream()
                .map(product -> modelMapper.map(product,ProductDto.class))
                .toList();
        if(products.isEmpty()){
            throw new APIException("Products not found with keyword: " + keyword);
        }
        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDtos);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        productResponse.setTotalElements(productPage.getTotalElements());
        return productResponse;
    }

    @Override
    public ProductDto updateProduct(Long productId, ProductDto productDto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "productId", productId));
        product.setProductName(productDto.getProductName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setDiscount(productDto.getDiscount());
        product.setQuantity(productDto.getQuantity());
        double specialPrice = productDto.getPrice()
                - (productDto.getPrice() * productDto.getDiscount() / 100);
        product.setSpecialPrice(specialPrice);
        if (productDto.getImage() != null && !productDto.getImage().isBlank()) {
            product.setImage(productDto.getImage());
        }
        Product savedProduct = productRepository.save(product);
         List<Cart> carts=cartRepository.findCartsByProductId(productId);
         List<CartDto> cartDtos=carts.stream().map(cart ->{
                 CartDto cartdto=modelMapper.map(cart,CartDto.class);
                 List<ProductDto> productDtos=cart.getCartItems().stream()
                         .map(p-> modelMapper.map(p.getProduct(),ProductDto.class)).toList();
                 cartdto.setProductDtos(productDtos);
                 return cartdto;
         }).toList();
         cartDtos.forEach(cartDto ->cartService.updateProductInCarts(cartDto.getCartId(),productId));
        return modelMapper.map(savedProduct, ProductDto.class);
    }
    @Override
    public ProductDto deleteProduct(Long productId) {
        Product product=productRepository.findById(productId)
                .orElseThrow(()-> new ResourceNotFoundException("product","productId",productId));
        ProductDto productDto=modelMapper.map(product,ProductDto.class);
        productRepository.delete(product);
        List<Cart> carts=cartRepository.findCartsByProductId(productId);
        carts.forEach(cart -> cartService.deleteProductFromCart(cart.getCartId(),productId));

        return productDto;
    }

    @Override
    public ProductDto updateProductImage(Long productId, MultipartFile image) throws IOException {
        Product productFromDb = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        String fileName = fileService.uploadImage(path, image);
        productFromDb.setImage(fileName);

        Product updatedProduct = productRepository.save(productFromDb);
        return modelMapper.map(updatedProduct,ProductDto.class);

    }


}
