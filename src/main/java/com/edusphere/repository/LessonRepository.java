package com.edusphere.repository;

import com.edusphere.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseIdOrderByOrderIndexAsc(Long courseId);

    long countByCourseId(Long courseId);

    @Query("select l from Lesson l join fetch l.course c join fetch c.teacher where l.id = :id")
    Optional<Lesson> findDetailedById(@Param("id") Long id);

    @Query("select l.course.id as id, count(l) as total from Lesson l where l.course.id in :ids group by l.course.id")
    List<IdCount> countByCourseIds(@Param("ids") Collection<Long> ids);
}
