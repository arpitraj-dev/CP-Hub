package com.cph.service.impl;

import com.cph.dto.request.ContestFilterRequest;
import com.cph.dto.request.ContestRequest;
import com.cph.dto.response.ContestResponse;
import com.cph.entity.Contest;
import com.cph.exception.ContestNotFoundException;
import com.cph.exception.DuplicateContestException;
import com.cph.mapper.ContestMapper;
import com.cph.repository.ContestRepository;
import com.cph.service.ContestService;
import com.cph.specification.ContestSpecifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Production implementation of {@link ContestService}.
 *
 * <p>All public methods are transactional. Read-only operations use
 * {@code readOnly = true} to allow Hibernate query optimisations
 * (no dirty-checking, no flush at transaction end).
 */
@Service
@Transactional(readOnly = true)
public class ContestServiceImpl implements ContestService {

    private static final Logger log = LoggerFactory.getLogger(ContestServiceImpl.class);

    private final ContestRepository contestRepository;

    public ContestServiceImpl(ContestRepository contestRepository) {
        this.contestRepository = contestRepository;
    }

    @Override
    @Transactional
    public ContestResponse createContest(ContestRequest request) {
        log.info("Creating contest: title='{}', platform={}", request.getTitle(), request.getPlatform());
        guardAgainstDuplicateUrl(request.getContestUrl());

        Contest entity = ContestMapper.toEntity(request);
        Contest saved = contestRepository.save(entity);

        log.info("Contest created: id={}", saved.getId());
        return ContestMapper.toResponse(saved);
    }

    @Override
    public ContestResponse getContestById(Long id) {
        log.debug("Fetching contest: id={}", id);
        Contest entity = findOrThrow(id);
        return ContestMapper.toResponse(entity);
    }

    @Override
    public Page<ContestResponse> getAllContests(ContestFilterRequest filter) {
        log.debug("Listing contests: platform={}, status={}, page={}, size={}",
                filter.getPlatform(), filter.getStatus(), filter.getPage(), filter.getSize());

        Specification<Contest> spec = buildSpecification(filter);
        Pageable pageable = buildPageable(filter);

        return contestRepository.findAll(spec, pageable)
                .map(ContestMapper::toResponse);
    }

    @Override
    @Transactional
    public ContestResponse updateContest(Long id, ContestRequest request) {
        log.info("Updating contest: id={}", id);
        Contest entity = findOrThrow(id);

        boolean urlChanged = !entity.getContestUrl().equals(request.getContestUrl());
        if (urlChanged) {
            guardAgainstDuplicateUrl(request.getContestUrl());
        }

        ContestMapper.updateEntity(entity, request);
        Contest updated = contestRepository.save(entity);

        log.info("Contest updated: id={}", updated.getId());
        return ContestMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteContest(Long id) {
        log.info("Deleting contest: id={}", id);
        Contest entity = findOrThrow(id);
        contestRepository.delete(entity);
        log.info("Contest deleted: id={}", id);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private Contest findOrThrow(Long id) {
        return contestRepository.findById(id)
                .orElseThrow(() -> new ContestNotFoundException(id));
    }

    private void guardAgainstDuplicateUrl(String contestUrl) {
        if (contestRepository.existsByContestUrl(contestUrl)) {
            throw new DuplicateContestException(contestUrl);
        }
    }

    private Specification<Contest> buildSpecification(ContestFilterRequest filter) {
        return Specification
                .where(ContestSpecifications.hasPlatform(filter.getPlatform()))
                .and(ContestSpecifications.hasStatus(filter.getStatus()))
                .and(ContestSpecifications.hasTitle(filter.getTitle()));
    }

    private Pageable buildPageable(ContestFilterRequest filter) {
        Sort.Direction direction = "desc".equalsIgnoreCase(filter.getSortDir())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, filter.getSortBy());
        return PageRequest.of(filter.getPage(), filter.getSize(), sort);
    }
}
