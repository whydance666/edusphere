package com.edusphere.repository;

import com.edusphere.entity.Submission;
import com.edusphere.enums.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    @Query("select s from Submission s join fetch s.student where s.assignment.id = :assignmentId "
            + "order by s.updatedAt desc")
    List<Submission> findByAssignmentWithStudent(@Param("assignmentId") Long assignmentId);

    @Query("select s from Submission s join fetch s.student join fetch s.assignment a join fetch a.course c "
            + "join fetch c.teacher where s.id = :id")
    Optional<Submission> findDetailedById(@Param("id") Long id);

    @Query("select s from Submission s join fetch s.assignment a join fetch a.course "
            + "where s.student.id = :studentId order by s.updatedAt desc")
    List<Submission> findByStudentWithAssignment(@Param("studentId") Long studentId);

    @Query("select s from Submission s where s.student.id = :studentId and s.assignment.id in :ids")
    List<Submission> findByStudentAndAssignmentIds(@Param("studentId") Long studentId,
                                                   @Param("ids") Collection<Long> ids);

    @Query("select s.assignment.id as id, count(s) as total from Submission s "
            + "where s.assignment.id in :ids and s.status <> com.edusphere.enums.SubmissionStatus.NOT_SUBMITTED "
            + "group by s.assignment.id")
    List<IdCount> countSubmittedByAssignmentIds(@Param("ids") Collection<Long> ids);

    @Query("select s.assignment.id as id, count(s) as total from Submission s "
            + "where s.assignment.id in :ids and s.status in :statuses group by s.assignment.id")
    List<IdCount> countByAssignmentIdsAndStatuses(@Param("ids") Collection<Long> ids,
                                                  @Param("statuses") Collection<SubmissionStatus> statuses);

    @Query("select s.assignment.course.id as id, count(s) as total from Submission s "
            + "where s.assignment.course.id in :ids and s.status in :statuses group by s.assignment.course.id")
    List<IdCount> countByCourseIdsAndStatuses(@Param("ids") Collection<Long> ids,
                                              @Param("statuses") Collection<SubmissionStatus> statuses);

    @Query("select count(s) from Submission s where s.assignment.course.teacher.id = :teacherId "
            + "and s.status in :statuses")
    long countByTeacherIdAndStatuses(@Param("teacherId") Long teacherId,
                                     @Param("statuses") Collection<SubmissionStatus> statuses);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Submission s where s.assignment.id in (select a.id from Assignment a where a.course.id = :courseId)")
    void deleteByCourseId(@Param("courseId") Long courseId);
}
