package com.taskflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.taskflow.model.Project;


public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("select distinct p from Project p left join p.members m " +
           "where p.owner.email = :email or m.email = :email")
    List<Project> findAllForUser(@Param("email") String email);
}