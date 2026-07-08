package com.cph.mapper;

import com.cph.dto.request.ContestRequest;
import com.cph.dto.response.ContestResponse;
import com.cph.entity.Contest;

/**
 * Stateless mapper converting between {@link Contest} entities and DTOs.
 *
 * <p>Centralising conversions here ensures that a field added to the entity
 * only requires a single mapping update, rather than scattered inline code
 * across services and controllers.
 *
 * <p><b>Why a plain class instead of MapStruct?</b> With a single entity
 * containing fewer than ten fields, a hand-written mapper is simpler and
 * avoids adding an annotation-processor dependency. Migrate to MapStruct
 * when the entity count or field count justifies it.
 */
public final class ContestMapper {

    private ContestMapper() {
        // Static utility — not instantiable
    }

    /**
     * Converts a validated {@link ContestRequest} into a new {@link Contest} entity.
     *
     * @param request the inbound DTO
     * @return a detached entity ready for persistence
     */
    public static Contest toEntity(ContestRequest request) {
        return Contest.builder()
                .title(request.getTitle())
                .platform(request.getPlatform())
                .contestUrl(request.getContestUrl())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .durationMinutes(request.getDurationMinutes())
                .status(request.getStatus())
                .build();
    }

    /**
     * Converts a persisted {@link Contest} entity into a {@link ContestResponse} DTO.
     *
     * @param entity the persisted entity
     * @return an immutable response DTO safe for serialisation
     */
    public static ContestResponse toResponse(Contest entity) {
        return new ContestResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getPlatform(),
                entity.getContestUrl(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getDurationMinutes(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Applies the fields from an update request onto an existing entity.
     *
     * <p>The entity's ID and audit timestamps remain untouched;
     * {@code @LastModifiedDate} handles the update timestamp automatically.
     *
     * @param entity  the managed entity to update
     * @param request the inbound update DTO
     */
    public static void updateEntity(Contest entity, ContestRequest request) {
        entity.setTitle(request.getTitle());
        entity.setPlatform(request.getPlatform());
        entity.setContestUrl(request.getContestUrl());
        entity.setStartTime(request.getStartTime());
        entity.setEndTime(request.getEndTime());
        entity.setDurationMinutes(request.getDurationMinutes());
        entity.setStatus(request.getStatus());
    }
}
