package com.example.demo.controller;

import com.example.demo.dto.MemberDto;
import com.example.demo.mapper.MembersMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.xml.transform.Result;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MemberController {

    @Autowired
    MembersMapper membersMapper;

    @GetMapping("/registerForm")
    public String registerForm(Model model){
        model.addAttribute("memberDto" , new MemberDto());
        model.addAttribute("gender" ,new String[]{"남자","여자"});


        model.addAttribute("idChecked", false);
        model.addAttribute("idAvailable", false);
        return "registerForm";
    }

    @ModelAttribute("hobby")
    public List<String> hobby(){
        return List.of("마라톤","영화감상","게임","공부");
    }

    @PostMapping("/registerProc")
    public String registerProc(@Valid MemberDto mDto, BindingResult result, Model model){
        model.addAttribute("gender" ,new String[]{"남자","여자"});

        model.addAttribute("idChecked", true);
        model.addAttribute("idAvailable", true);
        if(result.hasErrors()){
            return "registerForm";
        }else{
            int cnt = membersMapper.insertMembers(mDto);
            System.out.println("insert : " + cnt);
            return "redirect:/memberList";
        }
    }//registerProc

    @GetMapping("/memberList")
    public String memberList(Model model,
                             @RequestParam(value = "whatColumn", required = false) String whatColumn,
                             @RequestParam(value = "keyword", required = false) String keyword,
                             @RequestParam(value = "page", defaultValue = "1") int page){

        int limit = 3;
        int offset = (page - 1) * limit;
        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn);
        params.put("keyword",keyword);
        params.put("limit", limit);
        params.put("offset", offset);


        int totalCount = membersMapper.getCount(params);

        int totalPage = (int)Math.ceil((double)totalCount/3);

        List<MemberDto> lists = membersMapper.selectAll(params);
        model.addAttribute("lists",lists);
        model.addAttribute("whatColumn",whatColumn);
        model.addAttribute("keyword",keyword);
        model.addAttribute("totalPage",totalPage);
        model.addAttribute("totalCount",totalCount);
        model.addAttribute("page",page);


        if(totalPage == 0){
            totalPage = 1;
        }

        if(page > totalPage){
            page = totalPage;
            String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
            return "redirect:/memberList?page=" + page
                    + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                    + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
        }else{
            return "memberList";
        }
    }

    @GetMapping("/deleteMember")
    public String deleteMember(@RequestParam("id") String id,
                               @RequestParam(value = "whatColumn", required = false) String whatColumn,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "page", defaultValue = "1") int page){

        membersMapper.deleteMember(id);

        int limit = 3;
        int offset = (page - 1) * limit;
        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn);
        params.put("keyword",keyword);
        params.put("limit", limit);
        params.put("offset", offset);

        int totalCount = membersMapper.getCount(params);

        String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
        int totalPage = (int)Math.ceil((double)totalCount/3);
        if(totalPage == 0){
            totalPage = 1;
        }

        if(page > totalPage){
            page = totalPage > 0 ? totalPage : 1;
        }

        return "redirect:/memberList?page=" + page
                + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
    }

    @GetMapping("/updateForm")
    public String updateForm(@RequestParam("id")String id, Model model){
        MemberDto mDto = membersMapper.selectID(id);

        model.addAttribute("memberDto" , mDto);
        model.addAttribute("gender" ,new String[]{"남자","여자"});
        return "updateForm";
    }

    @PostMapping("/updateProc")
    public String updateProc(@Valid MemberDto mDto, BindingResult result, Model model,
                             @RequestParam(value = "whatColumn", required = false) String whatColumn,
                             @RequestParam(value = "keyword", required = false) String keyword,
                             @RequestParam(value = "page", defaultValue = "1") int page){
        model.addAttribute("gender" ,new String[]{"남자","여자"});
        if(result.hasErrors()){
            return "updateForm";
        }else{
            String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
            membersMapper.updateMember(mDto);
            return "redirect:/memberList?page=" + page
                    + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                    + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
        }
    }

    @RequestMapping(value="/checkId", method=RequestMethod.GET)
    @ResponseBody // 문자열 자체를 리턴하고 싶을때 사용 | 이걸 안 쓰면 result = "duplicate"; 이게 html인줄 알고 html을 찾는다.
    public String checkId(@RequestParam("id") String id){

        System.out.println("checkId");
        System.out.println("id: " + id);

        String result;
        int count = membersMapper.selectCountById(id);
        if(count > 0){
            result = "duplicate";
        }else{
            result="available";
        }
        System.out.println("result: " + result);
        return result;
    }
}
