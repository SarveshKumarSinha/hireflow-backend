package com.hireflow.hireflow_backend.service;

import com.hireflow.hireflow_backend.entity.JobPosting;
import com.hireflow.hireflow_backend.exception.ResourceNotFoundException;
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

    public JobPosting getJobById(Long id) {
        return jobPostingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    public JobPosting updateJob(Long id, JobPosting updatedJob) {
        JobPosting existing = getJobById(id);
        existing.setTitle(updatedJob.getTitle());
        existing.setCompany(updatedJob.getCompany());
        existing.setLocation(updatedJob.getLocation());
        existing.setSalaryRange(updatedJob.getSalaryRange());
        existing.setDescription(updatedJob.getDescription());
        return jobPostingRepository.save(existing);
    }

    public void deleteJob(Long id) {
        JobPosting existing = getJobById(id);
        jobPostingRepository.delete(existing);
    }
}
