package com.example.nwcm.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.merge.LoopMergeStrategy;
import com.example.nwcm.model.dto.ExhibitionOutlineDTO;
import com.example.nwcm.model.vo.ExhibitionRowVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExhibitionService {
    // 导出逻辑：自动合并一、二、三级标题
    public void exportExhibitionData(List<ExhibitionRowVO> data, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("展陈大纲_AI生成", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), ExhibitionRowVO.class)
                .registerWriteHandler(new ContentMergeStrategy(1, new int[]{0, 1, 2}))
                .sheet("详细大纲")
                .doWrite(data);
    }

    /**
     * 将嵌套的 DTO 转换为平铺的 VO 列表
     * 对应你在 Controller 中调用的 service.flatten(dto)
     */
    public List<ExhibitionRowVO> flatten(ExhibitionOutlineDTO dto) {
        List<ExhibitionRowVO> list = new ArrayList<>();

        if (dto == null || dto.getOutline() == null) {
            return list;
        }

        // 三层循环：一级标题 -> 二级标题 -> 三级标题 -> 成果
        dto.getOutline().forEach(l1 -> {
            l1.getLevel2Contents().forEach(l2 -> {
                l2.getLevel3Contents().forEach(l3 -> {
                    l3.getAchievements().forEach(auth -> {
                        ExhibitionRowVO vo = new ExhibitionRowVO();
                        // 映射层级标题
                        vo.setLevel1(l1.getLevel1Title());
                        vo.setLevel2(l2.getLevel2Title());
                        vo.setLevel3(l3.getLevel3Title());

                        // 映射详细大纲内容（对齐你的模板字段）
                        vo.setTitle(auth.getTitle());           // 成果标题
                        vo.setIntro(auth.getIntroduction());    // 成果简介
                        vo.setMaterial("待补充");                // 提供素材情况
                        vo.setSuggestion(auth.getDisplayType());// 展示形式建议
                        vo.setUnit(auth.getProvider());         // 提供单位
                        vo.setContact(auth.getContactInfo());   // 联系人和联系方式

                        list.add(vo);
                    });
                });
            });
        });

        return list;
    }
}
