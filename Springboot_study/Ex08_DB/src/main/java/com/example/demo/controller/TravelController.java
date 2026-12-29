package com.example.demo.controller;

import com.example.demo.dto.TravelBean;
import com.example.demo.mapper.TravelMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class TravelController {

    @Autowired
    TravelMapper travelMapper;

    @GetMapping("/travelInsertForm")
    public String travelInsertForm(Model model){
        model.addAttribute("travelBean", new TravelBean());
      //  model.addAttribute("are", new String[]{"유럽","동남아","일본","중국"});
        model.addAttribute("sty", new String[]{"패키지","크루즈","자유여행","골프여행"});
        return "travelInsertForm";
    }
    @PostMapping("/insertProc")
    public String insertProc(@Valid TravelBean Tb, BindingResult result, Model model){
      //  model.addAttribute("are", new String[]{"유럽","동남아","일본","중국"});
        model.addAttribute("sty", new String[]{"패키지","크루즈","자유여행","골프여행"});

        if(result.hasErrors()){
            return "travelInsertForm";
        }else{
            travelMapper.insertTravel(Tb);
            return "redirect:/travelList";
        }
    }

    @GetMapping("/travelList")
    public String travelList(Model model,
                             @RequestParam(value = "whatColumn",required = false) String whatColumn,
                             @RequestParam(value = "keyword",required = false) String keyword,
                             @RequestParam(value = "page", defaultValue = "1") int page){

        int limit = 3;
        int offset = (page-1) * limit;

        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn);
        params.put("keyword",keyword);
        params.put("offset",offset);
        params.put("limit",limit);

        int totalCount = travelMapper.getCount(params);

        int totalPage = (int)Math.ceil((double)totalCount/3);
        if(totalPage == 0){
            totalCount = 1;
        }

        List<TravelBean> lists = travelMapper.TravelAll(params);
        model.addAttribute("lists",lists);
        model.addAttribute("page",page);
        model.addAttribute("whatColumn",whatColumn);
        model.addAttribute("keyword",keyword);
        model.addAttribute("totalPage",totalPage);
        model.addAttribute("totalCount",totalCount);

        return "travelList";
    }

    @GetMapping("/deleteTravel")
    public String deleteTravel(@RequestParam("num") int num,
                               @RequestParam(value = "whatColumn",required = false) String whatColumn,
                               @RequestParam(value = "keyword",required = false) String keyword,
                               @RequestParam(value = "page", defaultValue = "1") int page){
        travelMapper.deleteTravel(num);

        int limit = 3;
        int offset = (page-1) * limit;

        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn);
        params.put("keyword",keyword);
        params.put("offset",offset);
        params.put("limit",limit);
        int totalCount = travelMapper.getCount(params);

        int totalPage = (int)Math.ceil((double)totalCount/3);
        if(totalPage == 0){
            totalCount = 1;
        }

        if(page > totalPage){
            page = totalPage > 0 ? totalPage : 1;
        }

        return "redirect:/travelList?page="+page+"&whatColumn="+whatColumn+"&keyword="+keyword;
    }

    @GetMapping("/content_view")
    public String contentView(@RequestParam("num") int num,
                              @RequestParam(value = "whatColumn",required = false) String whatColumn,
                              @RequestParam(value = "keyword",required = false) String keyword,
                              @RequestParam(value = "page", defaultValue = "1") int page,
                              Model model){
        TravelBean tb = travelMapper.selectNum(num);
        model.addAttribute("travelBean", tb);
      //  model.addAttribute("are", new String[]{"유럽","동남아","일본","중국"});
        model.addAttribute("sty", new String[]{"패키지","크루즈","자유여행","골프여행"});

        return "content_view";

    }

    @PostMapping("/modify")
    public String modify(@Valid @ModelAttribute TravelBean tb,BindingResult result, Model model,
                         @RequestParam(value = "page", required = false) int page,
                         @RequestParam(value = "whatColumn",required = false) String whatColumn,
                         @RequestParam(value = "keyword",required = false) String keyword){
        //model.addAttribute("are", new String[]{"유럽","동남아","일본","중국"});
        model.addAttribute("sty", new String[]{"패키지","크루즈","자유여행","골프여행"});

        String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";

        if(result.hasErrors()){
            return "content_view";
        }else{
            travelMapper.updateTravel(tb);
            return "redirect:/travelList?page="+page
                    + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                    + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
        }
    }


    @ModelAttribute("are")
    public List<String> area(){
        return List.of("유럽","동남아","일본","중국");
    }
}
