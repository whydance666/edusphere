package com.edusphere.repository;

import com.edusphere.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    long countByCourseId(Long courseId);

    @Query("select e from Enrollment e join fetch e.course c join fetch c.teacher "
            + "where e.student.id = :studentId order by e.enrolledAt desc")
    List<Enrollment> findByStudentWithCourse(@Param("studentId") Long studentId);

    @Query("select e from Enrollment e join fetch e.student where e.course.id = :courseId order by e.enrolledAt")
    List<Enrollment> findByCourseWithStudent(@Param("courseId") Long courseId);

    @Query("select e.course.id as id, count(e) as total from Enrollment e where e.course.id in :ids group by e.course.id")
    List<IdCount> countByCourseIds(@Param("ids") Collection<Long> ids);

    @Query("select count(e) from Enrollment e where e.course.teacher.id = :teacherId")
    long countByTeacherId(@Param("teacherId") Long teacherId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Enrollment e where e.course.id = :courseId")
    void deleteByCourseId(@Param("courseId") Long courseId);
}
