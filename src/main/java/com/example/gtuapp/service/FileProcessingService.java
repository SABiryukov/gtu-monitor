package com.example.gtuapp.service;

import com.example.gtuapp.entity.EquipmentData;
import com.example.gtuapp.repository.EquipmentDataRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileProcessingService {

    private final ExcelParserService excelParserService;
    private final EquipmentDataRepository dataRepository;

    @Value("${app.excel.folder.path}")
    private String excelFolderPath;

    @PostConstruct
    public void init() {
        log.info("🚀 Запуск сканирования при старте");
        processNewFiles();
    }

    @Scheduled(cron = "0 0 */2 * * *")
    public void processNewFiles() {
        log.info("📂 Сканирование папки: {}", excelFolderPath);

        File folder = new File(excelFolderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            log.error("❌ Папка {} не найдена", excelFolderPath);
            return;
        }

        // Теперь ищем CSV файлы
        File[] files = folder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".csv"));

        if (files == null || files.length == 0) {
            log.info("📭 Нет CSV-файлов в папке");
            return;
        }

        for (File file : files) {
            try {
                log.info("⚙️ Обрабатываем файл: {}", file.getName());
                List<EquipmentData> parsedData = excelParserService.parseCSVFile(file, file.getName());
                dataRepository.saveAll(parsedData);
                log.info("✅ Файл {} обработан, записей: {}", file.getName(), parsedData.size());
            } catch (IOException e) {
                log.error("🔥 Ошибка чтения {}: {}", file.getName(), e.getMessage());
            }
        }
    }
}