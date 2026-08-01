package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;

import java.util.List;

public interface CategoryService {
     CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder);
     CategoryDTO createCategory(CategoryDTO categoryDTO);

     CategoryDTO delteCategory(Long categoryId);


     CategoryDTO updateCategroy(CategoryDTO categoryDTO, Long categoryId);
}
