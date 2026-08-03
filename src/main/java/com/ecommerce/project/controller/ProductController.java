package com.ecommerce.project.controller;

import com.ecommerce.project.config.AppConstonts;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.payload.ProductResponse;
import com.ecommerce.project.security.services.CategoryService.CategoryService;
import com.ecommerce.project.security.services.CategoryService.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ProductController {
    @Autowired
    ProductService productService;
    @Autowired
    CategoryService categoryService;
    @PostMapping("/admin/categories/{categoryId}/products")
    public ResponseEntity<ProductDto> addProduct(@Valid @RequestBody ProductDto product, @PathVariable Long categoryId)
    {
        ProductDto productDto=productService.addProduct(categoryId,product);
        return new ResponseEntity<>(productDto, HttpStatus.CREATED);
    }
    @GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProducts(
            @RequestParam (name="pageNumber",defaultValue = AppConstonts.PAGE_NUMBER,required = false) Integer pageNUmber,
            @RequestParam(name = "pageSize" ,defaultValue = AppConstonts.PAGE_SIZE ,required = false) Integer pageSize,
            @RequestParam(name = "sortOrder",defaultValue = AppConstonts.SORT_DIR,required = false)String sortOrder,
            @RequestParam(name = "sortBy",defaultValue = AppConstonts.SORT_PRODUCTS_BY,required = false)String sortBy){
        ProductResponse productResponse=productService.getAllProducts(pageNUmber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(productResponse,HttpStatus.OK);
    }
    @GetMapping("/public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponse> getProductByCategory(@PathVariable Long categoryId,
                                                                @RequestParam (name="pageNumber",defaultValue = AppConstonts.PAGE_NUMBER,required = false) Integer pageNUmber,
                                                                @RequestParam(name = "pageSize" ,defaultValue = AppConstonts.PAGE_SIZE ,required = false) Integer pageSize,
                                                                @RequestParam(name = "sortOrder",defaultValue = AppConstonts.SORT_DIR,required = false)String sortOrder,
                                                                @RequestParam(name = "sortBy",defaultValue = AppConstonts.SORT_PRODUCTS_BY,required = false)String sortBy){
        ProductResponse productResponse =productService.searchByCategory(categoryId,pageNUmber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(productResponse,HttpStatus.OK);

    }
    @GetMapping("/public/products/keyword/{Keyword}")
    public ResponseEntity<ProductResponse> getProductByKeyword( @PathVariable String Keyword,
                                                                @RequestParam (name="pageNumber",defaultValue = AppConstonts.PAGE_NUMBER,required = false) Integer pageNUmber,
                                                                @RequestParam(name = "pageSize" ,defaultValue = AppConstonts.PAGE_SIZE ,required = false) Integer pageSize,
                                                                @RequestParam(name = "sortOrder",defaultValue = AppConstonts.SORT_DIR,required = false)String sortOrder,
                                                                @RequestParam(name = "sortBy",defaultValue = AppConstonts.SORT_PRODUCTS_BY,required = false)String sortBy){
       ProductResponse productResponse= productService.searchProductByKeyword(Keyword,pageNUmber,pageSize,sortBy,sortOrder);
       return new ResponseEntity<>(productResponse,HttpStatus.FOUND);
    }
    @PutMapping("/admin/products/{productId}")
    public ResponseEntity<ProductDto> updateProduct(@Valid @RequestBody ProductDto productDto,@PathVariable Long productId){
        ProductDto savedproductDto1=productService.updateProduct(productId,productDto);
        return new ResponseEntity<>(savedproductDto1,HttpStatus.OK);
    }
    @DeleteMapping("/admin/products/{productId}")
    public ResponseEntity<ProductDto> deleteProduct(@PathVariable Long productId){
        ProductDto productDto=productService.deleteProduct(productId);
        return new ResponseEntity<>(productDto,HttpStatus.OK);

    }
    @PutMapping("/products/{productId}/image")
    public ResponseEntity<ProductDto> updateProductImage(@PathVariable Long productId,
                                                         @RequestParam("Image")MultipartFile image) throws IOException {
        ProductDto upadatedProduct= productService.updateProductImage(productId,image);
        return new ResponseEntity<>(upadatedProduct,HttpStatus.OK);
    }

}
