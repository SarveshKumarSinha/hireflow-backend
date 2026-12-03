package com.hireflow.hireflow_backend;

import com.hireflow.hireflow_backend.dto.ApplicationRequest;
import com.hireflow.hireflow_backend.entity.*;
import com.hireflow.hireflow_backend.exception.BadRequestException;
import com.hireflow.hireflow_backend.exception.DuplicateResourceException;
import com.hireflow.hireflow_backend.repository.*;
import com.hireflow.hireflow_backend.service.JobApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private JobPostingRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobApplicationService applicationService;

    private JobPosting sampleJob;
    private User candidateUser;
    private User recruiterUser;

    @BeforeEach
    void setUp() {
        sampleJob = new JobPosting();
        sampleJob.setId(1L);
        sampleJob.setTitle("Java Backend Developer");

        candidateUser = new User();
        candidateUser.setId(2L);
        candidateUser.setRole(Role.CANDIDATE);

        recruiterUser = new User();
        recruiterUser.setId(1L);
        recruiterUser.setRole(Role.RECRUITER);
    }

    @Test
    void applyToJob_Success_WhenValidCandidate() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(1L);
        request.setCandidateId(2L);
        request.setResumeUrl("https://example.com");

        when(jobRepository.findById(1L)).thenReturn(Optional.of(sampleJob));
        when(userRepository.findById(2L)).thenReturn(Optional.of(candidateUser));
        when(applicationRepository.existsByJobIdAndCandidateId(1L, 2L)).thenReturn(false);
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        JobApplication result = applicationService.applyToJob(request);

        assertNotNull(result);
        assertEquals(ApplicationStatus.APPLIED, result.getStatus());
        verify(applicationRepository, times(1)).save(any(JobApplication.class));
    }

    @Test
    void applyToJob_ThrowsBadRequest_WhenRecruiterApplies() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(1L);
        request.setCandidateId(1L);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(sampleJob));
        when(userRepository.findById(1L)).thenReturn(Optional.of(recruiterUser));

        assertThrows(BadRequestException.class, () -> applicationService.applyToJob(request));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToJob_ThrowsDuplicate_WhenAlreadyApplied() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(1L);
        request.setCandidateId(2L);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(sampleJob));
        when(userRepository.findById(2L)).thenReturn(Optional.of(candidateUser));
        when(applicationRepository.existsByJobIdAndCandidateId(1L, 2L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> applicationService.applyToJob(request));
        verify(applicationRepository, never()).save(any());
    }
}
