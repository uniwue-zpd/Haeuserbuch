package de.uniwue.dachs.haeuserbuch_backend.utils.Mappers;

import de.uniwue.dachs.haeuserbuch_backend.DTO.JobDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.JobPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.model.Job;
import de.uniwue.dachs.haeuserbuch_backend.repository.JobRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class JobMapper {
    private final JobRepository jobRepository;

    public JobMapper(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    /** New {@link Job} entity from the given {@link JobDTO} (id and audit fields are ignored) */
    public Job DTOToJob(JobDTO jobDTO) {
        if (jobDTO == null) return null;
        Job job = new Job();
        job.setName(jobDTO.getName());
        job.setAltNames(jobDTO.getAltNames() != null ? new HashSet<>(jobDTO.getAltNames()) : new HashSet<>());
        job.setDescription(jobDTO.getDescription());
        job.setInternalNotes(jobDTO.getInternalNotes());
        job.setGeneralNotes(jobDTO.getGeneralNotes());
        return job;
    }

    /** Existing {@link Job} referenced by the given {@link JobPreviewDTO}; {@code null} if it has no id or does not exist */
    public Job PreviewDTOToJob(JobPreviewDTO jobPreviewDTO) {
        if (jobPreviewDTO == null || jobPreviewDTO.getId() == null) return null;
        return jobRepository.findById(jobPreviewDTO.getId()).orElse(null);
    }

    public JobDTO JobToDTO(Job job) {
        if (job == null) return null;
        JobDTO jobDTO = new JobDTO();
        jobDTO.setId(job.getId());
        jobDTO.setName(job.getName());
        jobDTO.setAltNames(job.getAltNames() != null ? new HashSet<>(job.getAltNames()) : new HashSet<>());
        jobDTO.setDescription(job.getDescription());
        jobDTO.setInternalNotes(job.getInternalNotes());
        jobDTO.setGeneralNotes(job.getGeneralNotes());
        jobDTO.setCreatedBy(job.getCreatedBy());
        jobDTO.setCreatedDate(job.getCreatedDate());
        jobDTO.setLastModifiedBy(job.getLastModifiedBy());
        jobDTO.setLastModifiedDate(job.getLastModifiedDate());
        return jobDTO;
    }

    public JobPreviewDTO JobToPreviewDTO(Job job) {
        if (job == null) return null;
        JobPreviewDTO jobPreviewDTO = new JobPreviewDTO();
        jobPreviewDTO.setId(job.getId());
        jobPreviewDTO.setName(job.getName());
        jobPreviewDTO.setDescription(job.getDescription());
        return jobPreviewDTO;
    }
}
