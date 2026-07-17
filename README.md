# GTU Monitor

Система для автоматического сбора и хранения параметров газотурбинных установок из Excel-ведомостей.

## Технологии

- Java 17
- Spring Boot 3
- PostgreSQL
- Hibernate / JPA
- Apache POI
- Thymeleaf

## Функциональность

- Автоматическое сканирование папки с Excel-файлами
- Парсинг ведомостей ГТУ (формат .xlsx)
- Сохранение данных в PostgreSQL
- Визуализация в веб-интерфейсе

## Запуск

1. Установить PostgreSQL, создать базу `gtu_monitor`
2. Указать путь к папке с Excel в `application.properties`
3. Запустить `GtuMonitorApplication`
4. Открыть `http://localhost:8080`
