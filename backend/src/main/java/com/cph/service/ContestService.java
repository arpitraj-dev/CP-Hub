package com.cph.service;

import com.cph.dto.request.ContestFilterRequest;
import com.cph.dto.request.ContestRequest;
import com.cph.dto.response.ContestResponse;
import org.springframework.data.domain.Page;

/**
 * Business contract for contest management operations.
 *
 * <p>Programming to an interface decouples consumers (controllers, schedulers)
 * from the implementation, and makes unit-testing trivial via mocking.
 *
 * <p><b>Future extensions:</b> a caching decorator or an audit-logging
 * decorator can wrap this interface transparently via the Decorator pattern,
 * without modifying the implementation class.
 */
public interface ContestService {

    /**
     * Creates a new contest after validating uniqueness of the contest URL.
     *
     * @param request validated contest data
     * @return the persisted contest as a response DTO
     * @throws com.cph.exception.DuplicateContestException if the URL already exists
     */
    ContestResponse createContest(ContestRequest request);

    /**
     * Retrieves a single contest by its primary key.
     *
     * @param id the contest ID
     * @return the matching contest as a response DTO
     * @throws com.cph.exception.ContestNotFoundException if no contest exists with this ID
     */
    ContestResponse getContestById(Long id);

    /**
     * Returns a paginated, sorted, and optionally filtered list of contests.
     *
     * @param filterRequest encapsulates pagination, sorting, and filter parameters
     * @return a page of contest response DTOs
     */
    Page<ContestResponse> getAllContests(ContestFilterRequest filterRequest);

    /**
     * Fully updates an existing contest.
     *
     * @param id      the contest ID to update
     * @param request the new contest data
     * @return the updated contest as a response DTO
     * @throws com.cph.exception.ContestNotFoundException if no contest exists with this ID
     */
    ContestResponse updateContest(Long id, ContestRequest request);

    /**
     * Deletes a contest by its primary key.
     *
     * @param id the contest ID to delete
     * @throws com.cph.exception.ContestNotFoundException if no contest exists with this ID
     */
    void deleteContest(Long id);
}
