package com.example.gtuapp.service;

import com.example.gtuapp.entity.EquipmentData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelParserService {

    public List<EquipmentData> parseExcel(File file, String fileName) throws IOException {
        List<EquipmentData> result = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            LocalDate reportDate = extractDate(sheet);

            int headerRowIndex = findHeaderRow(sheet);
            if (headerRowIndex == -1) {
                throw new IllegalArgumentException("Не найдены заголовки параметров");
            }

            Row headerRow = sheet.getRow(headerRowIndex);
            List<String> headers = new ArrayList<>();
            for (int i = 1; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                String header = (cell != null) ? getCellStringValue(cell) : "";
                headers.add(header);
            }

            for (int rowIdx = headerRowIndex + 1; rowIdx <= sheet.getLastRowNum(); rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null) continue;

                Cell timeCell = row.getCell(0);
                if (timeCell == null) continue;

                // ПЫТАЕМСЯ ПРОЧИТАТЬ ВРЕМЯ (И ТЕКСТ, И ЧИСЛО)
                String timeStr = getCellStringValue(timeCell);
                if (timeStr.isEmpty()) continue;

                // Если это число — преобразуем в формат HH:mm:ss
                if (timeCell.getCellType() == CellType.NUMERIC) {
                    double timeValue = timeCell.getNumericCellValue();
                    int totalSeconds = (int) (timeValue * 86400);
                    int hours = totalSeconds / 3600;
                    int minutes = (totalSeconds % 3600) / 60;
                    int seconds = totalSeconds % 60;
                    timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);
                }

                LocalTime time;
                try {
                    time = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm:ss"));
                } catch (Exception e) {
                    continue;
                }

                LocalDateTime timestamp = LocalDateTime.of(reportDate, time);

                // Собираем параметры
                StringBuilder paramsBuilder = new StringBuilder("{");
                int paramCount = 0;
                for (int i = 0; i < headers.size(); i++) {
                    Cell cell = row.getCell(i + 1);
                    double value = 0.0;
                    if (cell != null && cell.getCellType() == CellType.NUMERIC) {
                        value = cell.getNumericCellValue();
                    }
                    if (paramCount > 0) paramsBuilder.append(", ");
                    paramsBuilder.append("\"").append(headers.get(i)).append("\": ").append(value);
                    paramCount++;
                }
                paramsBuilder.append("}");

                EquipmentData data = new EquipmentData();
                data.setTimestamp(timestamp);
                data.setFileName(fileName);
                data.setParameters(paramsBuilder.toString());
                result.add(data);
            }
        }
        return result;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                // Если это дата/время — возвращаем как текст
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                }
                return String.valueOf(cell.getNumericCellValue());
            default:
                return "";
        }
    }

    private LocalDate extractDate(Sheet sheet) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.STRING) {
                    String text = cell.getStringCellValue().trim();
                    if (text.startsWith("Дата:")) {
                        Row currentRow = cell.getRow();
                        int col = cell.getColumnIndex();
                        Cell dateCell = currentRow.getCell(col + 1);
                        if (dateCell != null) {
                            String dateStr = getCellStringValue(dateCell);
                            try {
                                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                            } catch (Exception ignored) {}
                        }
                    }
                }
            }
        }
        return LocalDate.now();
    }

    private int findHeaderRow(Sheet sheet) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.STRING) {
                    String val = cell.getStringCellValue().trim();
                    if (val.startsWith("Nст")) {
                        return row.getRowNum();
                    }
                }
            }
        }
        return -1;
    }
}