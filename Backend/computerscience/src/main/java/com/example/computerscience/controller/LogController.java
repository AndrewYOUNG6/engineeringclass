package com.example.computerscience.controller;

import com.example.computerscience.entity.LoginLog;
import com.example.computerscience.entity.OperationLog;
import com.example.computerscience.service.LoginLogService;
import com.example.computerscience.service.OperationLogService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 日志管理控制器
 * 提供日志查询接口，供管理员使用
 */
@RestController
@RequestMapping("/api/admin/logs")
public class LogController {
    
    @Autowired
    private LoginLogService loginLogService;
    
    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 分页查询登录日志
     */
    @GetMapping("/login")
    public ResponseEntity<Map<String, Object>> getLoginLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Page<LoginLog> loginLogs;
            
            if (userId != null && startTime != null && endTime != null) {
                loginLogs = loginLogService.getLoginLogsByUserIdAndTimeRange(userId, startTime, endTime, page, size);
            } else if (userId != null) {
                loginLogs = loginLogService.getLoginLogsByUserId(userId, page, size);
            } else if (status != null) {
                loginLogs = loginLogService.getLoginLogsByStatus(status, page, size);
            } else if (ipAddress != null) {
                loginLogs = loginLogService.getLoginLogsByIp(ipAddress, page, size);
            } else if (startTime != null && endTime != null) {
                loginLogs = loginLogService.getLoginLogsByTimeRange(startTime, endTime, page, size);
            } else {
                loginLogs = loginLogService.getLoginLogs(page, size);
            }
            
            response.put("success", true);
            response.put("data", loginLogs.getContent());
            response.put("totalElements", loginLogs.getTotalElements());
            response.put("totalPages", loginLogs.getTotalPages());
            response.put("currentPage", page);
            response.put("pageSize", size);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询登录日志失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 分页查询操作日志
     */
    @GetMapping("/operation")
    public ResponseEntity<Map<String, Object>> getOperationLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Page<OperationLog> operationLogs;
            
            if (userId != null && startTime != null && endTime != null) {
                operationLogs = operationLogService.getOperationLogsByUserIdAndTimeRange(userId, startTime, endTime, page, size);
            } else if (module != null && startTime != null && endTime != null) {
                operationLogs = operationLogService.getOperationLogsByModuleAndTimeRange(module, startTime, endTime, page, size);
            } else if (userId != null) {
                operationLogs = operationLogService.getOperationLogsByUserId(userId, page, size);
            } else if (operationType != null) {
                operationLogs = operationLogService.getOperationLogsByType(operationType, page, size);
            } else if (module != null) {
                operationLogs = operationLogService.getOperationLogsByModule(module, page, size);
            } else if (status != null) {
                operationLogs = operationLogService.getOperationLogsByStatus(status, page, size);
            } else if (startTime != null && endTime != null) {
                operationLogs = operationLogService.getOperationLogsByTimeRange(startTime, endTime, page, size);
            } else {
                operationLogs = operationLogService.getOperationLogs(page, size);
            }
            
            response.put("success", true);
            response.put("data", operationLogs.getContent());
            response.put("totalElements", operationLogs.getTotalElements());
            response.put("totalPages", operationLogs.getTotalPages());
            response.put("currentPage", page);
            response.put("pageSize", size);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询操作日志失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取登录统计信息
     */
    @GetMapping("/login/statistics")
    public ResponseEntity<Map<String, Object>> getLoginStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 如果没有指定时间范围，默认查询最近7天
            if (startTime == null) {
                startTime = LocalDateTime.now().minusDays(7);
            }
            if (endTime == null) {
                endTime = LocalDateTime.now();
            }
            
            Map<String, Object> statistics = loginLogService.getLoginStatistics(startTime, endTime);
            
            response.put("success", true);
            response.put("data", statistics);
            response.put("startTime", startTime);
            response.put("endTime", endTime);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取登录统计失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 导出登录日志为Excel
     */
    @GetMapping("/login/export")
    public ResponseEntity<byte[]> exportLoginLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        try {
            // 获取所有符合条件的登录日志
            List<LoginLog> loginLogs = loginLogService.getAllLoginLogsForExport(userId, status, startTime, endTime);
            
            // 创建Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("登录日志");
            
            // 创建表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建数据样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // 创建日期格式
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.cloneStyleFrom(dataStyle);
            CreationHelper createHelper = workbook.getCreationHelper();
            dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "用户ID", "用户名", "邮箱", "登录状态", "失败原因", "登录时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 填充数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            int rowNum = 1;
            for (LoginLog log : loginLogs) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(log.getId() != null ? log.getId() : 0);
                row.getCell(0).setCellStyle(dataStyle);
                
                row.createCell(1).setCellValue(log.getUserId() != null ? log.getUserId() : 0);
                row.getCell(1).setCellStyle(dataStyle);
                
                row.createCell(2).setCellValue(log.getUsername() != null ? log.getUsername() : "");
                row.getCell(2).setCellStyle(dataStyle);
                
                row.createCell(3).setCellValue(log.getEmail() != null ? log.getEmail() : "");
                row.getCell(3).setCellStyle(dataStyle);
                
                row.createCell(4).setCellValue(log.getLoginStatus() != null ? 
                    (log.getLoginStatus().equals("SUCCESS") ? "成功" : "失败") : "");
                row.getCell(4).setCellStyle(dataStyle);
                
                row.createCell(5).setCellValue(log.getFailureReason() != null ? log.getFailureReason() : "");
                row.getCell(5).setCellStyle(dataStyle);
                
                if (log.getLoginTime() != null) {
                    row.createCell(6).setCellValue(log.getLoginTime().format(formatter));
                } else {
                    row.createCell(6).setCellValue("");
                }
                row.getCell(6).setCellStyle(dataStyle);
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // 设置最小列宽
                if (sheet.getColumnWidth(i) < 3000) {
                    sheet.setColumnWidth(i, 3000);
                }
            }
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            String fileName = "登录日志_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            responseHeaders.setContentDispositionFormData("attachment", 
                new String(fileName.getBytes("UTF-8"), "ISO-8859-1"));
            
            return ResponseEntity.ok()
                    .headers(responseHeaders)
                    .body(outputStream.toByteArray());
                    
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 导出操作日志为Excel
     */
    @GetMapping("/operation/export")
    public ResponseEntity<byte[]> exportOperationLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        try {
            // 获取所有符合条件的操作日志
            List<OperationLog> operationLogs = operationLogService.getAllOperationLogsForExport(
                    userId, operationType, module, status, startTime, endTime);
            
            // 创建Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("操作日志");
            
            // 创建表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建数据样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "用户ID", "用户名", "操作类型", "模块", "操作描述", 
                               "请求方法", "请求URL", "状态", "执行时间(ms)", "操作时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 填充数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            int rowNum = 1;
            for (OperationLog log : operationLogs) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(log.getId() != null ? log.getId() : 0);
                row.getCell(0).setCellStyle(dataStyle);
                
                row.createCell(1).setCellValue(log.getUserId() != null ? log.getUserId() : 0);
                row.getCell(1).setCellStyle(dataStyle);
                
                row.createCell(2).setCellValue(log.getUsername() != null ? log.getUsername() : "");
                row.getCell(2).setCellStyle(dataStyle);
                
                row.createCell(3).setCellValue(log.getOperationType() != null ? log.getOperationType() : "");
                row.getCell(3).setCellStyle(dataStyle);
                
                row.createCell(4).setCellValue(log.getModule() != null ? log.getModule() : "");
                row.getCell(4).setCellStyle(dataStyle);
                
                row.createCell(5).setCellValue(log.getOperationDesc() != null ? log.getOperationDesc() : "");
                row.getCell(5).setCellStyle(dataStyle);
                
                row.createCell(6).setCellValue(log.getRequestMethod() != null ? log.getRequestMethod() : "");
                row.getCell(6).setCellStyle(dataStyle);
                
                row.createCell(7).setCellValue(log.getRequestUrl() != null ? log.getRequestUrl() : "");
                row.getCell(7).setCellStyle(dataStyle);
                
                row.createCell(8).setCellValue(log.getStatus() != null ? 
                    (log.getStatus().equals("SUCCESS") ? "成功" : "失败") : "");
                row.getCell(8).setCellStyle(dataStyle);
                
                row.createCell(9).setCellValue(log.getExecutionTime() != null ? log.getExecutionTime() : 0);
                row.getCell(9).setCellStyle(dataStyle);
                
                if (log.getOperationTime() != null) {
                    row.createCell(10).setCellValue(log.getOperationTime().format(formatter));
                } else {
                    row.createCell(10).setCellValue("");
                }
                row.getCell(10).setCellStyle(dataStyle);
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // 设置最小列宽
                if (sheet.getColumnWidth(i) < 3000) {
                    sheet.setColumnWidth(i, 3000);
                }
            }
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            String fileName = "操作日志_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            responseHeaders.setContentDispositionFormData("attachment", 
                new String(fileName.getBytes("UTF-8"), "ISO-8859-1"));
            
            return ResponseEntity.ok()
                    .headers(responseHeaders)
                    .body(outputStream.toByteArray());
                    
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}

