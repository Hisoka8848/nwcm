package com.example.nwcm.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class ExhibitionRowVO {
    @ExcelProperty("一级标题")
    @ColumnWidth(20)
    private String level1;

    @ExcelProperty("二级标题")
    @ColumnWidth(25)
    private String level2;

    @ExcelProperty("三级标题")
    @ColumnWidth(25)
    private String level3;

    @ExcelProperty("成果标题")
    @ColumnWidth(25)
    private String title;

    @ExcelProperty("成果简介")
    @ColumnWidth(40)
    private String intro;

    @ExcelProperty("提供素材情况")
    @ColumnWidth(20)
    private String material;

    @ExcelProperty("展示形式建议/要求")
    @ColumnWidth(25)
    private String suggestion;

    @ExcelProperty("提供单位")
    @ColumnWidth(20)
    private String unit;

    @ExcelProperty("联系人和联系方式")
    @ColumnWidth(25)
    private String contact;
}
