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
public class StudentAIDTO {
    private int num;

    @NotEmpty(message = "이름을 작성하세요.")
    private String name;

    @NotEmpty(message = "학년 선택을 하세요.")
    private String grade;

    @NotEmpty(message = "구독중인 AI를 1개이상 선택하세요.")
    private String subscription;

    @NotEmpty(message = "AI 사용시간을 선택하세요.")
    private String time;
}
