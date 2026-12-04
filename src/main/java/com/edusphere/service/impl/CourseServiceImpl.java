package com.edusphere.service.impl;

import com.edusphere.dto.CourseCard;
import com.edusphere.dto.CourseDetails;
import com.edusphere.dto.CourseForm;
import com.edusphere.entity.Assignment;
import com.edusphere.entity.Course;
import com.edusphere.entity.Lesson;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.enums.SubmissionStatus;
import com.edusphere.exception.BusinessException;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.AssignmentRepository;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.IdCount;
import com.edusphere.repository.LessonProgressRepository;
import com.edusphere.repository.LessonRepository;
import com.edusphere.repository.SubmissionRepository;
import com.edusphere.repository.UserRepository;
import com.edusphere.service.AccessPolicy;
import com.edusphere.service.CourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final UserRepository userRepository;
    private final AccessPolicy accessPolicy;

    public CourseServiceImpl(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository,
                             LessonRepository lessonRepository, AssignmentRepository assignmentRepository,
                             SubmissionRepository submissionRepository,
                             LessonProgressRepository lessonProgressRepository,
                             UserRepository userRepository, AccessPolicy accessPolicy) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.userRepository = userRepository;
        this.accessPolicy = accessPolicy;
    }

    // ---------- Чтение ----------

    @Override
    @Transactional(readOnly = true)
    public List<CourseCard> getPublishedCards(String query, String category) {
        List<Course> courses = courseRepository.searchPublished(
                query == null ? "" : query.trim(), category == null ? "" : category.trim());
        return toCards(courses, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseCard> getPopularCards(int limit) {
        return toCards(courseRepository.searchPublished("", ""), false).stream()
                .sorted(Comparator.comparingLong(CourseCard::getStudentCount).reversed())
                .limit(limit)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getCategories() {
        return courseRepository.findPublishedCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDetails getDetails(Long courseId, Long viewerId) {
        Course course = findCourse(courseId);
        User viewer = viewerId == null ? null : userRepository.findById(viewerId).orElse(null);

        boolean admin = viewer != null && viewer.getRole() == Role.ADMIN;
        boolean owner = viewer != null && viewer.getRole() == Role.TEACHER
                && course.getTeacher().getId().equals(viewer.getId());
        boolean student = viewer != null && viewer.getRole() == Role.STUDENT;

        // Черновики видны только владельцу и администратору.
        if (!course.isPublished() && !owner && !admin) {
            throw new ResourceNotFoundException("Курс не найден");
        }

        boolean enrolled = student && enrollmentRepository.existsByStudentIdAndCourseId(viewerId, courseId);
        List<Lesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        List<Assignment> assignments = assignmentRepository.findByCourseIdOrderByCreatedAtAsc(courseId);
        Set<Long> completed = enrolled
                ? new HashSet<>(lessonProgressRepository.findCompletedLessonIds(viewerId, courseId))
                : Set.of();
        int percent = lessons.isEmpty() ? 0 : completed.size() * 100 / lessons.size();
        Long nextLessonId = lessons.stream().map(Lesson::getId)
                .filter(id -> !completed.contains(id)).findFirst()
                .orElse(lessons.isEmpty() ? null : lessons.get(0).getId());

        return new CourseDetails(course, lessons, assignments, enrollmentRepository.countByCourseId(courseId),
                student, enrolled, owner, admin, owner || admin || enrolled, completed, percent, nextLessonId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseCard> getTeacherCards(Long teacherId) {
        return toCards(courseRepository.findByTeacher(teacherId), true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseCard> getAllCards() {
        return toCards(courseRepository.findAllWithTeacher(), false);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseForm getCourseForm(Long teacherId, Long courseId) {
        Course course = findCourse(courseId);
        accessPolicy.requireOwner(course, teacherId);
        CourseForm form = new CourseForm();
        form.setTitle(course.getTitle());
        form.setDescription(course.getDescription());
        form.setCategory(course.getCategory());
        return form;
    }

    // ---------- Изменение ----------

    @Override
    public Course create(Long teacherId, CourseForm form) {
        User teacher = accessPolicy.requireRole(teacherId, Role.TEACHER);
        return courseRepository.save(new Course(form.getTitle(), form.getDescription(), form.getCategory(), teacher));
    }

    @Override
    public Course update(Long teacherId, Long courseId, CourseForm form) {
        Course course = findCourse(courseId);
        accessPolicy.requireOwner(course, teacherId);
        course.update(form.getTitle(), form.getDescription(), form.getCategory());
        return course;
    }

    @Override
    public void publish(Long teacherId, Long courseId) {
        Course course = findCourse(courseId);
        accessPolicy.requireOwner(course, teacherId);
        course.publish();
    }

    @Override
    public void unpublish(Long teacherId, Long courseId) {
        Course course = findCourse(courseId);
        accessPolicy.requireOwner(course, teacherId);
        course.unpublish();
    }

    @Override
    public void deleteByTeacher(Long teacherId, Long courseId) {
        Course course = findCourse(courseId);
        accessPolicy.requireOwner(course, teacherId);
        if (course.isPublished()) {
            throw new BusinessException("Опубликованный курс удалить нельзя — сначала снимите его с публикации");
        }
        removeWithDependencies(courseId);
    }

    @Override
    public void deleteByAdmin(Long adminId, Long courseId) {
        accessPolicy.requireRole(adminId, Role.ADMIN);
        findCourse(courseId);
        removeWithDependencies(courseId);
    }

    /** Удаление не «молчаливое»: зависимые данные удаляются явно и в правильном порядке. */
    private void removeWithDependencies(Long courseId) {
        submissionRepository.deleteByCourseId(courseId);
        lessonProgressRepository.deleteByCourseId(courseId);
        enrollmentRepository.deleteByCourseId(courseId);
        courseRepository.deleteById(courseId); // уроки и задания удаляются каскадом (композиция)
    }

    // ---------- Вспомогательные методы ----------

    private Course findCourse(Long courseId) {
        return courseRepository.findWithTeacherById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Курс не найден"));
    }

    /** Пакетный подсчёт: 3–4 запроса на весь список вместо N+1. */
    private List<CourseCard> toCards(List<Course> courses, boolean withPending) {
        if (courses.isEmpty()) {
            return List.of();
        }
        List<Long> ids = courses.stream().map(Course::getId).toList();
        Map<Long, Long> students = IdCount.toMap(enrollmentRepository.countByCourseIds(ids));
        Map<Long, Long> lessons = IdCount.toMap(lessonRepository.countByCourseIds(ids));
        Map<Long, Long> assignments = IdCount.toMap(assignmentRepository.countByCourseIds(ids));
        Map<Long, Long> pending = withPending
                ? IdCount.toMap(submissionRepository.countByCourseIdsAndStatuses(ids, SubmissionStatus.AWAITING_REVIEW))
                : Map.of();
        return courses.stream().map(c -> new CourseCard(
                c.getId(), c.getTitle(), c.getDescription(), c.getCategory(), c.getTeacher().getFullName(),
                c.isPublished(), c.getCreatedAt(),
                students.getOrDefault(c.getId(), 0L), lessons.getOrDefault(c.getId(), 0L),
                assignments.getOrDefault(c.getId(), 0L), pending.getOrDefault(c.getId(), 0L))).toList();
    }
}
