package com.example.demo.mapper;

import com.example.demo.dto.FootballDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface FootballMapper {
    int insertFootball(FootballDto fDto);
    List<FootballDto> selectAll(Map<String,Object> params);
    FootballDto selectNum(int num);
    void updateFootball(FootballDto fDto);
    void deleteFootball(int num);

    int getCount(Map<String,Object> params);
}
