package com.cph.controller;

import com.cph.dto.request.ContestRequest;
import com.cph.entity.Contest;
import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;
import com.cph.repository.ContestRepository;
import com.cph.util.ContestTestFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link ContestController} running against in-memory H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ContestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContestRepository contestRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        contestRepository.deleteAll();
    }

    @Test
    void createContest_Success() throws Exception {
        ContestRequest request = ContestTestFactory.validRequest();

        mockMvc.perform(post("/api/v1/contests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.title", is(request.getTitle())))
                .andExpect(jsonPath("$.data.platform", is(request.getPlatform().name())));
    }

    @Test
    void createContest_DuplicateUrl_Conflict() throws Exception {
        ContestRequest request = ContestTestFactory.validRequest();

        // Seed one manually first
        Contest existing = Contest.builder()
                .title("Another Title")
                .platform(Platform.LEETCODE)
                .contestUrl(request.getContestUrl()) // Same URL
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .durationMinutes(120)
                .status(ContestStatus.UPCOMING)
                .build();
        contestRepository.save(existing);

        mockMvc.perform(post("/api/v1/contests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", containsString("already exists")));
    }

    @Test
    void getContestById_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/contests/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", containsString("Contest not found")));
    }

    @Test
    void getAllContests_FilterAndPagination() throws Exception {
        // Seed some data
        Contest upcoming = Contest.builder()
                .title("CF Upcoming")
                .platform(Platform.CODEFORCES)
                .contestUrl("https://codeforces.com/upcoming")
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .durationMinutes(120)
                .status(ContestStatus.UPCOMING)
                .build();

        Contest finished = Contest.builder()
                .title("LC Finished")
                .platform(Platform.LEETCODE)
                .contestUrl("https://leetcode.com/finished")
                .startTime(LocalDateTime.now().minusDays(1))
                .endTime(LocalDateTime.now().minusDays(1).plusHours(2))
                .durationMinutes(120)
                .status(ContestStatus.FINISHED)
                .build();

        contestRepository.save(upcoming);
        contestRepository.save(finished);

        // Fetch all filter by platform=CODEFORCES
        mockMvc.perform(get("/api/v1/contests")
                        .param("platform", "CODEFORCES")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].title", is("CF Upcoming")));
    }

    @Test
    void deleteContest_Success() throws Exception {
        Contest contest = Contest.builder()
                .title("To Delete")
                .platform(Platform.CODEFORCES)
                .contestUrl("https://codeforces.com/delete")
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .durationMinutes(120)
                .status(ContestStatus.UPCOMING)
                .build();
        Contest saved = contestRepository.save(contest);

        mockMvc.perform(delete("/api/v1/contests/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", containsString("deleted successfully")));

        assertFalse(contestRepository.existsById(saved.getId()));
    }
}
