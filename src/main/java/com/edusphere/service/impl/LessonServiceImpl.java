package com.edusphere.service.impl;

import com.edusphere.dto.LessonForm;
import com.edusphere.dto.LessonView;
import com.edusphere.entity.Course;
import com.edusphere.entity.Lesson;
import com.edusphere.entity.LessonProgress;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.LessonProgressRepository;
import com.edusphere.repository.LessonRepository;
import com.edusphere.service.AccessPolicy;
import com.edusphere.service.LessonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final AccessPolicy accessPolicy;

    public LessonServiceImpl(LessonRepository lessonRepository, CourseRepository courseRepository,
                             LessonProgressRepository lessonProgressRepository, AccessPolicy accessPolicy) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public Lesson create(Long teacherId, Long courseId, LessonForm form) {
        Course course = courseRepository.findWithTeacherById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Курс не найден"));
        accessPolicy.requireOwner(course, teacherId);
        Lesson lesson = course.addLesson(form.getTitle(), form.getContent());
        return lessonRepository.save(lesson);
    }

    @Override
    @Transactional(readOnly = true)
    public Lesson getForEdit(Long teacherId, Long lessonId) {
        Lesson lesson = findLesson(lessonId);
        accessPolicy.requireOwner(lesson.getCourse(), teacherId);
        return lesson;
    }

    @Override
    public Lesson update(Long teacherId, Long lessonId, LessonForm form) {
        Lesson lesson = findLesson(lessonId);
        accessPolicy.requireOwner(lesson.getCourse(), teacherId);
        lesson.update(form.getTitle(), form.getContent());
        return lesson;
    }

    /** Смена порядка: урок меняется местами с соседом. */
    @Override
    public Lesson move(Long teacherId, Long lessonId, boolean up) {
        Lesson lesson = findLesson(lessonId);
        accessPolicy.requireOwner(lesson.getCourse(), teacherId);
        List<Lesson> siblings = lessonRepository.findByCourseIdOrderByOrderIndexAsc(lesson.getCourse().getId());
        int position = siblings.indexOf(lesson);
        int target = up ? position - 1 : position + 1;
        if (position >= 0 && target >= 0 && target < siblings.size()) {
            Lesson other = siblings.get(target);
            int first = lesson.getOrderIndex();
            int second = other.getOrderIndex();
            lesson.changeOrder(second);
            other.changeOrder(first);
        }
        return lesson;
    }

    @Override
    @Transactional(readOnly = true)
    public LessonView getLessonView(Long userId, Long courseId, Long lessonId) {
        Lesson lesson = findLesson(lessonId);
        if (!lesson.getCourse().getId().equals(courseId)) {
            throw new ResourceNotFoundException("Урок не найден");
        }
        accessPolicy.requireMaterialsAccess(userId, lesson.getCourse());
        User user = accessPolicy.requireUser(userId);
        boolean student = user.getRole() == Role.STUDENT;

        List<Lesson> all = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        int position = all.indexOf(lesson);
        Lesson previous = position > 0 ? all.get(position - 1) : null;
        Lesson next = position >= 0 && position < all.size() - 1 ? all.get(position + 1) : null;
        Set<Long> completed = student
                ? new HashSet<>(lessonProgressRepository.findCompletedLessonIds(userId, courseId))
                : Set.of();
        return new LessonView(lesson.getCourse(), lesson, all, previous, next, completed, student);
    }

    @Override
    public void markCompleted(Long studentId, Long courseId, Long lessonId) {
        User student = accessPolicy.requireRole(studentId, Role.STUDENT);
        Lesson lesson = findLesson(lessonId);
        if (!lesson.getCourse().getId().equals(courseId)) {
            throw new ResourceNotFoundException("Урок не найден");
        }
        // Нельзя отметить урок курса, на который студент не записан.
        accessPolicy.requireEnrolled(studentId, courseId);
        LessonProgress progress = lessonProgressRepository.findByStudentIdAndLessonId(studentId, lessonId)
                .orElseGet(() -> new LessonProgress(student, lesson));
        progress.markCompleted();
        lessonProgressRepository.save(progress);
    }

    private Lesson findLesson(Long lessonId) {
        return lessonRepository.findDetailedById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Урок не найден"));
    }
}
