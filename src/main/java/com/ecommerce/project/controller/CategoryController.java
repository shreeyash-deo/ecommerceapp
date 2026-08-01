package com.ecommerce.project.controller;

import com.ecommerce.project.config.AppConstonts;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.security.services.CategoryService.CategoryService;
import com.ecommerce.project.security.services.CategoryService.CategoryServiceimpl;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class CategoryController  {
    private CategoryServiceimpl categoryservice;
    public  CategoryController(CategoryService categoryService){
        this.categoryservice= (CategoryServiceimpl) categoryService;
    }
      @GetMapping("/api/public/categories")
    public ResponseEntity<CategoryResponse> getAllCategories(
            @RequestParam (name = "pageNumber" ,defaultValue = AppConstonts.PAGE_NUMBER ,required = false)  Integer pageNumber,
            @RequestParam(name = "pageSize" ,defaultValue = AppConstonts.PAGE_SIZE ,required = false) Integer pageSize,
            @RequestParam(name = "sortOrder",defaultValue = AppConstonts.SORT_DIR,required = false)String sortOrder,
            @RequestParam(name = "sortBy",defaultValue = AppConstonts.SORT_CATEGORIES_BY,required = false)String sortBy){
          CategoryResponse allCategories = categoryservice.getAllCategories(pageNumber,pageSize,sortBy,sortOrder);
          return new  ResponseEntity<>(allCategories,HttpStatus.OK);
    }
    @PostMapping("/api/public/categories")
    public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
       CategoryDTO categoryDTO1= categoryservice.createCategory(categoryDTO);
        return new ResponseEntity<>(categoryDTO1,HttpStatus.CREATED);
    }
    @DeleteMapping("/api/admin/categories/{categoryId}")
        public ResponseEntity<CategoryDTO> deleteCategory(@PathVariable Long categoryId) {
          CategoryDTO status = categoryservice.delteCategory(categoryId);
          return new ResponseEntity<>(status, HttpStatus.OK);
        }
      @PutMapping("/api/public/categories/{categoryId}")
    public ResponseEntity<CategoryDTO> updateCategory(@RequestBody CategoryDTO categoryDTO
                                                  ,@PathVariable Long categoryId){
            CategoryDTO savedCategory=categoryservice.updateCategroy(categoryDTO,categoryId);
             return new ResponseEntity<>(savedCategory,HttpStatus.OK);
      }
    }

