package com.example.nwcm.controller;

import com.alibaba.fastjson2.JSON;
import com.example.nwcm.model.dto.ExhibitionOutlineDTO;
import com.example.nwcm.model.vo.ExhibitionRowVO;
import com.example.nwcm.service.ExhibitionService;
import com.example.nwcm.service.LlmService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/exhibition")
public class ExhibitionController {

    @Autowired
    private ExhibitionService service;

    @Autowired
    private LlmService llmService;

    @GetMapping("/preview")
    public String previewView(Model model) {
        // 模拟数据测试，确保页面能打开
        List<ExhibitionRowVO> list = new ArrayList<>();
        ExhibitionRowVO testVo = new ExhibitionRowVO();
        testVo.setLevel1("测试分区A");
        testVo.setLevel2("分类01");
        testVo.setLevel3("展示成果X");
        testVo.setTitle("AI自动生成标题");
        testVo.setIntro("这是一个测试简介...");
        list.add(testVo);

        model.addAttribute("flatList", list);
        return "luckysheet_demo";
    }

    @GetMapping("/preview/univer")
    public String previewViewUniver(Model model) {
        // 返回 Univer 静态页面
        return "forward:/index.html";
    }

    @GetMapping("/preview/data")
    @ResponseBody
    public List<ExhibitionRowVO> getPreviewData() {
        // 模拟数据测试，确保页面能打开
        List<ExhibitionRowVO> list = new ArrayList<>();
        ExhibitionRowVO testVo = new ExhibitionRowVO();
        testVo.setLevel1("测试分区A");
        testVo.setLevel2("分类01");
        testVo.setLevel3("展示成果X");
        testVo.setTitle("AI自动生成标题");
        testVo.setIntro("这是一个测试简介...");
        list.add(testVo);

        return list;
    }
//    @PostMapping("/export")
//    public void export(HttpServletRequest request, HttpServletResponse response) throws IOException {
//        // 接收前端修改后的 JSON 数据
//        String json = request.getParameter("data");
//        List<ExhibitionRowVO> list = JSON.parseArray(json, ExhibitionRowVO.class);
//        service.exportExhibitionData(list, response);
//    }
    @PostMapping("/export")
    public void export(@RequestBody List<ExhibitionRowVO> list, HttpServletResponse response) throws IOException {
        if (list == null || list.isEmpty()) {
            System.out.println("警告：接收到的导出数据为空！");
        }
        service.exportExhibitionData(list, response);
    }

    @PostMapping("/ai-recommend")
    @ResponseBody
    public List<ExhibitionRowVO> aiRecommend(@RequestParam("file") MultipartFile file) {
        // 上传文件到 Dify 获取 ID
        String fileId = llmService.uploadFileToDify(file);

        // 运行工作流获取 AI 建议数据
        return llmService.runWorkflow(fileId);
    }
}