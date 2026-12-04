# EduSphere: ООП-принципы в коде (шпаргалка для защиты)

## Инкапсуляция
- Поля сущностей `private`, сеттеров нет: `entity/User.java`, `entity/Submission.java`.
- Состояние меняется только методами с проверками: `Submission.submit()/grade()/returnForRevision()` (диапазон оценки, допустимые переходы статусов), `User.changeRole()/block()`, `Course.publish()` (нужен хотя бы один урок).
- Конструкторы валидируют данные (`BaseEntity.requireText`); `Lesson`/`Assignment` создаются только через `Course.addLesson()/addAssignment()`.
- `Course.getLessons()` возвращает неизменяемый список.

## Наследование
- `BaseEntity` (abstract, `@MappedSuperclass`): id, createdAt, updatedAt, equals/hashCode, `requireText` — наследуют все 7 сущностей.
- `AbstractAssignmentReviewStrategy` → `StandardAssignmentReviewStrategy`, `ManualAssignmentReviewStrategy`.
- Роли — enum, а не `Student extends User`: проще для Security и БД (объяснение выбора — частый вопрос).

## Полиморфизм
- Интерфейс `AssignmentReviewStrategy`, две реализации с разным поведением: Standard формирует автокомментарий, Manual требует комментарий ≥ 10 символов.
- `SubmissionServiceImpl` получает `List<AssignmentReviewStrategy>` через DI и вызывает `strategy.review(...)`, не зная конкретного класса; режим выбирает преподаватель в форме.
- Тест: `AssignmentReviewStrategyTest`.

## Абстракция
- Интерфейсы сервисов (`UserService`, `CourseService`, ...) — контракт между контроллерами и логикой.
- Абстрактный класс + шаблонный метод: `AbstractAssignmentReviewStrategy.review()` (final) задаёт алгоритм, `prepareComment()` — абстрактный шаг.
- Репозитории скрывают SQL за интерфейсами Spring Data.

## Паттерны
Strategy, Template Method, Repository, Dependency Injection (конструкторы), DTO (формы и view-объекты), MVC, Factory Method (`Course.addLesson`).

## Вероятные вопросы
1. Почему нет наследования User → Student/Teacher? — роль меняется администратором, одна таблица, проще Security.
2. Где проверяется владелец курса? — `AccessPolicy.requireOwner`, вызывается из сервисов (не доверяем браузеру).
3. Чем Strategy отличается от Template Method здесь? — Strategy выбирается во время выполнения; Template Method фиксирует общий порядок шагов внутри стратегий.
4. Как избежали N+1? — `join fetch` и пакетные запросы `IdCount` + `default_batch_fetch_size`.
5. Как защищены пароли? — BCrypt, хеш в БД, исходный пароль не хранится.
6. Как работает CSRF? — токен автоматически добавляет Thymeleaf в каждую `th:action`-форму.
