package com.hrms.service;

import com.hrms.entity.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private SalaryService salaryService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public byte[] generateEmployeeRoster() throws IOException {
        List<Employee> employees = employeeService.findAll();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("员工花名册");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"员工编号", "姓名", "性别", "出生日期", "身份证号", "联系电话", 
                                "电子邮箱", "部门", "职位", "入职日期", "状态", "联系地址", "备注"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 15 * 256);
            }
            
            int rowNum = 1;
            for (Employee employee : employees) {
                Row row = sheet.createRow(rowNum++);
                
                createCell(row, 0, employee.getEmployeeNo());
                createCell(row, 1, employee.getName());
                createCell(row, 2, employee.getGender());
                createCell(row, 3, employee.getBirthDate() != null ? 
                    employee.getBirthDate().format(DATE_FORMATTER) : "", dateStyle);
                createCell(row, 4, employee.getIdCard());
                createCell(row, 5, employee.getPhone());
                createCell(row, 6, employee.getEmail());
                createCell(row, 7, employee.getDepartment());
                createCell(row, 8, employee.getPosition());
                createCell(row, 9, employee.getJoinDate() != null ? 
                    employee.getJoinDate().format(DATE_FORMATTER) : "", dateStyle);
                createCell(row, 10, employee.getStatus());
                createCell(row, 11, employee.getAddress());
                createCell(row, 12, employee.getRemark());
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] generateAttendanceSummary(int year, int month) throws IOException {
        List<Map<String, Object>> summaries = attendanceService.getAllEmployeesMonthlySummary(year, month);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("考勤汇总表");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);
            
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(year + "年" + month + "月考勤汇总表");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 8));
            
            Row headerRow = sheet.createRow(2);
            String[] headers = {"员工编号", "姓名", "部门", "正常出勤", "迟到", "早退", "缺勤", "请假", "出勤天数"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 12 * 256);
            }
            
            int rowNum = 3;
            for (Map<String, Object> summary : summaries) {
                Row row = sheet.createRow(rowNum++);
                
                Employee employee = (Employee) summary.get("employee");
                
                createCell(row, 0, employee.getEmployeeNo());
                createCell(row, 1, employee.getName());
                createCell(row, 2, employee.getDepartment());
                createCell(row, 3, ((Number) summary.get("normalDays")).longValue());
                createCell(row, 4, ((Number) summary.get("lateDays")).longValue());
                createCell(row, 5, ((Number) summary.get("earlyLeaveDays")).longValue());
                createCell(row, 6, ((Number) summary.get("absentDays")).longValue());
                createCell(row, 7, ((Number) summary.get("leaveDays")).longValue());
                createCell(row, 8, ((Number) summary.get("attendanceDays")).longValue());
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] generateSalarySheet(int year, int month) throws IOException {
        List<SalaryRecord> salaryRecords = salaryService.findByYearAndMonth(year, month);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("薪资单");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);
            
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(year + "年" + month + "月薪资单");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 9));
            
            Row headerRow = sheet.createRow(2);
            String[] headers = {"员工编号", "姓名", "部门", "职位", "基本工资", "总收入", "总扣款", "实发工资", "状态", "备注"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 14 * 256);
            }
            
            int rowNum = 3;
            for (SalaryRecord record : salaryRecords) {
                Row row = sheet.createRow(rowNum++);
                
                createCell(row, 0, record.getEmployee().getEmployeeNo());
                createCell(row, 1, record.getEmployee().getName());
                createCell(row, 2, record.getEmployee().getDepartment());
                createCell(row, 3, record.getEmployee().getPosition());
                createCell(row, 4, record.getBaseSalary(), currencyStyle);
                createCell(row, 5, record.getTotalIncome(), currencyStyle);
                createCell(row, 6, record.getTotalDeduction(), currencyStyle);
                createCell(row, 7, record.getNetSalary(), currencyStyle);
                createCell(row, 8, record.getStatus());
                createCell(row, 9, record.getRemark());
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] generateEmployeeSalaryDetail(Long employeeId, int year, int month) throws IOException {
        SalaryRecord salaryRecord = salaryService.findByEmployeeIdAndYearAndMonth(employeeId, year, month).orElse(null);
        
        if (salaryRecord == null) {
            return new byte[0];
        }
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("薪资明细");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);
            
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(salaryRecord.getEmployee().getName() + " " + year + "年" + month + "月薪资明细");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 2));
            
            int rowNum = 2;
            
            Row infoRow1 = sheet.createRow(rowNum++);
            createCell(infoRow1, 0, "员工编号：");
            createCell(infoRow1, 1, salaryRecord.getEmployee().getEmployeeNo());
            
            Row infoRow2 = sheet.createRow(rowNum++);
            createCell(infoRow2, 0, "所属部门：");
            createCell(infoRow2, 1, salaryRecord.getEmployee().getDepartment());
            
            Row infoRow3 = sheet.createRow(rowNum++);
            createCell(infoRow3, 0, "职位：");
            createCell(infoRow3, 1, salaryRecord.getEmployee().getPosition());
            
            rowNum++;
            
            Row incomeHeaderRow = sheet.createRow(rowNum++);
            Cell incomeTitleCell = incomeHeaderRow.createCell(0);
            incomeTitleCell.setCellValue("收入项目");
            incomeTitleCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(rowNum - 1, rowNum - 1, 0, 2));
            
            Row incomeHeader = sheet.createRow(rowNum++);
            createCell(incomeHeader, 0, "项目名称", headerStyle);
            createCell(incomeHeader, 1, "金额", headerStyle);
            createCell(incomeHeader, 2, "说明", headerStyle);
            
            for (SalaryDetail detail : salaryRecord.getDetails()) {
                if ("收入".equals(detail.getItemType())) {
                    Row row = sheet.createRow(rowNum++);
                    createCell(row, 0, detail.getItemName());
                    createCell(row, 1, detail.getAmount(), currencyStyle);
                    createCell(row, 2, detail.getDescription());
                }
            }
            
            Row incomeTotalRow = sheet.createRow(rowNum++);
            createCell(incomeTotalRow, 0, "收入合计：", headerStyle);
            createCell(incomeTotalRow, 1, salaryRecord.getTotalIncome(), currencyStyle);
            
            rowNum++;
            
            Row deductionHeaderRow = sheet.createRow(rowNum++);
            Cell deductionTitleCell = deductionHeaderRow.createCell(0);
            deductionTitleCell.setCellValue("扣款项目");
            deductionTitleCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(rowNum - 1, rowNum - 1, 0, 2));
            
            Row deductionHeader = sheet.createRow(rowNum++);
            createCell(deductionHeader, 0, "项目名称", headerStyle);
            createCell(deductionHeader, 1, "金额", headerStyle);
            createCell(deductionHeader, 2, "说明", headerStyle);
            
            for (SalaryDetail detail : salaryRecord.getDetails()) {
                if ("扣款".equals(detail.getItemType())) {
                    Row row = sheet.createRow(rowNum++);
                    createCell(row, 0, detail.getItemName());
                    createCell(row, 1, detail.getAmount(), currencyStyle);
                    createCell(row, 2, detail.getDescription());
                }
            }
            
            Row deductionTotalRow = sheet.createRow(rowNum++);
            createCell(deductionTotalRow, 0, "扣款合计：", headerStyle);
            createCell(deductionTotalRow, 1, salaryRecord.getTotalDeduction(), currencyStyle);
            
            rowNum++;
            
            Row netSalaryRow = sheet.createRow(rowNum++);
            createCell(netSalaryRow, 0, "实发工资：", titleStyle);
            createCell(netSalaryRow, 1, salaryRecord.getNetSalary(), currencyStyle);
            
            sheet.setColumnWidth(0, 20 * 256);
            sheet.setColumnWidth(1, 18 * 256);
            sheet.setColumnWidth(2, 50 * 256);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("yyyy-mm-dd"));
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("¥#,##0.00"));
        return style;
    }

    private void createCell(Row row, int column, Object value) {
        Cell cell = row.createCell(column);
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value.toString());
        }
    }

    private void createCell(Row row, int column, Object value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value.toString());
        }
        cell.setCellStyle(style);
    }
}
