package com.example.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Valid
public class ProductDto {
    private int num;
    @Size(min = 3, max = 10, message = "상품명은 최소 3자리 최대 10자리 입니다.")
    private String name;

    private String company;

    private int stock;

    @Min(value = 3000, message = "가격은 최소 3000원 이상입니다.")
    private int price;

    @Size(min = 3, max = 10, message = "상품 설명은 최소 3자리 최대 10자리 입니다.")
    private String contents;

    private int point;

    private String inputdate;

    private String image;//파일명 : a.jpg

    private MultipartFile file;// a.jpg 파일 정보

    private String category;

    private String upload;
}
