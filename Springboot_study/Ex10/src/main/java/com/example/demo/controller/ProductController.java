package com.example.demo.controller;

import com.example.demo.dto.ProductDto;
import com.example.demo.mapper.ProductsMapper;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ProductController {

    @Value("${upload.dir:${user.dir}/updloads}")
    private String uploadDir;
    /*uploadDir : C:\\SpringBoot_study\\uploads 이렇게 들어옴
    * C:\Springboot_study\Ex10//uploads
    * */

    @PostConstruct
    public void init(){

        try {
            Files.createDirectories(Paths.get(uploadDir));
            System.out.println("업로드할 디렉토리 생성");
        } catch (IOException e) {
            throw new RuntimeException("업로드할 디렉토리 생성 실패", e);
        }
    }

    @Autowired
    ProductsMapper productsMapper;

    @GetMapping("/insertProduct")
    public String insertProduct(Model model){
        model.addAttribute("productDto", new ProductDto());

        return "products/insertProduct";
    }

    @PostMapping("/insert.pd")
    public String ProductInsert(@Valid ProductDto pDto, BindingResult result){
        if(pDto.getFile() == null || pDto.getFile().isEmpty()){
            result.rejectValue("file","file.empty","파일을 선택하세요.");
        }

        if(result.hasErrors()){
            return "products/insertProduct";
        }else{

            MultipartFile file =  pDto.getFile();
            String filename = file.getOriginalFilename();

            Path target = Paths.get(uploadDir, filename);

            try {
                file.transferTo(target.toFile());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            pDto.setImage(filename);
            productsMapper.insertProduct(pDto);
            return "redirect:/productList";
        }
    }

    @GetMapping("/productList")
    public String productList(Model model,
                              @RequestParam(value = "whatColumn", required = false) String whatColumn,
                              @RequestParam(value = "keyword", required = false) String keyword,
                              @RequestParam(value = "page", defaultValue = "1") int page){
        int limit = 3;
        int offset = (page-1)*limit;

        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn", whatColumn);
        params.put("keyword",keyword);
        params.put("limit",limit);
        params.put("offset",offset);

        int totalCount = productsMapper.getCount(params);
        int totalPage = (int)Math.ceil((double)totalCount/3);


        if(totalPage == 0){
            totalPage = 1;
        }

        if(page > totalPage){
            page = totalPage;
        }
        List<ProductDto> lists = productsMapper.selectAll(params);
        model.addAttribute("lists",lists);
        model.addAttribute("whatColumn",whatColumn);
        model.addAttribute("keyword",keyword);
        model.addAttribute("totalCount",totalCount);
        model.addAttribute("totalPage",totalPage);
        model.addAttribute("page",page);


        return "products/productList";
    }
    @GetMapping("/detail")
    public String detail(@RequestParam("num") int num,Model model,
                         @RequestParam(value = "whatColumn" , required = false) String whatColumn,
                         @RequestParam(value = "keyword", required = false) String keyword,
                         @RequestParam(value = "page", defaultValue = "1") int page){

        ProductDto pDto = productsMapper.selectNum(num);
        model.addAttribute("productDto" ,pDto);
        model.addAttribute("whatColumn",whatColumn);
        model.addAttribute("keyword",keyword);
        model.addAttribute("page",page);

        return "products/detail";
    }
    @GetMapping("/updateProduct")
    public String updateProduct(Model model,
                                @RequestParam("num") int num){
        ProductDto pDto = productsMapper.selectNum(num);
        model.addAttribute("productDto",pDto);
        return "products/updateProduct";
    }
    @PostMapping("/update.pd")
    public String updateProduct( @RequestParam(value = "whatColumn", required = false) String whatColumn,
                                 @RequestParam(value = "keyword", required = false) String keyword,
                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                 ProductDto pDto){

        MultipartFile file = pDto.getFile();

        //새 이미지 선택 X
        boolean newFileSelected = file != null && !file.isEmpty();
        //newFileSelected = true면 새 파일 선택
        System.out.println("newFileSelected : " + newFileSelected);

        if (!newFileSelected) { // 새 파일 선택 안했을 때
            pDto.setImage(pDto.getUpload());
        }

        //새 이미지 선택
        if (newFileSelected) {

            boolean deleteResult = false;
            try {
                //기존 이미지 삭제
                Path target = Paths.get(uploadDir, pDto.getUpload());
                deleteResult = Files.deleteIfExists(target);

                System.out.println("deleteResult : " + deleteResult);

                //새 이미지 업로드
                String filename = file.getOriginalFilename();

                Path target2 = Paths.get(uploadDir, filename);
                pDto.setImage(filename);

                file.transferTo(target2.toFile());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        productsMapper.updateProduct(pDto);
        String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
        return "redirect:/productList?page=" + page
                + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
    }
    @GetMapping("/delete.pd")
    public String deleteProduct(@RequestParam("num") int num,
                                @RequestParam(value = "whatColumn", required = false) String whatColumn,
                                @RequestParam(value = "keyword", required = false) String keyword,
                                @RequestParam(value = "page", defaultValue = "1") int page,
                                ProductDto pDto){

        productsMapper.deleteProduct(num);
        pDto.getFile();
        pDto.setImage(pDto.getUpload());
        try {
            Path target = Paths.get(uploadDir, pDto.getUpload());
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        int limit = 3;
        int offset = (page - 1) * limit;
        Map<String,Object> params = new HashMap<>();
        params.put("whatColumn",whatColumn);
        params.put("keyword",keyword);
        params.put("limit", limit);
        params.put("offset", offset);

        int totalCount = productsMapper.getCount(params);

        int totalPage = (int)Math.ceil((double)totalCount/3);
        if(totalPage == 0){
            totalPage = 1;
        }

        if(page > totalPage){
            page = totalPage > 0 ? totalPage : 1;
        }


        String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
        return "redirect:/productList?page=" + page
                + (whatColumn != null ? "&whatColumn=" + whatColumn : "")
                + (!encodedKeyword.isEmpty() ? "&keyword=" + encodedKeyword : "");
    }
}
