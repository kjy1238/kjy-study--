package com.example.demo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FootballDto {

    private int num;

    @NotEmpty(message = "id 입력 누락")
    private String id;

    @NotEmpty(message = "pw 입력 누락")
    private String pw;

    @NotEmpty(message = "우승예상국가 입력 누락")
    private String win;

    @NotEmpty(message = "16강예상국가 입력 누락")
    private String round16;

}
