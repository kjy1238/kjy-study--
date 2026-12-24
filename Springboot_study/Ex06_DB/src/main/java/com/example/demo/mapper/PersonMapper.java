package com.example.demo.mapper;

import com.example.demo.dto.PersonDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PersonMapper {

    int insertPerson(PersonDto pDto);
    List<PersonDto> selectAll();
    PersonDto findByNum(int num);
    int updatePerson(PersonDto pDto);
    void deletePerson(int num);
}
