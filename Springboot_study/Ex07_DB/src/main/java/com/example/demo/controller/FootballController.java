package com.example.demo.controller;

import com.example.demo.dto.FootballDto;
import com.example.demo.mapper.FootballMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.naming.Binding;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class FootballController {

    @Autowired
    FootballMapper footballMapper;

    @GetMapping("/write_form")
    public String write_form(Model model){
        model.addAttribute("footballDto" , new FootballDto());
        model.addAttribute("w", new String[]{"한국","미국","독일","스페인"});
        model.addAttribute("rd16", new String[]{"한국","멕시코","독일","브라질","스위스","잉글랜드"});
        return "write_form";
    }

    @PostMapping("/writeProc")
    public String insertProc(@Valid FootballDto fDto, BindingResult result, Model model){
        model.addAttribute("w", new String[]{"한국","미국","독일","스페인"});
        model.addAttribute("rd16", new String[]{"한국","멕시코","독일","브라질","스위스","잉글랜드"});

        if(result.hasErrors()){
            return "write_form";
        }else{
            footballMapper.insertFootball(fDto);
            return "redirect:/list";
        }
    }

    @GetMapping("/list")
    public String list(Model model,
                       @RequestParam(value = "whatColumn",required = false) String whatColumn,
                       @RequestParam(value = "keyword", required = false) String keyword){
        System.out.println("whatColumn: " + whatColumn);
        System.out.println("keyword: " + keyword);

        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn); // whatColumn: null or win or round16
        params.put("keyword",keyword); // keyword: null or 한국 or 스위스

        List<FootballDto> lists =  footballMapper.selectAll(params);
        model.addAttribute("lists",lists);
        return "list";
    }

    @GetMapping("/content_view")
    public String contentView(@RequestParam("num") int num, Model model) {
        FootballDto fDto = footballMapper.selectNum(num);
        model.addAttribute("footballDto", fDto);
        model.addAttribute("w", new String[]{"한국", "미국", "독일", "스페인"});
        model.addAttribute("rd16", new String[]{"한국", "멕시코", "독일", "브라질", "스위스", "잉글랜드"});
        return "content_view";
    }

    @PostMapping("/modify")
    public String modify(@Valid @ModelAttribute("footballDto") FootballDto fDto,BindingResult result,Model model){
        model.addAttribute("w", new String[]{"한국", "미국", "독일", "스페인"});
        model.addAttribute("rd16", new String[]{"한국", "멕시코", "독일", "브라질", "스위스", "잉글랜드"});
        if(result.hasErrors()){
            return "content_view";
        }else{
            footballMapper.updateFootball(fDto);
            return "redirect:/list";
        }
    }

    @GetMapping("/deleteFootball")
    public String deleteFootball(@RequestParam("num") int num){
        footballMapper.deleteFootball(num);
        return "redirect:/list";
    }
}
