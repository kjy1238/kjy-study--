package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MemberDto {
    @NotEmpty(message = "아이디를 입력하세요.")
    private String id;

    @NotEmpty(message = "이름을 입력하세요.")
    private String name;

    @NotEmpty(message = "비번을 입력하세요.")
    private String password;

    @NotEmpty(message = "성별을 선택하세요.")
    private String gender;

    @NotEmpty(message = "취미를 1개이상 선택하세요.")
    private String hobby;

    @NotEmpty(message = "주소를 입력하세요.")
    private String address;

    @NotNull(message = "적립포인트를 입력하세요.")
    private int mpoint;
}
