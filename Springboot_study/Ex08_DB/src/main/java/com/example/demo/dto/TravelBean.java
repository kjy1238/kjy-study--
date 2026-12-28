package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Range;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class TravelBean {

    private int num;

    @NotEmpty(message = "이름은 필수 입력 사항입니다.")
    private String name;

    //@Min(value = 10, message = "나이는 10살~100살로 작성해야합니다.")
    //@Max(value = 100, message = "나이는 10살~100살로 작성해야합니다.")
    @Range(min = 10, max = 100)
    private int age;

    @NotEmpty(message = "관심지역은 1개 이상")
    private String area;

    @NotEmpty(message = "원하는 여행 타입을 선택해 주세요.")
    private String style;

    @NotEmpty(message = "원하는 가격대를 선택하세요")
    private String price;
}
/*
pom.xml에 NotEmty 어노테이션 설정하는 코드 적어 놓기 | notion에 정리하기
*/
