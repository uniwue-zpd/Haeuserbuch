package de.uniwue.dachs.haeuserbuch_backend.controller;

import de.uniwue.dachs.haeuserbuch_backend.DTO.JobDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.JobPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterDTO;
import de.uniwue.dachs.haeuserbuch_backend.service.JobService;
import de.uniwue.dachs.haeuserbuch_backend.specification.JobSearchCriteria;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobController {
    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    /**
     * Unfiltered list of all occupations as full {@link JobDTO} objects, sorted by name.
     */
    @GetMapping("/all")
    public ResponseEntity<List<JobDTO>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    /**
     * Default view of the occupation search: a paginated list of {@link JobDTO} objects. Handles requests without a
     * {@code view} parameter or with {@code view=paginated}. All filters are optional; {@code name} matches the name
     * as well as the alternative names.
     */
    @GetMapping
    public ResponseEntity<Page<JobDTO>> getPaginatedJobs(
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC)
            Pageable pageable,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description
    ) {
        JobSearchCriteria criteria = new JobSearchCriteria(name, description);
        return ResponseEntity.ok(jobService.searchPaginated(criteria, pageable));
    }

    /**
     * Flat view of the occupation search ({@code view=flat}): an unpaginated list of lightweight
     * {@link JobPreviewDTO} objects. At least one filter is required; use {@code /all} for an unfiltered list.
     */
    @GetMapping(params = "view=flat")
    public ResponseEntity<List<JobPreviewDTO>> getFlatJobs(
            Sort sort,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description
    ) {
        JobSearchCriteria criteria = new JobSearchCriteria(name, description);
        if (criteria.isEmpty()) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(jobService.searchFlat(criteria, sort));
    }

    /**
     * Single occupation as full {@link JobDTO}; {@code 404} if it does not exist.
     */
    @GetMapping("/{id}")
    public ResponseEntity<JobDTO> getJobById(@PathVariable Long id) {
        return jobService.getJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).build());
    }

    /**
     * Creates an occupation; returns the created {@link JobDTO} with {@code 201}.
     */
    @PostMapping
    public ResponseEntity<JobDTO> createJob(@RequestBody JobDTO jobDTO) {
        JobDTO createdJob = jobService.createJob(jobDTO);
        return ResponseEntity.status(201).body(createdJob);
    }

    /**
     * Updates an existing occupation; {@code 404} if it does not exist.
     */
    @PutMapping("/{id}")
    public ResponseEntity<JobDTO> updateJob(@PathVariable Long id, @RequestBody JobDTO jobDTO) {
        try {
            return ResponseEntity.ok(jobService.updateJob(id, jobDTO));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(404).build();
        }
    }

    /**
     * Deletes an occupation; {@code 204} on success, {@code 404} if it does not exist,
     * {@code 409} if it is still assigned to persons.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        try {
            jobService.deleteJob(id);
            return ResponseEntity.status(204).build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(404).build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).build();
        }
    }

    /**
     * Occupation register: paged occupations with their related entries, filtered by name or alternative name.
     * {@code type} is either "persons" (persons with the occupation) or "citizenships" (citizenships whose citizen,
     * guarantor or mentioned person has the occupation).
     */
    @GetMapping("/register")
    public ResponseEntity<Page<? extends RegisterDTO<?>>> getRegister(
            @RequestParam(name = "type") String type,
            @RequestParam(name = "name", required = false) String name,
            Pageable pageable
    ) {
        return switch (type) {
            case "persons" -> ResponseEntity.ok(jobService.getPersonRegister(name, pageable));
            case "citizenships" -> ResponseEntity.ok(jobService.getCitizenshipRegister(name, pageable));
            default -> ResponseEntity.badRequest().build();
        };
    }
}
