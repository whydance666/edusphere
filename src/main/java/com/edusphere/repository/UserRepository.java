package com.edusphere.repository;

import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRole(Role role);

    List<User> findAllByOrderByCreatedAtDesc();

    @Query("select u from User u where lower(u.firstName) like lower(concat('%', :q, '%')) "
            + "or lower(u.lastName) like lower(concat('%', :q, '%')) "
            + "or lower(u.email) like lower(concat('%', :q, '%')) order by u.createdAt desc")
    List<User> search(@Param("q") String q);
}
