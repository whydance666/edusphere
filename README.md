# EduSphere — Online Learning Platform

Учебный проект по дисциплине «Объектно-ориентированное программирование».
Веб-платформа для онлайн-обучения: преподаватели создают курсы с текстовыми уроками и домашними заданиями,
студенты записываются на курсы, учатся, сдают работы и получают оценки с комментариями.

## 1. Технологии

Java 21 · Spring Boot 3.3 (MVC, Security, Data JPA) · Hibernate · MySQL 8 · Maven · Thymeleaf (+ thymeleaf-extras-springsecurity6) ·
Bootstrap 5 · HTML5/CSS3/JavaScript · Bean Validation · JUnit 5 · Mockito · Lombok (только для DTO).

## 2. Требования к окружению

| Компонент | Версия |
|-----------|--------|
| JDK       | 21     |
| Maven     | 3.9+   |
| MySQL     | 8.x    |
| Интернет  | нужен для загрузки зависимостей Maven и Bootstrap с CDN |

### Установка Java 21
- Windows/macOS: скачайте Temurin JDK 21 (https://adoptium.net) и установите.
- Ubuntu/Debian: `sudo apt install openjdk-21-jdk`
- Проверка: `java -version` (должно быть 21), `mvn -version`.

### Установка MySQL 8
- Windows/macOS: MySQL Installer / `brew install mysql`. Ubuntu: `sudo apt install mysql-server`.
- Запустите сервер и убедитесь, что он слушает порт 3306.

## 3. Создание базы данных

```sql
CREATE DATABASE edusphere CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'edusphere'@'localhost' IDENTIFIED BY 'change_me';
GRANT ALL PRIVILEGES ON edusphere.* TO 'edusphere'@'localhost';
FLUSH PRIVILEGES;
```
Таблицы создаются автоматически (Hibernate, `ddl-auto=update`).

## 4. Настройка подключения

Секреты задаются переменными окружения (значения по умолчанию: пользователь `root`, пустой пароль, БД `edusphere`).
Пример — файл `.env.example`.

Linux/macOS:
```bash
export DB_USERNAME=edusphere
export DB_PASSWORD=change_me
# при необходимости: export DB_URL="jdbc:mysql://localhost:3306/edusphere?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
```
Windows (PowerShell):
```powershell
$env:DB_USERNAME="edusphere"; $env:DB_PASSWORD="change_me"
```
`SEED_ENABLED=false` отключает создание демонстрационных данных.

## 5. Запуск

```bash
mvn spring-boot:run
```
Приложение: **http://localhost:8080**

Тесты и сборка: `mvn test`, `mvn package`.

## 6. Демонстрационные учётные записи

| Роль          | Email                    | Пароль       |
|---------------|--------------------------|--------------|
| Администратор | admin@edusphere.local    | Admin123!    |
| Преподаватель | teacher@edusphere.local  | Teacher123!  |
| Студент       | student@edusphere.local  | Student123!  |

При первом запуске создаются 3 курса (по 3 урока), задания, записи студента, прогресс и две работы
(одна оценена, одна ждёт проверки). Повторный запуск дубликатов не создаёт.

## 7. Функциональность по ролям

**Студент:** каталог и поиск курсов, запись на опубликованные курсы, уроки с навигацией и отметкой «завершён»,
прогресс в процентах, домашние задания (отправка и редактирование до проверки), оценки и комментарии, личный кабинет.

**Преподаватель:** создание/редактирование курсов, удаление неопубликованных, публикация, уроки (добавление,
редактирование, порядок), задания, список студентов с прогрессом, проверка работ (два режима — стратегии),
оценка 0…максимум, комментарии, возврат на доработку.

**Администратор:** статистика платформы, поиск пользователей, смена ролей, блокировка/разблокировка,
создание преподавателей и администраторов, просмотр и удаление курсов.

## 8. Бизнес-правила

Регистрация создаёт только STUDENT · email уникален · нельзя записаться дважды и на неопубликованный курс ·
материалы доступны записанным студентам, владельцу курса и администратору · преподаватель управляет только своими курсами и
проверяет только работы своих курсов · работу нельзя менять после начала проверки · оценка в диапазоне 0…maxScore ·
опубликовать можно курс минимум с одним уроком · администратор не может заблокировать себя или сменить себе роль.

## 9. Структура

`controller → service (interface + impl) → repository → entity`, DTO/формы в `dto`, стратегии проверки в `strategy`,
дополнительные проверки в `validator`, безопасность в `config` и `security`, ошибки в `exception`.
Диаграммы (ER, UML) — `docs/ARCHITECTURE.md`; ООП-принципы с привязкой к коду — `docs/OOP_DEFENSE.md`.

## 10. Известные особенности

- Роль/имя в верхней панели обновляются после повторного входа (данные хранятся в сессии).
- Bootstrap и иконки подключаются с CDN jsdelivr.
- Предыдущий статус работы «возвращено на доработку» хранится как `NOT_SUBMITTED` + комментарий преподавателя.
