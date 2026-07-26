package com.agl.vms.service;

import com.agl.vms.payload.VisitorResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelWriter {

    public static Workbook generateReport(List<VisitorResponse> visitors, String[] columns, LocalDate startDate, LocalDate endDate) {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Visitors Details");
        CreationHelper createHelper = workbook.getCreationHelper();

        Font companyNameFont = workbook.createFont();
        companyNameFont.setBold(true);
        companyNameFont.setFontHeightInPoints((short) 12);

        Font commonFont = workbook.createFont();
        commonFont.setBold(true);
        commonFont.setFontHeightInPoints((short) 11);

        CellStyle companyName = workbook.createCellStyle();
        companyName.setFont(companyNameFont);
        companyName.setWrapText(true);
        companyName.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
        companyName.setAlignment(HorizontalAlignment.CENTER);
        companyName.setVerticalAlignment(VerticalAlignment.CENTER);
        XSSFColor color = new XSSFColor(new java.awt.Color(214, 220, 228));
        ((XSSFCellStyle) companyName).setFillForegroundColor(color);
        companyName.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle positionDetailsFromTo = workbook.createCellStyle();
        positionDetailsFromTo.setAlignment(HorizontalAlignment.LEFT);
        positionDetailsFromTo.setVerticalAlignment(VerticalAlignment.CENTER);
        positionDetailsFromTo.setDataFormat(createHelper.createDataFormat().getFormat("dd-mmm-yyyy"));
        positionDetailsFromTo.setFont(commonFont);

        CellStyle tableHeaderStyle = workbook.createCellStyle();
        tableHeaderStyle.setFont(commonFont);
        tableHeaderStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        tableHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
        tableHeaderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        XSSFColor color1 = new XSSFColor(new java.awt.Color(242, 242, 242));
        ((XSSFCellStyle) tableHeaderStyle).setFillForegroundColor(color1);
        tableHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        tableHeaderStyle.setBorderTop(BorderStyle.THIN);
        tableHeaderStyle.setBorderBottom(BorderStyle.THIN);
        tableHeaderStyle.setBorderLeft(BorderStyle.THIN);
        tableHeaderStyle.setBorderRight(BorderStyle.THIN);

        CellStyle centerCellData = workbook.createCellStyle();
        centerCellData.setAlignment(HorizontalAlignment.CENTER);
        centerCellData.setVerticalAlignment(VerticalAlignment.CENTER);
        centerCellData.setBorderTop(BorderStyle.THIN);
        centerCellData.setBorderBottom(BorderStyle.THIN);
        centerCellData.setBorderLeft(BorderStyle.THIN);
        centerCellData.setBorderRight(BorderStyle.THIN);

        CellStyle leftCellData = workbook.createCellStyle();
        leftCellData.setAlignment(HorizontalAlignment.LEFT);
        leftCellData.setVerticalAlignment(VerticalAlignment.CENTER);
        leftCellData.setBorderTop(BorderStyle.THIN);
        leftCellData.setBorderBottom(BorderStyle.THIN);
        leftCellData.setBorderLeft(BorderStyle.THIN);
        leftCellData.setBorderRight(BorderStyle.THIN);

        CellStyle addDecimalPoint = workbook.createCellStyle();
        addDecimalPoint.setAlignment(HorizontalAlignment.CENTER);
        addDecimalPoint.setVerticalAlignment(VerticalAlignment.CENTER);
        addDecimalPoint.setBorderTop(BorderStyle.THIN);
        addDecimalPoint.setBorderBottom(BorderStyle.THIN);
        addDecimalPoint.setBorderLeft(BorderStyle.THIN);
        addDecimalPoint.setBorderRight(BorderStyle.THIN);
        addDecimalPoint.setDataFormat(workbook.createDataFormat().getFormat("0.00"));

        CellStyle centerCellDataWithDate = workbook.createCellStyle();
        centerCellDataWithDate.setDataFormat(createHelper.createDataFormat().getFormat("dd-mmm-yyyy"));
        centerCellDataWithDate.setAlignment(HorizontalAlignment.CENTER);
        centerCellDataWithDate.setVerticalAlignment(VerticalAlignment.CENTER);
        centerCellDataWithDate.setBorderTop(BorderStyle.THIN);
        centerCellDataWithDate.setBorderBottom(BorderStyle.THIN);
        centerCellDataWithDate.setBorderLeft(BorderStyle.THIN);
        centerCellDataWithDate.setBorderRight(BorderStyle.THIN);

        CellStyle dataNotFoundStyle = workbook.createCellStyle();
        dataNotFoundStyle.setFont(commonFont);
        dataNotFoundStyle.setAlignment(HorizontalAlignment.CENTER);
        dataNotFoundStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        Row row0 = sheet.createRow(0);
//		row0.setHeightInPoints(39.75f);
        Cell cellCom = row0.createCell(0);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));
        cellCom.setCellValue("Avantika Gas Limited");
        cellCom.setCellStyle(companyName);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String fromDate = startDate.format(dateFormatter);


        DateTimeFormatter dateFormatter1 = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String toDate = endDate.format(dateFormatter1);

        Row row1 = sheet.createRow(1);
        Cell cellDate = row1.createCell(0);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 13));
        cellDate.setCellValue("Visitors Details " + fromDate + " To " + toDate);
        cellDate.setCellStyle(positionDetailsFromTo);

        Row headerRow = sheet.createRow(2);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(tableHeaderStyle);
        }

        int rowNum = 3;
        if (!visitors.isEmpty()) {
            for (VisitorResponse visitor : visitors) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(rowNum - 3);
                row.createCell(1).setCellValue(visitor.visitorName());
                row.createCell(2).setCellValue(visitor.visitorContact());
                row.createCell(3).setCellValue(visitor.employeeName());

                LocalDateTime dateTime3 = visitor.timeOfVisit();

                DateTimeFormatter dateFormatter3 = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                String formattedDate = dateTime3.format(dateFormatter3);
                row.createCell(4).setCellValue(formattedDate);

                DateTimeFormatter timeDisplayFormatter = DateTimeFormatter.ofPattern("hh:mm a");
                String formattedTime = dateTime3.format(timeDisplayFormatter);

                row.createCell(5).setCellValue(formattedTime);
                row.createCell(6).setCellValue(visitor.acceptance());

            }
        } else {
            Row row = sheet.createRow(4);
            sheet.addMergedRegion(new CellRangeAddress(4, 5, 0, 13));
            Cell dataNotFoundCell = row.createCell(0);
            dataNotFoundCell.setCellValue("DATA_NOT_AVAILABLE");
            dataNotFoundCell.setCellStyle(dataNotFoundStyle);
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }
        return workbook;
    }

}
