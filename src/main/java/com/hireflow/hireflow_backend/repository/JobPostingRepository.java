package com.hireflow.hireflow_backend.repository;

import com.hireflow.hireflow_backend.entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    List<JobPosting> findByLocationContainingIgnoreCase(String location);
}
