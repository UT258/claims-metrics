package com.claiminsight.metrics.controller;

import com.claiminsight.metrics.dto.request.ClaimKPIRequest;
import com.claiminsight.metrics.dto.response.ApiResponse;
import com.claiminsight.metrics.dto.response.ClaimKPIResponse;
import com.claiminsight.metrics.entity.ClaimKPI;
import com.claiminsight.metrics.service.ClaimKPIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for ClaimKPIController
 * Tests REST endpoint behavior with mocked service
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ClaimKPI Controller Tests")
class ClaimKPIControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClaimKPIService claimKPIService;

    private ClaimKPIResponse testResponse;
    private ClaimKPIRequest testRequest;

    @BeforeEach
    void setUp() {
        testResponse = ClaimKPIResponse.builder()
                .kpiId(1L)
                .claimId("CLM-2024-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("12.50"))
                .metricDate(LocalDate.of(2024, 1, 15))
                .unit("days")
                .notes("Test KPI")
                .lineOfBusiness("AUTO")
                .region("NORTH_EAST")
                .claimType("COLLISION")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testRequest = ClaimKPIRequest.builder()
                .claimId("CLM-2024-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("12.50"))
                .metricDate(LocalDate.of(2024, 1, 15))
                .unit("days")
                .notes("Test KPI")
                .lineOfBusiness("AUTO")
                .region("NORTH_EAST")
                .claimType("COLLISION")
                .build();
    }

    // ─────────────────────────── POST (CREATE) ────────────────────────────

    @Test
    @DisplayName("Should create KPI and return 201 Created")
    void testCreateKPI_Success() throws Exception {
        when(claimKPIService.createKPI(any(ClaimKPIRequest.class))).thenReturn(testResponse);

        mockMvc.perform(post("/api/kpi")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.kpiId").value(1))
                .andExpect(jsonPath("$.data.claimId").value("CLM-2024-001"))
                .andExpect(jsonPath("$.data.metricName").value("TAT"));

        verify(claimKPIService, times(1)).createKPI(any(ClaimKPIRequest.class));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when claimId is missing")
    void testCreateKPI_MissingClaimId() throws Exception {
        ClaimKPIRequest invalidRequest = ClaimKPIRequest.builder()
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("12.50"))
                .metricDate(LocalDate.now())
                .build();

        mockMvc.perform(post("/api/kpi")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(claimKPIService, never()).createKPI(any());
    }

    // ─────────────────────────── GET (RETRIEVE) ────────────────────────────

    @Test
    @DisplayName("Should retrieve all KPIs and return 200 OK")
    void testGetAllKPIs_Success() throws Exception {
        List<ClaimKPIResponse> responses = List.of(testResponse);
        when(claimKPIService.getAllKPIs()).thenReturn(responses);

        mockMvc.perform(get("/api/kpi")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].claimId").value("CLM-2024-001"));

        verify(claimKPIService, times(1)).getAllKPIs();
    }

    @Test
    @DisplayName("Should retrieve KPI by ID and return 200 OK")
    void testGetKPIById_Success() throws Exception {
        when(claimKPIService.getKPIById(1L)).thenReturn(testResponse);

        mockMvc.perform(get("/api/kpi/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.kpiId").value(1))
                .andExpect(jsonPath("$.data.claimId").value("CLM-2024-001"));

        verify(claimKPIService, times(1)).getKPIById(1L);
    }

    @Test
    @DisplayName("Should return 404 when KPI not found by ID")
    void testGetKPIById_NotFound() throws Exception {
        when(claimKPIService.getKPIById(999L))
                .thenThrow(new com.claiminsight.metrics.exception.ResourceNotFoundException("KPI not found"));

        mockMvc.perform(get("/api/kpi/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(claimKPIService, times(1)).getKPIById(999L);
    }

    @Test
    @DisplayName("Should retrieve KPIs by claim ID and return 200 OK")
    void testGetKPIsByClaimId_Success() throws Exception {
        List<ClaimKPIResponse> responses = List.of(testResponse);
        when(claimKPIService.getKPIsByClaimId("CLM-2024-001")).thenReturn(responses);

        mockMvc.perform(get("/api/kpi/by-claim/CLM-2024-001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1));

        verify(claimKPIService, times(1)).getKPIsByClaimId("CLM-2024-001");
    }

    @Test
    @DisplayName("Should retrieve KPIs by metric name and return 200 OK")
    void testGetKPIsByMetricName_Success() throws Exception {
        List<ClaimKPIResponse> responses = List.of(testResponse);
        when(claimKPIService.getKPIsByMetricName(ClaimKPI.MetricName.TAT)).thenReturn(responses);

        mockMvc.perform(get("/api/kpi/by-metric/TAT")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1));

        verify(claimKPIService, times(1)).getKPIsByMetricName(ClaimKPI.MetricName.TAT);
    }

    @Test
    @DisplayName("Should retrieve KPIs by line of business and return 200 OK")
    void testGetKPIsByLineOfBusiness_Success() throws Exception {
        List<ClaimKPIResponse> responses = List.of(testResponse);
        when(claimKPIService.getKPIsByLineOfBusiness("AUTO")).thenReturn(responses);

        mockMvc.perform(get("/api/kpi/by-lob/AUTO")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1));

        verify(claimKPIService, times(1)).getKPIsByLineOfBusiness("AUTO");
    }

    @Test
    @DisplayName("Should retrieve KPIs by region and return 200 OK")
    void testGetKPIsByRegion_Success() throws Exception {
        List<ClaimKPIResponse> responses = List.of(testResponse);
        when(claimKPIService.getKPIsByRegion("NORTH_EAST")).thenReturn(responses);

        mockMvc.perform(get("/api/kpi/by-region/NORTH_EAST")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1));

        verify(claimKPIService, times(1)).getKPIsByRegion("NORTH_EAST");
    }

    // ─────────────────────────── PUT (UPDATE) ──────────────────────────────

    @Test
    @DisplayName("Should update KPI and return 200 OK")
    void testUpdateKPI_Success() throws Exception {
        when(claimKPIService.updateKPI(eq(1L), any(ClaimKPIRequest.class))).thenReturn(testResponse);

        mockMvc.perform(put("/api/kpi/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.kpiId").value(1));

        verify(claimKPIService, times(1)).updateKPI(eq(1L), any(ClaimKPIRequest.class));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent KPI")
    void testUpdateKPI_NotFound() throws Exception {
        when(claimKPIService.updateKPI(eq(999L), any(ClaimKPIRequest.class)))
                .thenThrow(new com.claiminsight.metrics.exception.ResourceNotFoundException("KPI not found"));

        mockMvc.perform(put("/api/kpi/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isNotFound());

        verify(claimKPIService, times(1)).updateKPI(eq(999L), any(ClaimKPIRequest.class));
    }

    // ─────────────────────────── DELETE ────────────────────────────────────

    @Test
    @DisplayName("Should delete KPI and return 204 No Content")
    void testDeleteKPI_Success() throws Exception {
        doNothing().when(claimKPIService).deleteKPI(1L);

        mockMvc.perform(delete("/api/kpi/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(claimKPIService, times(1)).deleteKPI(1L);
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent KPI")
    void testDeleteKPI_NotFound() throws Exception {
        doThrow(new com.claiminsight.metrics.exception.ResourceNotFoundException("KPI not found"))
                .when(claimKPIService).deleteKPI(999L);

        mockMvc.perform(delete("/api/kpi/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(claimKPIService, times(1)).deleteKPI(999L);
    }

    // ─────────────────────────── SWAGGER ENDPOINT ──────────────────────────

    @Test
    @DisplayName("Should return Swagger UI at /swagger-ui.html")
    void testSwaggerUI() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return API docs at /api-docs")
    void testApiDocs() throws Exception {
        mockMvc.perform(get("/api-docs")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}

