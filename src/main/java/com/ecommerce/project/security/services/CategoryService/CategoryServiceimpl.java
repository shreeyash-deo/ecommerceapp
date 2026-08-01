package com.ecommerce.project.security.services.CategoryService;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceimpl implements CategoryService {
    //private List<Category> categories = new ArrayList<>();
    @Autowired
    private CategoryRepository categoryrepository;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Sort sort=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending(): Sort.by(sortBy).descending();
        Pageable pageDetails= PageRequest.of(pageNumber,pageSize,sort);
        Page<Category> categoryPage=categoryrepository.findAll(pageDetails);
        List<Category> cat=categoryPage.getContent();
        if(cat.isEmpty()){
            throw new APIException("no categoris have been created yet");
        }
        List<CategoryDTO> categoryDTOS=cat.stream()
                .map(category -> modelMapper.map(category, CategoryDTO.class))
                .toList();
        CategoryResponse categoryResponse=new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category=modelMapper.map(categoryDTO,Category.class);
        Category categoryfromDb=categoryrepository.findByCategoryName(categoryDTO.getCategoryName());
        if(categoryfromDb!=null){
            throw new APIException("category with the same name "+categoryDTO.getCategoryName()+" already exisits");
        }
        Category savedCategory=categoryrepository.save(category);
        CategoryDTO savedCategoryDto=modelMapper.map(savedCategory,CategoryDTO.class);
        return savedCategoryDto;
    }

    @Override
    public CategoryDTO delteCategory(Long categoryId) {
        Category category=categoryrepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","CategoryId",categoryId));
        CategoryDTO categoryDTO=modelMapper.map(category,CategoryDTO.class);
                categoryrepository.delete(category);

        return categoryDTO;
    }

    @Override
    public CategoryDTO updateCategroy(CategoryDTO categoryDTO, Long categoryId){
        Category savedcategory =modelMapper.map(categoryDTO,Category.class);
         Category savedcategoryDb=categoryrepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","CategoryId",categoryId));
        savedcategory.setCategoryId(categoryId);
        savedcategoryDb=categoryrepository.save(savedcategory);
        CategoryDTO savedcategoryDto=modelMapper.map(savedcategoryDb,CategoryDTO.class);
        return savedcategoryDto;

    }

}
