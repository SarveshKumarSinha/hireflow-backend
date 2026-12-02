package com.hireflow.hireflow_backend.service;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import com.hireflow.hireflow_backend.dto.ApplicationRequest;
import com.hireflow.hireflow_backend.entity.ApplicationStatus;
import com.hireflow.hireflow_backend.entity.JobApplication;
import com.hireflow.hireflow_backend.entity.JobPosting;
import com.hireflow.hireflow_backend.entity.Role;
import com.hireflow.hireflow_backend.entity.User;
import com.hireflow.hireflow_backend.exception.BadRequestException;
import com.hireflow.hireflow_backend.exception.DuplicateResourceException;
import com.hireflow.hireflow_backend.exception.ResourceNotFoundException;
import com.hireflow.hireflow_backend.repository.JobPostingRepository;
import com.hireflow.hireflow_backend.repository.UserRepository;


public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);
    List<JobApplication> findByCandidateId(Long candidateId);
    List<JobApplication> findByJobId(Long jobId);
}


@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobPostingRepository jobRepository;
    private final UserRepository userRepository;

    public JobApplicationService(JobApplicationRepository applicationRepository,
                                 JobPostingRepository jobRepository,
                                 UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    public JobApplication applyToJob(ApplicationRequest request) {
        JobPosting job = jobRepository.findById(request.getJobId())
            .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + request.getJobId()));

        User candidate = userRepository.findById(request.getCandidateId())
            .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + request.getCandidateId()));

        if (candidate.getRole() != Role.CANDIDATE) {
            throw new BadRequestException("Only users with role CANDIDATE can apply to jobs.");
        }

        if (applicationRepository.existsByJobIdAndCandidateId(job.getId(), candidate.getId())) {
            throw new DuplicateResourceException("Candidate has already applied to this job.");
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setResumeUrl(request.getResumeUrl());
        application.setCoverNote(request.getCoverNote());
        return applicationRepository.save(application);
    }

    public List<JobApplication> getApplicationsByCandidate(Long candidateId) {
        if (!userRepository.existsById(candidateId)) {
            throw new ResourceNotFoundException("Candidate not found with id: " + candidateId);
        }
        return applicationRepository.findByCandidateId(candidateId);
    }

    public List<JobApplication> getApplicationsByJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found with id: " + jobId);
        }
        return applicationRepository.findByJobId(jobId);
    }
    
    public JobApplication getApplicationById(Long id) {
        return applicationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    public JobApplication updateApplicationStatus(Long id, ApplicationStatus newStatus) {
        JobApplication application = getApplicationById(id);
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

}
