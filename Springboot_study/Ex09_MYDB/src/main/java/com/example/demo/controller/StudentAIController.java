package com.example.demo.controller;

import com.example.demo.dto.StudentAIDTO;
import com.example.demo.mapper.StudentAIMapper;
import jakarta.validation.Valid;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.naming.Binding;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class StudentAIController {

    @Autowired
    StudentAIMapper studentAIMapper;

    @GetMapping("/insertForm")
    public String insertForm(Model model){
        model.addAttribute("studentAIDTO", new StudentAIDTO());
        model.addAttribute("grade" , new String[]{"1학년","2학년","3학년","4학년"});
        model.addAttribute("time", new String[]{"1~3시간", "3~5시간", "5~7시간"});
        return "insertForm";
    }
    @ModelAttribute("subscription")
    public List<String> subscription(){
        return List.of("클로드","GPT","제미나이","그록");
    }
    @PostMapping("insertProc")
    public String insertProc(@Valid StudentAIDTO sa, BindingResult result, Model model){
        model.addAttribute("grade" , new String[]{"1학년","2학년","3학년","4학년"});
        model.addAttribute("time", new String[]{"1~3시간", "3~5시간", "5~7시간"});

        if(result.hasErrors()){
            return "insertForm";
        }else{
            studentAIMapper.insertStudent(sa);
            return "redirect:/list";
        }
    }

    @GetMapping("/list")
    public String list(Model model,
                       @RequestParam(value = "whatColumn", required = false) String whatColumn,
                       @RequestParam(value = "keyword",required = false) String keyword,
                       @RequestParam(value = "page", defaultValue = "1") int page){

        int limit = 3;
        int offset = (page-1) * limit;

        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn);
        params.put("keyword",keyword);
        params.put("offset",offset);
        params.put("limit",limit);

        int totalCount = studentAIMapper.getCount(params);

        int totalPage = (int)Math.ceil((double)totalCount/3);
        if(totalPage == 0){
            totalPage = 1;
        }


            if(page > totalPage){
                page = totalPage > 0 ? totalPage : 1;

            String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
            return "redirect:/list?page=" + page
                    + (whatColumn != null && !whatColumn.isEmpty() ? "&whatColumn=" + whatColumn : "")
                    + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
        }

        List<StudentAIDTO> lists = studentAIMapper.selectAll(params);
        model.addAttribute("lists",lists);
        model.addAttribute("whatColumn",whatColumn);
        model.addAttribute("keyword",keyword);
        model.addAttribute("totalPage",totalPage);
        model.addAttribute("totalCount",totalCount);
        model.addAttribute("page",page);
        return "list";
    }

    @GetMapping("/deleteStudentAI")
    public String deleteStudentAI(@RequestParam("num") int num,
                                  @RequestParam(value = "whatColumn",required = false) String whatColumn,
                                  @RequestParam(value = "keyword",required = false) String keyword,
                                  @RequestParam(value = "page", defaultValue = "1") int page){
        studentAIMapper.deleteStudentAI(num);

        int limit = 3;
        int offset = (page-1) * limit;

        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn);
        params.put("keyword",keyword);
        params.put("offset",offset);
        params.put("limit",limit);
        int totalCount = studentAIMapper.getCount(params);

        String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
        int totalPage = (int)Math.ceil((double)totalCount/3);
        if(totalPage == 0){
            totalPage = 1;
        }

        if(page > totalPage){
            page = totalPage > 0 ? totalPage : 1;
        }

        return "redirect:/list?page=" + page
                + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
    }

    @GetMapping("/updateForm")
    public String updateForm(@RequestParam("num") int num, Model model){
        StudentAIDTO sd = studentAIMapper.selectNum(num);

        model.addAttribute("studentAIDTO" ,sd);
        model.addAttribute("grade" , new String[]{"1학년","2학년","3학년","4학년"});
        model.addAttribute("time", new String[]{"1~3시간", "3~5시간", "5~7시간"});

        return "updateForm";
    }
    @PostMapping("/updateProc")
    public String  updateProc(@Valid @ModelAttribute StudentAIDTO sd, BindingResult result,Model model,
                              @RequestParam(value = "whatColumn",required = false) String whatColumn,
                              @RequestParam(value = "keyword",required = false) String keyword,
                              @RequestParam(value = "page", required = false) int page){

        if(result.hasErrors()){
            model.addAttribute("grade" , new String[]{"1학년","2학년","3학년","4학년"});
            model.addAttribute("time", new String[]{"1~3시간", "3~5시간", "5~7시간"});
            return "updateForm";
        }else{
            String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
            studentAIMapper.updateStudentAI(sd);
            return "redirect:/list?page=" + page
                    + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                    + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
        }
    }
}
