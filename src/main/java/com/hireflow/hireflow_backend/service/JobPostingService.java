package com.hireflow.hireflow_backend.service;

import com.hireflow.hireflow_backend.entity.JobPosting;
import com.hireflow.hireflow_backend.exception.ResourceNotFoundException;
import com.hireflow.hireflow_backend.repository.JobPostingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class JobPostingService {

    private final JobPostingRepository jobPostingRepository;

    public JobPostingService(JobPostingRepository jobPostingRepository) {
        this.jobPostingRepository = jobPostingRepository;
    }

    public JobPosting createJob(JobPosting job) {
        return jobPostingRepository.save(job);
    }

    public Page<JobPosting> searchJobs(String title, String location, String company,
                                       int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("asc")
            ? Sort.by(sortBy).ascending()
            : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        String titleFilter = (title != null && !title.isBlank()) ? title.trim() : null;
        String locationFilter = (location != null && !location.isBlank()) ? location.trim() : null;
        String companyFilter = (company != null && !company.isBlank()) ? company.trim() : null;

        return jobPostingRepository.searchJobs(titleFilter, locationFilter, companyFilter, pageable);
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
