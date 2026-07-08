package com.cph.aggregation.service.impl;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.dto.PersistResult;
import com.cph.aggregation.mapper.ExternalContestMapper;
import com.cph.aggregation.service.ContestAggregationPersistenceService;
import com.cph.entity.Contest;
import com.cph.repository.ContestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Transactional implementation of {@link ContestAggregationPersistenceService}.
 *
 * <p>Applies upsert logic per contest: inserts new records and updates
 * existing ones based on the composite lookup strategy
 * (platform + providerContestId, or platform + contestUrl as fallback).
 */
@Service
public class ContestAggregationPersistenceServiceImpl implements ContestAggregationPersistenceService {

    private static final Logger log = LoggerFactory.getLogger(ContestAggregationPersistenceServiceImpl.class);

    private final ContestRepository contestRepository;
    private final Clock clock;

    public ContestAggregationPersistenceServiceImpl(ContestRepository contestRepository, Clock clock) {
        this.contestRepository = contestRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public PersistResult persistContests(List<ExternalContest> externalContests) {
        int saved = 0;
        int updated = 0;
        int skipped = 0;

        for (ExternalContest external : externalContests) {
            Optional<Contest> existingOpt = findExisting(external);

            if (existingOpt.isPresent()) {
                Contest existing = existingOpt.get();
                if (hasChanged(existing, external)) {
                    ExternalContestMapper.updateEntity(existing, external, clock);
                    contestRepository.save(existing);
                    updated++;
                    log.debug("Updated contest: platform={}, id={}",
                            external.platform(), external.providerContestId());
                } else {
                    skipped++;
                }
            } else {
                Contest entity = ExternalContestMapper.toNewEntity(external, clock);
                contestRepository.save(entity);
                saved++;
                log.debug("Saved new contest: platform={}, title='{}'",
                        external.platform(), external.title());
            }
        }

        log.info("Persistence complete: saved={}, updated={}, skipped={}", saved, updated, skipped);
        return new PersistResult(saved, updated, skipped);
    }

    /**
     * Compares the existing entity with the incoming external data to determine
     * if any core fields have drifted, warranting a database update.
     */
    private boolean hasChanged(Contest existing, ExternalContest external) {
        if (!existing.getTitle().equals(external.title())) return true;
        if (!existing.getStartTime().equals(external.startTime())) return true;
        if (!existing.getEndTime().equals(external.endTime())) return true;
        if (existing.getDurationMinutes() != external.durationMinutes()) return true;
        if (!existing.getContestUrl().equals(external.contestUrl())) return true;
        
        return false;
    }

    /**
     * Finds an existing contest using the composite lookup strategy.
     * Prefers providerContestId when available; falls back to contestUrl.
     */
    private Optional<Contest> findExisting(ExternalContest external) {
        if (external.providerContestId() != null && !external.providerContestId().isBlank()) {
            return contestRepository.findByPlatformAndProviderContestId(
                    external.platform(), external.providerContestId());
        }
        return contestRepository.findByPlatformAndContestUrl(
                external.platform(), external.contestUrl());
    }
}
