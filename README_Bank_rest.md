# Документация Bank REST API

Backend-приложение для управления банковскими картами с ролевой моделью (ADMIN/USER), JWT-аутентификацией, шифрованием номеров карт и документацией OpenAPI.

## Технологии

- Java 21
- Maven
- Spring Boot 3
- Spring Security + JWT
- PostgreSQL
- Liquibase
- Docker / Docker Compose
- Swagger (springdoc-openapi)

## Запуск проекта

### Предварительные требования

- Установленные Java 21, Maven, Docker, Docker Compose

### Шаги (bash)

1. Клонировать репозиторий:
   git clone https://gitlab.com/FranticMonkey/bank_rest.git
   cd bank_rest
   
2. Выполнить тесты при необходимости:
   mvn clean test
   
3. Собрать и запустить через Docker Compose:
   docker-compose up --build -d
   
4. Приложение будет доступно по адресу: 
   http://localhost:8080
   
   Точка входа Swagger: 
   http://localhost:8080/api/swagger-ui/index.html

   Тестовые учётные данные: 
   admin/admin и user/user

### Использование

  - Swagger UI: http://localhost:8080/swagger-ui.html
  - ADMIN: admin / admin
  - USER: user / user

После логина скопируйте JWT токен и авторизуйтесь в Swagger UI.

### Остановка

docker-compose down


## Структура проекта

- `config/` – конфигурационные классы (Security, Swagger)
- `controller/` – REST-контроллеры
- `dto/` – объекты передачи данных
- `entity/` – JPA сущности
- `exception/` – исключения и глобальный обработчик
- `repository/` – Spring Data репозитории
- `security/` – компоненты безопасности (JWT, фильтры, UserDetails)
- `service/` – бизнес-логика
- `util/` – утилиты (шифрование, маскирование)
- `resources/db/changelog/` – миграции Liquibase
- `docs/` – OpenAPI спецификация
