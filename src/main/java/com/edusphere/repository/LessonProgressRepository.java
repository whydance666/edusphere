package com.edusphere.repository;

import com.edusphere.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    Optional<LessonProgress> findByStudentIdAndLessonId(Long studentId, Long lessonId);

    @Query("select lp.lesson.id from LessonProgress lp "
            + "where lp.student.id = :studentId and lp.completed = true and lp.lesson.course.id = :courseId")
    List<Long> findCompletedLessonIds(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    /** Сколько уроков завершил студент в каждом курсе. */
    @Query("select lp.lesson.course.id as id, count(lp) as total from LessonProgress lp "
            + "where lp.student.id = :studentId and lp.completed = true group by lp.lesson.course.id")
    List<IdCount> countCompletedByCourse(@Param("studentId") Long studentId);

    /** Сколько уроков курса завершил каждый студент. */
    @Query("select lp.student.id as id, count(lp) as total from LessonProgress lp "
            + "where lp.lesson.course.id = :courseId and lp.completed = true group by lp.student.id")
    List<IdCount> countCompletedByStudent(@Param("courseId") Long courseId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from LessonProgress lp where lp.lesson.id in (select l.id from Lesson l where l.course.id = :courseId)")
    void deleteByCourseId(@Param("courseId") Long courseId);
}
