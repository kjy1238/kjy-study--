package com.example.demo.mapper;

import com.example.demo.dto.StudentAIDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentAIMapper {
    void insertStudent(StudentAIDTO sa);
    List<StudentAIDTO> selectAll(Map<String,Object> params);
    void deleteStudentAI(int num);
    StudentAIDTO selectNum(int num);
    void updateStudentAI(StudentAIDTO sd);
    int getCount(Map<String,Object> params);
}
