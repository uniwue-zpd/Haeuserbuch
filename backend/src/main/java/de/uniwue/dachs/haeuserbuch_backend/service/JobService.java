package de.uniwue.dachs.haeuserbuch_backend.service;

import de.uniwue.dachs.haeuserbuch_backend.DTO.JobDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.CitizenshipPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.JobPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PersonPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterEntryRow;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterRow;
import de.uniwue.dachs.haeuserbuch_backend.model.Job;
import de.uniwue.dachs.haeuserbuch_backend.repository.JobRepository;
import de.uniwue.dachs.haeuserbuch_backend.search.SearchIndexAffecting;
import de.uniwue.dachs.haeuserbuch_backend.specification.JobSearchCriteria;
import de.uniwue.dachs.haeuserbuch_backend.specification.JobSpecification;
import de.uniwue.dachs.haeuserbuch_backend.utils.Mappers.JobMapper;
import de.uniwue.dachs.haeuserbuch_backend.utils.Mappers.PersonMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static de.uniwue.dachs.haeuserbuch_backend.utils.RegisterUtils.*;

@Service
public class JobService {
    private final JobRepository jobRepository;
    private final JobMapper jobMapper;
    private final PersonMapper personMapper;
    private final CitizenshipService citizenshipService;

    public JobService(JobRepository jobRepository,
                      JobMapper jobMapper,
                      PersonMapper personMapper,
                      CitizenshipService citizenshipService) {
        this.jobRepository = jobRepository;
        this.jobMapper = jobMapper;
        this.personMapper = personMapper;
        this.citizenshipService = citizenshipService;
    }

    /**
     * GET all occupations
     * @return {@link List} of all occupations as {@link JobDTO} objects, sorted by name
     */
    @Transactional(readOnly = true)
    public List<JobDTO> getAllJobs() {
        return jobRepository.findAll(Sort.by("name")).stream()
                .map(jobMapper::JobToDTO)
                .toList();
    }

    /**
     * GET a {@link Page} of occupations matching the given criteria
     * @param criteria {@link JobSearchCriteria}; {@code null} values and blank strings are ignored
     * @param pageable paging params
     * @return {@link Page} of {@link JobDTO} objects matching the criteria
     */
    @Transactional(readOnly = true)
    public Page<JobDTO> searchPaginated(JobSearchCriteria criteria, Pageable pageable) {
        return jobRepository.findAll(buildSpecification(criteria), pageable)
                .map(jobMapper::JobToDTO);
    }

    /**
     * GET an unpaged list of occupation previews matching the given criteria
     * @param criteria {@link JobSearchCriteria}; {@code null} values and blank strings are ignored
     * @param sort sort order; sorted by name if unsorted
     * @return {@link List} of {@link JobPreviewDTO} objects
     */
    @Transactional(readOnly = true)
    public List<JobPreviewDTO> searchFlat(JobSearchCriteria criteria, Sort sort) {
        Sort effectiveSort = sort == null || sort.isUnsorted() ? Sort.by("name") : sort;
        return jobRepository.findAll(buildSpecification(criteria), effectiveSort).stream()
                .map(jobMapper::JobToPreviewDTO)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * GET occupation by ID
     * @param id of the occupation
     * @return {@link Optional} of {@link JobDTO}
     */
    @Transactional(readOnly = true)
    public Optional<JobDTO> getJobById(Long id) {
        return jobRepository.findById(id)
                .map(jobMapper::JobToDTO);
    }

    /**
     * POST create a new occupation
     * @param jobDTO {@link JobDTO} to be created
     * @return the created {@link JobDTO}
     */
    @Transactional
    @SearchIndexAffecting
    public JobDTO createJob(JobDTO jobDTO) {
        return jobMapper.JobToDTO(jobRepository.save(jobMapper.DTOToJob(jobDTO)));
    }

    /**
     * PUT update an existing occupation
     * @param id of the occupation to update
     * @param jobDTO {@link JobDTO} with updated data
     * @return the updated {@link JobDTO}
     * @throws EntityNotFoundException if the occupation with the given ID does not exist
     */
    @Transactional
    @SearchIndexAffecting
    public JobDTO updateJob(Long id, JobDTO jobDTO) {
        return jobRepository.findById(id)
                .map(existingEntity -> {
                    existingEntity.setName(jobDTO.getName());
                    existingEntity.setAltNames(jobDTO.getAltNames() != null ? new HashSet<>(jobDTO.getAltNames()) : new HashSet<>());
                    existingEntity.setDescription(jobDTO.getDescription());
                    existingEntity.setInternalNotes(jobDTO.getInternalNotes());
                    existingEntity.setGeneralNotes(jobDTO.getGeneralNotes());
                    return jobMapper.JobToDTO(jobRepository.save(existingEntity));
                })
                .orElseThrow(() -> new EntityNotFoundException("Job with ID " + id + " does not exist."));
    }

    /**
     * DELETE an occupation by its ID
     * @param id of the occupation to be deleted
     * @throws EntityNotFoundException if the occupation with the given ID does not exist
     * @throws DataIntegrityViolationException if the occupation is still assigned to persons
     */
    @Transactional
    @SearchIndexAffecting
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new EntityNotFoundException("Job with ID " + id + " does not exist.");
        }
        jobRepository.deleteById(id);
        jobRepository.flush();
    }

    private Specification<Job> buildSpecification(JobSearchCriteria c) {
        Specification<Job> spec = Specification.where(null);
        if (c == null) return spec;
        if (hasText(c.name())) spec = spec.and(JobSpecification.hasName(c.name()));
        if (hasText(c.description())) spec = spec.and(JobSpecification.hasDescription(c.description()));
        return spec;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Page of occupations of at least one person, each with its persons.
     * Occupations are sorted by name and filtered by name or alternative name.
     */
    @Transactional(readOnly = true)
    public Page<RegisterDTO<PersonPreviewDTO>> getPersonRegister(String name, Pageable pageable) {
        Page<RegisterRow> jobs = jobRepository.findPersonRegisterJobs(normalizeName(name), unsorted(pageable));
        Map<Long, List<PersonPreviewDTO>> persons = personsByGroup(personRows(jobs), personMapper::RegisterEntryRowToPreviewDTO);
        return jobs.map(job -> new RegisterDTO<>(job.id(), job.name(), persons.getOrDefault(job.id(), List.of())));
    }

    /**
     * Page of occupations of a citizen, guarantor or mentioned person of at least one citizenship,
     * each with these citizenships. Occupations are sorted by name and filtered by name or alternative name.
     */
    @Transactional(readOnly = true)
    public Page<RegisterDTO<CitizenshipPreviewDTO>> getCitizenshipRegister(String name, Pageable pageable) {
        Page<RegisterRow> jobs = jobRepository.findCitizenshipRegisterJobs(normalizeName(name), unsorted(pageable));
        Map<Long, List<CitizenshipPreviewDTO>> citizenships =
                citizenshipService.getPreviewsByPersonGroups(personIdsByGroup(personRows(jobs)));
        return jobs.map(job -> new RegisterDTO<>(job.id(), job.name(), citizenships.getOrDefault(job.id(), List.of())));
    }

    /** Persons with one of the given occupations */
    private Stream<RegisterEntryRow> personRows(Page<RegisterRow> jobs) {
        List<Long> jobIds = jobs.map(RegisterRow::id).toList();
        if (jobIds.isEmpty()) return Stream.empty();
        return jobRepository.findPersonEntries(jobIds).stream();
    }
}
