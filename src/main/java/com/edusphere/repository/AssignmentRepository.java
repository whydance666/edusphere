package com.edusphere.repository;

import com.edusphere.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseIdOrderByCreatedAtAsc(Long courseId);

    @Query("select a from Assignment a join fetch a.course c join fetch c.teacher where a.id = :id")
    Optional<Assignment> findWithCourseById(@Param("id") Long id);

    @Query("select a from Assignment a join fetch a.course c where c.id in :courseIds")
    List<Assignment> findByCourseIds(@Param("courseIds") Collection<Long> courseIds);

    @Query("select a.course.id as id, count(a) as total from Assignment a where a.course.id in :ids group by a.course.id")
    List<IdCount> countByCourseIds(@Param("ids") Collection<Long> ids);

    @Query("select count(a) from Assignment a where a.course.teacher.id = :teacherId")
    long countByTeacherId(@Param("teacherId") Long teacherId);
}
