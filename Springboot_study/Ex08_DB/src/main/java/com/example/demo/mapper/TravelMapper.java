package com.example.demo.mapper;

import com.example.demo.dto.TravelBean;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface TravelMapper {
    int insertTravel(TravelBean tBean);
    List<TravelBean> TravelAll(Map<String,Object> params);
   void deleteTravel(int num);
    TravelBean selectNum(int num);
    void updateTravel(TravelBean tb);
    int getCount(Map<String,Object> params);
}
