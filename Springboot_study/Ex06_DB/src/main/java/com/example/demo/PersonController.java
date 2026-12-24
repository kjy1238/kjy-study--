package com.example.demo;

import com.example.demo.dto.PersonDto;
import com.example.demo.mapper.PersonMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class PersonController {

    @Autowired
    PersonMapper personMapper;

    @GetMapping("/insertForm")
    public String insertForm(){
        return "insertForm"; //insertForm.html으로 넘어감
    }

    @PostMapping("/insertProc")
    public String insertProc(PersonDto pDto){
        int cnt = personMapper.insertPerson(pDto);
        System.out.println("insert cnt : " + cnt);
        //return "list";

        return "redirect:/list"; // list요청 다시 controller로 요청 | redirect는 get방식 요청
    }

    @GetMapping("/list") // list요청한게 여기로 옴
    public String list(Model model){
        List<PersonDto> lists =  personMapper.selectAll();
        System.out.println("lists.size() : " + lists.size());
        model.addAttribute("plists",lists);
        return "list";
    }

    @GetMapping("/content_view")
    public String content_view(@RequestParam("num") int num, Model model){
        System.out.println("content_view num: " + num);
        PersonDto pDto = personMapper.findByNum(num);
        model.addAttribute("pDto",pDto);
        return "content_view";
    }

    @PostMapping("/modify")
    public String modify(PersonDto pDto){

        int cnt = personMapper.updatePerson(pDto);
        System.out.println("modify cnt: " + cnt);
        return "redirect:/list";
    }

    @GetMapping("/deletePerson")
    public String deletePerson(@RequestParam("num") int num){
        personMapper.deletePerson(num);
        return "redirect:/list";
    }
}
