package com.edusphere;

import com.edusphere.entity.Course;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import org.springframework.test.util.ReflectionTestUtils;

/** Вспомогательные фабрики для тестов (id в сущностях выставляет БД, поэтому задаём его через reflection). */
public final class TestData {

    private TestData() { }

    public static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    public static User user(Long id, Role role) {
        return withId(new User("Имя" + id, "Фамилия" + id, "user" + id + "@test.local", "HASH", role), id);
    }

    public static Course course(Long id, User teacher) {
        return withId(new Course("Курс " + id, "Описание курса", "Программирование", teacher), id);
    }

    /** Опубликованный курс с одним уроком. */
    public static Course publishedCourse(Long id, User teacher) {
        Course course = course(id, teacher);
        withId(course.addLesson("Урок 1", "Текст урока"), id * 100 + 1);
        course.publish();
        return course;
    }
}
