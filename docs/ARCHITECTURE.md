# Архитектура EduSphere

## ER-диаграмма
```mermaid
erDiagram
    USERS ||--o{ COURSES : "преподаёт (teacher_id)"
    USERS ||--o{ ENROLLMENTS : "student_id"
    COURSES ||--o{ ENROLLMENTS : "course_id"
    COURSES ||--o{ LESSONS : "course_id"
    COURSES ||--o{ ASSIGNMENTS : "course_id"
    USERS ||--o{ LESSON_PROGRESS : "student_id"
    LESSONS ||--o{ LESSON_PROGRESS : "lesson_id"
    USERS ||--o{ SUBMISSIONS : "student_id"
    ASSIGNMENTS ||--o{ SUBMISSIONS : "assignment_id"

    USERS { bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar password "BCrypt"
        varchar role
        boolean enabled
        datetime created_at }
    COURSES { bigint id PK
        varchar title
        text description
        varchar category
        boolean published
        bigint teacher_id FK }
    LESSONS { bigint id PK
        varchar title
        text content
        int order_index
        bigint course_id FK }
    ENROLLMENTS { bigint id PK
        bigint student_id FK
        bigint course_id FK
        datetime enrolled_at "UK(student_id,course_id)" }
    LESSON_PROGRESS { bigint id PK
        bigint student_id FK
        bigint lesson_id FK
        boolean completed
        datetime completed_at "UK(student_id,lesson_id)" }
    ASSIGNMENTS { bigint id PK
        varchar title
        text description
        int max_score
        datetime deadline
        bigint course_id FK }
    SUBMISSIONS { bigint id PK
        bigint student_id FK
        bigint assignment_id FK
        text answer
        varchar status
        int score
        text teacher_comment
        datetime submitted_at
        datetime reviewed_at "UK(student_id,assignment_id)" }
```
Все таблицы также содержат `created_at`, `updated_at` (BaseEntity). ManyToMany не используется: связи «студент—курс» и
«студент—урок» вынесены в сущности-связки Enrollment и LessonProgress.

## UML-диаграмма классов (ядро)
```mermaid
classDiagram
    class BaseEntity { <<abstract>> -Long id; -LocalDateTime createdAt; -LocalDateTime updatedAt }
    BaseEntity <|-- User
    BaseEntity <|-- Course
    BaseEntity <|-- Lesson
    BaseEntity <|-- Enrollment
    BaseEntity <|-- LessonProgress
    BaseEntity <|-- Assignment
    BaseEntity <|-- Submission
    class User { -Role role; +changeRole(); +block(); +unblock() }
    class Course { +publish(); +addLesson(); +addAssignment() }
    class Submission { +submit(); +startReview(); +grade(); +returnForRevision() }
    Course "1" *-- "many" Lesson
    Course "1" *-- "many" Assignment
    User "1" --> "many" Course : teacher
    Enrollment --> User
    Enrollment --> Course
    LessonProgress --> User
    LessonProgress --> Lesson
    Submission --> User
    Submission --> Assignment

    class AssignmentReviewStrategy { <<interface>> +review(Submission, ReviewCommand) }
    class AbstractAssignmentReviewStrategy { <<abstract>> +review() final; #prepareComment() }
    AssignmentReviewStrategy <|.. AbstractAssignmentReviewStrategy
    AbstractAssignmentReviewStrategy <|-- StandardAssignmentReviewStrategy
    AbstractAssignmentReviewStrategy <|-- ManualAssignmentReviewStrategy
    SubmissionServiceImpl --> AssignmentReviewStrategy : выбирает по коду

    class SubmissionService { <<interface>> }
    SubmissionService <|.. SubmissionServiceImpl
    SubmissionServiceImpl --> SubmissionRepository
    SubmissionServiceImpl --> AccessPolicy
```

## Слои
`Controller` (HTTP, без логики) → `Service` (интерфейс + реализация, транзакции, бизнес-правила) → `Repository` (Spring Data JPA) → `Entity`.
Текущий пользователь всегда берётся из Spring Security (`CustomUserDetails`), идентификаторы и роли из форм не принимаются.
