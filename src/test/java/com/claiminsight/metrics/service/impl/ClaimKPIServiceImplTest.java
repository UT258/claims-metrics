package com.claiminsight.metrics.service.impl;

import com.claiminsight.metrics.dto.request.ClaimKPIRequest;
import com.claiminsight.metrics.dto.request.ComputeKPIRequest;
import com.claiminsight.metrics.dto.response.ClaimKPIResponse;
import com.claiminsight.metrics.dto.response.KPISummaryResponse;
import com.claiminsight.metrics.entity.ClaimKPI;
import com.claiminsight.metrics.exception.ResourceNotFoundException;
import com.claiminsight.metrics.repository.ClaimKPIRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ClaimKPIServiceImpl
 * Tests service logic with mocked repository
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ClaimKPI Service Unit Tests")
class ClaimKPIServiceImplTest {

    @Mock
    private ClaimKPIRepository claimKPIRepository;

    @InjectMocks
    private ClaimKPIServiceImpl claimKPIService;

    private ClaimKPI testKPI;
    private ClaimKPIRequest testRequest;
    private ComputeKPIRequest computeRequest;

    @BeforeEach
    void setUp() {
        // Initialize test data
        testKPI = ClaimKPI.builder()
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

        computeRequest = ComputeKPIRequest.builder()
                .claimId("CLM-2024-002")
                .reportedDate(LocalDate.of(2024, 1, 1))
                .openDate(LocalDate.of(2024, 1, 5))
                .closedDate(LocalDate.of(2024, 1, 20))
                .incurredAmount(new BigDecimal("5000.00"))
                .earnedPremium(new BigDecimal("3000.00"))
                .policiesInForce(500)
                .lineOfBusiness("AUTO")
                .region("SOUTH_WEST")
                .claimType("LIABILITY")
                .build();
    }

    // ─────────────────────────── CREATE TESTS ──────────────────────────────

    @Test
    @DisplayName("Should create KPI successfully")
    void testCreateKPI() {
        when(claimKPIRepository.save(any(ClaimKPI.class))).thenReturn(testKPI);

        ClaimKPIResponse response = claimKPIService.createKPI(testRequest);

        assertNotNull(response);
        assertEquals("CLM-2024-001", response.getClaimId());
        assertEquals(ClaimKPI.MetricName.TAT, response.getMetricName());
        assertEquals(new BigDecimal("12.50"), response.getMetricValue());
        verify(claimKPIRepository, times(1)).save(any(ClaimKPI.class));
    }

    // ─────────────────────────── READ TESTS ───────────────────────────────

    @Test
    @DisplayName("Should retrieve KPI by ID successfully")
    void testGetKPIById_Success() {
        when(claimKPIRepository.findById(1L)).thenReturn(Optional.of(testKPI));

        ClaimKPIResponse response = claimKPIService.getKPIById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getKpiId());
        assertEquals("CLM-2024-001", response.getClaimId());
        verify(claimKPIRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when KPI not found by ID")
    void testGetKPIById_NotFound() {
        when(claimKPIRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> claimKPIService.getKPIById(999L));
        verify(claimKPIRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should retrieve all KPIs successfully")
    void testGetAllKPIs() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        when(claimKPIRepository.findAll()).thenReturn(kpiList);

        List<ClaimKPIResponse> responses = claimKPIService.getAllKPIs();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("CLM-2024-001", responses.get(0).getClaimId());
        verify(claimKPIRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no KPIs exist")
    void testGetAllKPIs_Empty() {
        when(claimKPIRepository.findAll()).thenReturn(new ArrayList<>());

        List<ClaimKPIResponse> responses = claimKPIService.getAllKPIs();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(claimKPIRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should retrieve KPIs by claim ID")
    void testGetKPIsByClaimId() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        when(claimKPIRepository.findByClaimId("CLM-2024-001")).thenReturn(kpiList);

        List<ClaimKPIResponse> responses = claimKPIService.getKPIsByClaimId("CLM-2024-001");

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("CLM-2024-001", responses.get(0).getClaimId());
        verify(claimKPIRepository, times(1)).findByClaimId("CLM-2024-001");
    }

    @Test
    @DisplayName("Should retrieve KPIs by metric name")
    void testGetKPIsByMetricName() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        when(claimKPIRepository.findByMetricName(ClaimKPI.MetricName.TAT)).thenReturn(kpiList);

        List<ClaimKPIResponse> responses = claimKPIService.getKPIsByMetricName(ClaimKPI.MetricName.TAT);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(ClaimKPI.MetricName.TAT, responses.get(0).getMetricName());
        verify(claimKPIRepository, times(1)).findByMetricName(ClaimKPI.MetricName.TAT);
    }

    @Test
    @DisplayName("Should retrieve KPIs by claim and metric")
    void testGetKPIsByClaimAndMetric() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        when(claimKPIRepository.findByClaimIdAndMetricName("CLM-2024-001", ClaimKPI.MetricName.TAT))
                .thenReturn(kpiList);

        List<ClaimKPIResponse> responses = claimKPIService.getKPIsByClaimAndMetric(
                "CLM-2024-001", ClaimKPI.MetricName.TAT);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(claimKPIRepository, times(1))
                .findByClaimIdAndMetricName("CLM-2024-001", ClaimKPI.MetricName.TAT);
    }

    @Test
    @DisplayName("Should retrieve KPIs by date range")
    void testGetKPIsByDateRange() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 1, 31);
        when(claimKPIRepository.findByMetricDateBetween(from, to)).thenReturn(kpiList);

        List<ClaimKPIResponse> responses = claimKPIService.getKPIsByDateRange(from, to);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(claimKPIRepository, times(1)).findByMetricDateBetween(from, to);
    }

    @Test
    @DisplayName("Should throw exception when 'from' date is after 'to' date")
    void testGetKPIsByDateRange_InvalidDates() {
        LocalDate from = LocalDate.of(2024, 1, 31);
        LocalDate to = LocalDate.of(2024, 1, 1);

        assertThrows(IllegalArgumentException.class,
                () -> claimKPIService.getKPIsByDateRange(from, to));
    }

    @Test
    @DisplayName("Should retrieve KPIs by line of business")
    void testGetKPIsByLineOfBusiness() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        when(claimKPIRepository.findByLineOfBusiness("AUTO")).thenReturn(kpiList);

        List<ClaimKPIResponse> responses = claimKPIService.getKPIsByLineOfBusiness("AUTO");

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(claimKPIRepository, times(1)).findByLineOfBusiness("AUTO");
    }

    @Test
    @DisplayName("Should retrieve KPIs by region")
    void testGetKPIsByRegion() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        when(claimKPIRepository.findByRegion("NORTH_EAST")).thenReturn(kpiList);

        List<ClaimKPIResponse> responses = claimKPIService.getKPIsByRegion("NORTH_EAST");

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(claimKPIRepository, times(1)).findByRegion("NORTH_EAST");
    }

    // ─────────────────────────── UPDATE TESTS ──────────────────────────────

    @Test
    @DisplayName("Should update KPI successfully")
    void testUpdateKPI() {
        when(claimKPIRepository.findById(1L)).thenReturn(Optional.of(testKPI));
        when(claimKPIRepository.save(any(ClaimKPI.class))).thenReturn(testKPI);

        ClaimKPIResponse response = claimKPIService.updateKPI(1L, testRequest);

        assertNotNull(response);
        assertEquals("CLM-2024-001", response.getClaimId());
        verify(claimKPIRepository, times(1)).findById(1L);
        verify(claimKPIRepository, times(1)).save(any(ClaimKPI.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent KPI")
    void testUpdateKPI_NotFound() {
        when(claimKPIRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> claimKPIService.updateKPI(999L, testRequest));
        verify(claimKPIRepository, times(1)).findById(999L);
        verify(claimKPIRepository, never()).save(any());
    }

    // ─────────────────────────── DELETE TESTS ──────────────────────────────

    @Test
    @DisplayName("Should delete KPI successfully")
    void testDeleteKPI() {
        when(claimKPIRepository.findById(1L)).thenReturn(Optional.of(testKPI));

        claimKPIService.deleteKPI(1L);

        verify(claimKPIRepository, times(1)).findById(1L);
        verify(claimKPIRepository, times(1)).delete(testKPI);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent KPI")
    void testDeleteKPI_NotFound() {
        when(claimKPIRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> claimKPIService.deleteKPI(999L));
        verify(claimKPIRepository, times(1)).findById(999L);
        verify(claimKPIRepository, never()).delete(any());
    }

    // ─────────────────────────── COMPUTE TESTS ─────────────────────────────

    @Test
    @DisplayName("Should compute and save all KPIs successfully")
    void testComputeAndSaveKPIs() {
        when(claimKPIRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<ClaimKPI> kpis = invocation.getArgument(0);
            return kpis;
        });

        List<ClaimKPIResponse> responses = claimKPIService.computeAndSaveKPIs(computeRequest);

        assertNotNull(responses);
        assertEquals(8, responses.size()); // TAT, CYCLE_TIME, SEVERITY, FREQUENCY, LOSS_RATIO, SETTLEMENT_TIME, REOPEN_RATE, DAYS_OPEN

        // Verify TAT metric
        ClaimKPIResponse tatMetric = responses.stream()
                .filter(r -> r.getMetricName() == ClaimKPI.MetricName.TAT)
                .findFirst()
                .orElse(null);
        assertNotNull(tatMetric);
        assertEquals(new BigDecimal("19"), tatMetric.getMetricValue());

        verify(claimKPIRepository, times(1)).saveAll(anyList());
    }

    // ─────────────────────────── AGGREGATION TESTS ──────────────────────────

    @Test
    @DisplayName("Should get summary by metric successfully")
    void testGetSummaryByMetric() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 1, 31);

        when(claimKPIRepository.findByMetricNameAndMetricDateBetween(ClaimKPI.MetricName.TAT, from, to))
                .thenReturn(kpiList);

        KPISummaryResponse summary = claimKPIService.getSummaryByMetric(ClaimKPI.MetricName.TAT, from, to);

        assertNotNull(summary);
        assertEquals(ClaimKPI.MetricName.TAT, summary.getMetricName());
        assertEquals(1L, summary.getCount());
        assertEquals(new BigDecimal("12.50"), summary.getAverage());
        verify(claimKPIRepository, times(1))
                .findByMetricNameAndMetricDateBetween(ClaimKPI.MetricName.TAT, from, to);
    }

    @Test
    @DisplayName("Should get summary by metric with empty results")
    void testGetSummaryByMetric_Empty() {
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 1, 31);

        when(claimKPIRepository.findByMetricNameAndMetricDateBetween(ClaimKPI.MetricName.TAT, from, to))
                .thenReturn(new ArrayList<>());

        KPISummaryResponse summary = claimKPIService.getSummaryByMetric(ClaimKPI.MetricName.TAT, from, to);

        assertNotNull(summary);
        assertEquals(0L, summary.getCount());
        assertEquals(BigDecimal.ZERO, summary.getAverage());
        verify(claimKPIRepository, times(1))
                .findByMetricNameAndMetricDateBetween(ClaimKPI.MetricName.TAT, from, to);
    }

    @Test
    @DisplayName("Should get summary for claim successfully")
    void testGetSummaryForClaim() {
        List<ClaimKPI> kpiList = List.of(testKPI);
        when(claimKPIRepository.findByClaimIdAndMetricName("CLM-2024-001", ClaimKPI.MetricName.TAT))
                .thenReturn(kpiList);

        KPISummaryResponse summary = claimKPIService.getSummaryForClaim("CLM-2024-001", ClaimKPI.MetricName.TAT);

        assertNotNull(summary);
        assertEquals("CLM-2024-001", summary.getClaimId());
        assertEquals(1L, summary.getCount());
        verify(claimKPIRepository, times(1))
                .findByClaimIdAndMetricName("CLM-2024-001", ClaimKPI.MetricName.TAT);
    }
}

