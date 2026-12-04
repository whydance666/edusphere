# DEVELOPMENT_STATUS

## Текущий этап
Этап 1–12 завершён: полный каркас приложения написан. **Проект не компилировался и тесты не запускались**
в среде разработки (нет Maven/JDK-компилятора и доступа к Maven Central) — первый запуск `mvn test` нужно сделать локально.

## Реализовано
- Сущности: BaseEntity, User, Course, Lesson, Enrollment, LessonProgress, Assignment, Submission; enum Role, SubmissionStatus.
- Репозитории с fetch join и пакетными счётчиками (IdCount).
- Сервисы (интерфейсы + реализации): User, Course, Enrollment, Lesson, Assignment, Submission; AccessPolicy; StatisticsService; DashboardService.
- Стратегии проверки: Standard / Manual (Template Method + Strategy).
- Spring Security (BCrypt, роли, CSRF), глобальный обработчик ошибок, страницы 403/404/500.
- Контроллеры, 28 Thymeleaf-шаблонов, CSS/JS, DataInitializer.
- Тесты JUnit 5 + Mockito: пользователи, курсы, записи, уроки, работы, стратегии, AccessPolicy, WebMvc-безопасность.

## Известные риски (проверить при первом запуске)
- Возможные ошибки компиляции/запросов JPQL, которые не удалось проверить без сборки.
- `SecurityAccessTest` (WebMvcTest) зависит от рендера Thymeleaf-шаблона каталога.

## Следующие задачи
1. `mvn test`, исправить найденные ошибки. 2. Прогнать приложение под тремя ролями. 3. Подготовить защиту по `docs/OOP_DEFENSE.md`.

## Команды проверки
```
mvn clean test
mvn clean package
mvn spring-boot:run
```
