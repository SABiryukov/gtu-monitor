package com.example.gtuapp.service;

import com.example.gtuapp.entity.EquipmentData;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelParserService {

    public List<EquipmentData> parseCSVFile(File file, String fileName) throws IOException {
        List<EquipmentData> result = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            // Читаем заголовки (первая строка)
            String headerLine = br.readLine();
            if (headerLine == null) {
                return result;
            }
            String[] headers = headerLine.split(",");

            // Читаем данные
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length < 2) continue;

                // Строим строку параметров вручную
                StringBuilder paramsBuilder = new StringBuilder("{");
                for (int i = 1; i < headers.length && i < values.length; i++) {
                    if (i > 1) paramsBuilder.append(", ");
                    try {
                        double num = Double.parseDouble(values[i].trim());
                        paramsBuilder.append("\"").append(headers[i].trim()).append("\": ").append(num);
                    } catch (NumberFormatException e) {
                        paramsBuilder.append("\"").append(headers[i].trim()).append("\": \"").append(values[i].trim()).append("\"");
                    }
                }
                paramsBuilder.append("}");

                EquipmentData data = new EquipmentData();
                data.setTimestamp(LocalDateTime.now());
                data.setFileName(fileName);
                data.setParameters(paramsBuilder.toString());
                result.add(data);
            }
        }
        return result;
    }
}