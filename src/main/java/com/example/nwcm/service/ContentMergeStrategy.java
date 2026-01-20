package com.example.nwcm.service;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.List;

/**
 * 通用：相同内容自动合并单元格策略
 */
public class ContentMergeStrategy implements CellWriteHandler {
    private int[] mergeColumnIndex; // 需要合并的列索引
    private int mergeRowIndex;      // 从第几行开始合并（通常是1，跳过表头）

    public ContentMergeStrategy(int mergeRowIndex, int[] mergeColumnIndex) {
        this.mergeRowIndex = mergeRowIndex;
        this.mergeColumnIndex = mergeColumnIndex;
    }

    @Override
    public void afterCellDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, List<WriteCellData<?>> cellDataList, Cell cell, Head head, Integer relativeRowIndex, Boolean isHead) {
        if (isHead) return;
        int curRowIndex = cell.getRowIndex();
        int curColIndex = cell.getColumnIndex();

        // 检查当前列是否在需要合并的列表中
        boolean needMerge = false;
        for (int index : mergeColumnIndex) {
            if (index == curColIndex) {
                needMerge = true;
                break;
            }
        }

        if (needMerge && curRowIndex > mergeRowIndex) {
            Sheet sheet = cell.getSheet();
            Row lastRow = sheet.getRow(curRowIndex - 1);
            Cell lastCell = lastRow.getCell(curColIndex);

            // 比较当前单元格与上一行单元格内容
            if (cell.getStringCellValue().equals(lastCell.getStringCellValue())) {
                CellRangeAddress existingMerge = null;
                // 查找上一行是否已经处于合并状态
                for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
                    CellRangeAddress ca = sheet.getMergedRegion(i);
                    if (ca.isInRange(curRowIndex - 1, curColIndex)) {
                        existingMerge = ca;
                        sheet.removeMergedRegion(i);
                        break;
                    }
                }

                if (existingMerge != null) {
                    // 扩展已有的合并区域
                    sheet.addMergedRegion(new CellRangeAddress(existingMerge.getFirstRow(), curRowIndex, curColIndex, curColIndex));
                } else {
                    // 开启新的合并区域
                    sheet.addMergedRegion(new CellRangeAddress(curRowIndex - 1, curRowIndex, curColIndex, curColIndex));
                }
            }
        }
    }
}
