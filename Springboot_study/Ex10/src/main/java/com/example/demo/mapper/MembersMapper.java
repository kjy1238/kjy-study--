package com.example.demo.mapper;

import com.example.demo.dto.MemberDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface MembersMapper {
    int insertMembers(MemberDto mDto);
    List<MemberDto> selectAll(Map<String,Object> params);
    void deleteMember(String id);
    MemberDto selectID(String id);
    void updateMember(MemberDto mDto);
    int getCount(Map<String,Object> params);
    int selectCountById(String id);
}
