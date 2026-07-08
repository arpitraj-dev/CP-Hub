package com.cph.controller;

import com.cph.dto.request.ContestFilterRequest;
import com.cph.dto.request.ContestRequest;
import com.cph.dto.response.ApiResponse;
import com.cph.dto.response.ContestResponse;
import com.cph.service.ContestService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing contest CRUD and filtered listing endpoints.
 *
 * <p>The controller is intentionally thin: every method validates the
 * inbound DTO, delegates to {@link ContestService}, and wraps the result
 * in the standard {@link ApiResponse} envelope. No business logic lives here.
 *
 * <p><b>Base path:</b> {@code /api/v1/contests} — versioned from day one so
 * breaking changes can be introduced on {@code /api/v2/} without affecting
 * existing consumers.
 */
@RestController
@RequestMapping("/api/v1/contests")
public class ContestController {

    private static final Logger log = LoggerFactory.getLogger(ContestController.class);

    private final ContestService contestService;

    public ContestController(ContestService contestService) {
        this.contestService = contestService;
    }

    /** POST /api/v1/contests — create a new contest. */
    @PostMapping
    public ResponseEntity<ApiResponse<ContestResponse>> createContest(
            @Valid @RequestBody ContestRequest request) {

        log.info("POST /api/v1/contests — title='{}'", request.getTitle());
        ContestResponse created = contestService.createContest(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Contest created successfully", created));
    }

    /** GET /api/v1/contests/{id} — fetch a single contest. */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContestResponse>> getContestById(
            @PathVariable Long id) {

        log.debug("GET /api/v1/contests/{}", id);
        ContestResponse contest = contestService.getContestById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Contest retrieved successfully", contest));
    }

    /** GET /api/v1/contests — paginated, sorted, filtered listing. */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ContestResponse>>> getAllContests(
            @Valid ContestFilterRequest filterRequest) {

        log.debug("GET /api/v1/contests — filters={}", filterRequest);
        Page<ContestResponse> page = contestService.getAllContests(filterRequest);

        return ResponseEntity.ok(
                ApiResponse.success("Contests retrieved successfully", page));
    }

    /** PUT /api/v1/contests/{id} — full update of an existing contest. */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContestResponse>> updateContest(
            @PathVariable Long id,
            @Valid @RequestBody ContestRequest request) {

        log.info("PUT /api/v1/contests/{}", id);
        ContestResponse updated = contestService.updateContest(id, request);

        return ResponseEntity.ok(
                ApiResponse.success("Contest updated successfully", updated));
    }

    /** DELETE /api/v1/contests/{id} — remove a contest. */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteContest(
            @PathVariable Long id) {

        log.info("DELETE /api/v1/contests/{}", id);
        contestService.deleteContest(id);

        return ResponseEntity.ok(
                ApiResponse.success("Contest deleted successfully"));
    }
}
