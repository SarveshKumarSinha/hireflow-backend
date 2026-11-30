package com.hireflow.hireflow_backend.service;

import com.hireflow.hireflow_backend.entity.JobPosting;
import com.hireflow.hireflow_backend.repository.JobPostingRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class JobPostingService {

    private final JobPostingRepository jobPostingRepository;

    public JobPostingService(JobPostingRepository jobPostingRepository) {
        this.jobPostingRepository = jobPostingRepository;
    }

    public JobPosting createJob(JobPosting job) {
        return jobPostingRepository.save(job);
    }

    public List<JobPosting> getAllJobs(String location) {
        if (location != null && !location.isBlank()) {
            return jobPostingRepository.findByLocationContainingIgnoreCase(location);
        }
        return jobPostingRepository.findAll();
    }
}
