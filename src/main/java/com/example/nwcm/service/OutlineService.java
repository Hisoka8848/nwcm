package com.example.nwcm.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.merge.LoopMergeStrategy;
import com.example.nwcm.model.dto.*;
import com.example.nwcm.model.vo.ExhibitionRowVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Service
public class OutlineService {
//    public List<ExhibitionRowVO> flattenOutline(ExhibitionOutlineDTO dto) {
//        List<ExhibitionRowVO> rows = new ArrayList<>();
//        if (dto == null || dto.getOutline() == null) return rows;
//
//        for (Level1Content l1 : dto.getOutline()) {
//            for (Level2Content l2 : l1.getLevel2Contents()) {
//                for (Level3Content l3 : l2.getLevel3Contents()) {
//                    for (Achievement a : l3.getAchievements()) {
//                        ExhibitionRowVO row = new ExhibitionRowVO();
//                        row.setLevel1Title(l1.getLevel1Title());
//                        row.setLevel2Title(l2.getLevel2Title());
//                        row.setLevel3Title(l3.getLevel3Title());
//                        row.setAchievementTitle(a.getTitle());
//                        row.setIntro(a.getIntroduction());
//                        row.setDisplayType(a.getDisplayType());
//                        row.setProvider(a.getProvider());
//                        row.setContact(a.getContactInfo());
//                        rows.add(row);
//                    }
//                }
//            }
//        }
//        return rows;
//    }

    public void exportToExcel(List<ExhibitionRowVO> data, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("展陈大纲导出", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 使用 LoopMergeStrategy 解决“占领多行”的合并逻辑
        // 参数说明：eachRow=1 (每行检查), columnIndex=0 (针对第1列)
        LoopMergeStrategy strategy1 = new LoopMergeStrategy(1, 0);
        LoopMergeStrategy strategy2 = new LoopMergeStrategy(1, 1);

        EasyExcel.write(response.getOutputStream(), ExhibitionRowVO.class)
                .registerWriteHandler(strategy1)
                .registerWriteHandler(strategy2)
                .sheet("大纲填写")
                .doWrite(data);
    }
}
