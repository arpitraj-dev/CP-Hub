package com.cph.service;

import com.cph.dto.request.ContestFilterRequest;
import com.cph.dto.request.ContestRequest;
import com.cph.dto.response.ContestResponse;
import com.cph.entity.Contest;
import com.cph.exception.ContestNotFoundException;
import com.cph.exception.DuplicateContestException;
import com.cph.repository.ContestRepository;
import com.cph.service.impl.ContestServiceImpl;
import com.cph.util.ContestTestFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ContestServiceImpl} using JUnit 5 and Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ContestServiceImplTest {

    @Mock
    private ContestRepository contestRepository;

    @InjectMocks
    private ContestServiceImpl contestService;

    @Test
    void createContest_Success() {
        ContestRequest request = ContestTestFactory.validRequest();
        Contest entity = ContestTestFactory.sampleEntity(1L);

        when(contestRepository.existsByContestUrl(request.getContestUrl())).thenReturn(false);
        when(contestRepository.save(any(Contest.class))).thenReturn(entity);

        ContestResponse response = contestService.createContest(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(request.getTitle(), response.getTitle());
        verify(contestRepository, times(1)).save(any(Contest.class));
    }

    @Test
    void createContest_DuplicateUrl_ThrowsException() {
        ContestRequest request = ContestTestFactory.validRequest();

        when(contestRepository.existsByContestUrl(request.getContestUrl())).thenReturn(true);

        assertThrows(DuplicateContestException.class, () -> contestService.createContest(request));
        verify(contestRepository, never()).save(any(Contest.class));
    }

    @Test
    void getContestById_Success() {
        Contest entity = ContestTestFactory.sampleEntity(1L);
        when(contestRepository.findById(1L)).thenReturn(Optional.of(entity));

        ContestResponse response = contestService.getContestById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getContestById_NotFound_ThrowsException() {
        when(contestRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ContestNotFoundException.class, () -> contestService.getContestById(1L));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getAllContests_Success() {
        ContestFilterRequest filter = ContestTestFactory.defaultFilter();
        Contest entity = ContestTestFactory.sampleEntity(1L);
        Page<Contest> page = new PageImpl<>(List.of(entity));

        when(contestRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<ContestResponse> result = contestService.getAllContests(filter);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().getId());
    }

    @Test
    void updateContest_Success() {
        ContestRequest request = ContestTestFactory.validRequest();
        Contest existing = ContestTestFactory.sampleEntity(1L);

        when(contestRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(contestRepository.save(any(Contest.class))).thenReturn(existing);

        ContestResponse response = contestService.updateContest(1L, request);

        assertNotNull(response);
        verify(contestRepository, times(1)).save(existing);
    }

    @Test
    void deleteContest_Success() {
        Contest existing = ContestTestFactory.sampleEntity(1L);
        when(contestRepository.findById(1L)).thenReturn(Optional.of(existing));
        doNothing().when(contestRepository).delete(existing);

        assertDoesNotThrow(() -> contestService.deleteContest(1L));
        verify(contestRepository, times(1)).delete(existing);
    }
}
