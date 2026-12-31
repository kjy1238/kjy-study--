package com.example.demo.mapper;

import com.example.demo.dto.ProductDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProductsMapper {
    void insertProduct(ProductDto pDto);
    List<ProductDto> selectAll(Map<String,Object> params);
    int getCount(Map<String,Object> params);
    ProductDto selectNum(int num);
    void updateProduct(ProductDto pDto);
    void deleteProduct(int num);
}
