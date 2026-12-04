package com.edusphere.repository;

import com.edusphere.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    /** Каталог: q и category передаются как пустая строка, если фильтр не задан. */
    @Query("select c from Course c join fetch c.teacher "
            + "where c.published = true "
            + "and lower(c.title) like lower(concat('%', :q, '%')) "
            + "and (:category = '' or c.category = :category) "
            + "order by c.createdAt desc")
    List<Course> searchPublished(@Param("q") String q, @Param("category") String category);

    @Query("select distinct c.category from Course c where c.published = true order by c.category")
    List<String> findPublishedCategories();

    @Query("select c from Course c join fetch c.teacher where c.id = :id")
    Optional<Course> findWithTeacherById(@Param("id") Long id);

    @Query("select c from Course c join fetch c.teacher where c.teacher.id = :teacherId order by c.createdAt desc")
    List<Course> findByTeacher(@Param("teacherId") Long teacherId);

    @Query("select c from Course c join fetch c.teacher order by c.createdAt desc")
    List<Course> findAllWithTeacher();

    long countByPublishedTrue();
}
