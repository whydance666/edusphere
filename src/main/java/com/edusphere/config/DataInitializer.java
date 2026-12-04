package com.edusphere.config;

import com.edusphere.entity.Assignment;
import com.edusphere.entity.Course;
import com.edusphere.entity.Enrollment;
import com.edusphere.entity.LessonProgress;
import com.edusphere.entity.Submission;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.LessonProgressRepository;
import com.edusphere.repository.SubmissionRepository;
import com.edusphere.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Демонстрационные данные. Безопасно запускается многократно: пользователи ищутся по email,
 * курсы создаются только если таблица курсов пуста. Пароли сохраняются только как BCrypt-хеши.
 */
@Component
@ConditionalOnProperty(name = "edusphere.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final SubmissionRepository submissionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CourseRepository courseRepository,
                           EnrollmentRepository enrollmentRepository,
                           LessonProgressRepository lessonProgressRepository,
                           SubmissionRepository submissionRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.submissionRepository = submissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureUser("Админ", "Платформы", "admin@edusphere.local", "Admin123!", Role.ADMIN);
        User teacher = ensureUser("Анна", "Петрова", "teacher@edusphere.local", "Teacher123!", Role.TEACHER);
        User student = ensureUser("Иван", "Сидоров", "student@edusphere.local", "Student123!", Role.STUDENT);

        if (courseRepository.count() == 0) {
            seedCourses(teacher, student);
            log.info("Демонстрационные курсы созданы");
        }
    }

    private User ensureUser(String firstName, String lastName, String email, String rawPassword, Role role) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() ->
                userRepository.save(new User(firstName, lastName, email, passwordEncoder.encode(rawPassword), role)));
    }

    private void seedCourses(User teacher, User student) {
        Course java = new Course("Основы Java и ООП",
                "Практический курс по языку Java: синтаксис, классы и объекты, четыре принципа ООП и работа с коллекциями.",
                "Программирование", teacher);
        java.addLesson("Введение в Java",
                "Java — компилируемый язык с виртуальной машиной (JVM). Программа состоит из классов, "
                        + "точкой входа служит метод main.\n\nВ этом уроке мы установим JDK и напишем первую программу.");
        java.addLesson("Классы и объекты",
                "Класс описывает состояние (поля) и поведение (методы). Объект — экземпляр класса.\n\n"
                        + "Инкапсуляция: поля делаем приватными, доступ предоставляем через методы.");
        java.addLesson("Наследование и полиморфизм",
                "Наследование позволяет повторно использовать код (extends). Полиморфизм — "
                        + "работа с объектами через общий тип: интерфейс или базовый класс.\n\n"
                        + "Абстракция скрывает детали реализации за контрактом.");
        java.addAssignment("Классы и объекты",
                "Опишите класс BankAccount с приватными полями и методами deposit/withdraw. Объясните, как реализована инкапсуляция.",
                100, LocalDateTime.now().plusDays(14));
        java.addAssignment("Иерархия фигур",
                "Создайте интерфейс Shape и две реализации. Покажите полиморфный вызов метода area().",
                50, LocalDateTime.now().plusDays(21));
        java.publish();
        courseRepository.save(java);

        Course db = new Course("Базы данных и SQL",
                "Основы реляционных баз данных: проектирование таблиц, ключи, запросы SELECT, соединения и индексы.",
                "Базы данных", teacher);
        db.addLesson("Реляционная модель",
                "Данные хранятся в таблицах. Строка — запись, столбец — атрибут. Первичный ключ однозначно идентифицирует запись.");
        db.addLesson("Запросы SELECT",
                "Оператор SELECT выбирает данные. Фильтрация — WHERE, сортировка — ORDER BY, группировка — GROUP BY.");
        db.addLesson("Соединения таблиц",
                "JOIN объединяет данные из нескольких таблиц по условию. INNER JOIN возвращает только совпадающие строки.");
        db.addAssignment("Проектирование схемы",
                "Спроектируйте схему БД для библиотеки (книги, авторы, читатели). Опишите связи между таблицами.",
                100, LocalDateTime.now().plusDays(10));
        db.publish();
        courseRepository.save(db);

        Course web = new Course("Веб-разработка: HTML, CSS, JavaScript",
                "Вводный курс по созданию адаптивных сайтов: разметка, стили и базовая интерактивность.",
                "Веб-разработка", teacher);
        web.addLesson("Основы HTML",
                "HTML задаёт структуру страницы: заголовки, абзацы, списки, ссылки и формы.");
        web.addLesson("Стилизация с CSS",
                "CSS отвечает за внешний вид: цвета, отступы, сетки flexbox и grid, адаптивность.");
        web.addLesson("JavaScript в браузере",
                "JavaScript добавляет интерактивность: обработка событий, работа с DOM, запросы к серверу.");
        web.addAssignment("Страница-визитка",
                "Сверстайте адаптивную страницу-визитку с шапкой, блоком «Обо мне» и формой обратной связи.",
                100, null);
        web.publish();
        courseRepository.save(web);

        // Записи студента, прогресс и работы
        enrollmentRepository.save(new Enrollment(student, java));
        enrollmentRepository.save(new Enrollment(student, db));

        LessonProgress first = new LessonProgress(student, java.getLessons().get(0));
        first.markCompleted();
        lessonProgressRepository.save(first);
        LessonProgress second = new LessonProgress(student, java.getLessons().get(1));
        second.markCompleted();
        lessonProgressRepository.save(second);
        LessonProgress dbFirst = new LessonProgress(student, db.getLessons().get(0));
        dbFirst.markCompleted();
        lessonProgressRepository.save(dbFirst);

        Assignment graded = java.getAssignments().get(0);
        Submission gradedWork = new Submission(student, graded);
        gradedWork.submit("Класс BankAccount содержит приватное поле balance; изменить его можно только через deposit и withdraw, "
                + "которые проверяют корректность суммы. Так реализована инкапсуляция.");
        gradedWork.grade(92, "Хорошая работа, не хватает проверки на отрицательную сумму в deposit.");
        submissionRepository.save(gradedWork);

        Assignment pending = java.getAssignments().get(1);
        Submission pendingWork = new Submission(student, pending);
        pendingWork.submit("Интерфейс Shape с методом area(); реализации Circle и Rectangle. "
                + "В main создан список List<Shape> и вызван area() у каждой фигуры — это полиморфизм.");
        submissionRepository.save(pendingWork);
    }
}
