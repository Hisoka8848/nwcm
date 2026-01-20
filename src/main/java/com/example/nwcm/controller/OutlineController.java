package com.example.nwcm.controller;

import com.example.nwcm.model.dto.*;
import com.example.nwcm.model.vo.ExhibitionRowVO;
import com.example.nwcm.service.OutlineService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/api/outline")
public class OutlineController {

    @Autowired
    private OutlineService outlineService;

//    // 1. 模拟 AI 推荐并跳转预览页面
//    @PostMapping("/preview")
//    public String preview(@RequestBody ExhibitionOutlineDTO dto, Model model) {
//        List<ExhibitionRowVO> flatList = outlineService.flattenOutline(dto);
//        model.addAttribute("flatList", flatList);
//        return "luckysheet_demo"; // 指向 templates/luckysheet_demo.html
//    }

    // 2. 接收前端 Luckysheet 修改后的数据并导出
    @PostMapping("/export")
    @ResponseBody
    public void export(@RequestBody List<ExhibitionRowVO> list, HttpServletResponse response) throws IOException {
        outlineService.exportToExcel(list, response);
    }
}