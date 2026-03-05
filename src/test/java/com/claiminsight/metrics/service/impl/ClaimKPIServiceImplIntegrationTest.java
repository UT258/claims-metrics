package com.claiminsight.metrics.service.impl;

import com.claiminsight.metrics.dto.request.ClaimKPIRequest;
import com.claiminsight.metrics.dto.request.ComputeKPIRequest;
import com.claiminsight.metrics.dto.response.ClaimKPIResponse;
import com.claiminsight.metrics.entity.ClaimKPI;
import com.claiminsight.metrics.repository.ClaimKPIRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for ClaimKPIServiceImpl
 * Uses H2 in-memory database for testing
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Import(ClaimKPIServiceImpl.class)
@ActiveProfiles("test")
@DisplayName("ClaimKPI Service Integration Tests")
class ClaimKPIServiceImplIntegrationTest {

    @Autowired
    private ClaimKPIServiceImpl claimKPIService;

    @Autowired
    private ClaimKPIRepository claimKPIRepository;

    @BeforeEach
    void setUp() {
        claimKPIRepository.deleteAll();
    }

    // ─────────────────────────── CREATE & PERSISTENCE ────────────────────────────

    @Test
    @DisplayName("Should persist KPI to database and retrieve it")
    void testCreateAndRetrieveKPI() {
        ClaimKPIRequest request = ClaimKPIRequest.builder()
                .claimId("CLM-INT-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.25"))
                .metricDate(LocalDate.of(2024, 2, 1))
                .unit("days")
                .notes("Integration test KPI")
                .lineOfBusiness("AUTO")
                .region("WEST")
                .claimType("COLLISION")
                .build();

        ClaimKPIResponse created = claimKPIService.createKPI(request);
        assertNotNull(created.getKpiId());

        ClaimKPIResponse retrieved = claimKPIService.getKPIById(created.getKpiId());
        assertNotNull(retrieved);
        assertEquals("CLM-INT-001", retrieved.getClaimId());
        assertEquals(ClaimKPI.MetricName.TAT, retrieved.getMetricName());
        assertEquals(new BigDecimal("15.25"), retrieved.getMetricValue());
    }

    @Test
    @DisplayName("Should persist multiple KPIs and retrieve all")
    void testCreateMultipleAndGetAll() {
        for (int i = 0; i < 3; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-BATCH-" + i)
                    .metricName(ClaimKPI.MetricName.CYCLE_TIME)
                    .metricValue(new BigDecimal(10 + i))
                    .metricDate(LocalDate.now())
                    .unit("days")
                    .lineOfBusiness("AUTO")
                    .region("EAST")
                    .build();
            claimKPIService.createKPI(request);
        }

        List<ClaimKPIResponse> all = claimKPIService.getAllKPIs();
        assertEquals(3, all.size());
    }

    // ─────────────────────────── QUERY TESTS ───────────────────────────────

    @Test
    @DisplayName("Should retrieve KPIs by claim ID from database")
    void testQueryByClaimId() {
        // Create test data
        for (int i = 0; i < 2; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-QUERY-001")
                    .metricName(i == 0 ? ClaimKPI.MetricName.TAT : ClaimKPI.MetricName.SEVERITY)
                    .metricValue(new BigDecimal(20 + i))
                    .metricDate(LocalDate.now())
                    .unit("days")
                    .lineOfBusiness("AUTO")
                    .build();
            claimKPIService.createKPI(request);
        }

        // Query
        List<ClaimKPIResponse> results = claimKPIService.getKPIsByClaimId("CLM-QUERY-001");
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(r -> r.getClaimId().equals("CLM-QUERY-001")));
    }

    @Test
    @DisplayName("Should retrieve KPIs by metric name from database")
    void testQueryByMetricName() {
        for (int i = 0; i < 3; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-METRIC-" + i)
                    .metricName(ClaimKPI.MetricName.LOSS_RATIO)
                    .metricValue(new BigDecimal(50 + i))
                    .metricDate(LocalDate.now())
                    .unit("percent")
                    .lineOfBusiness("AUTO")
                    .build();
            claimKPIService.createKPI(request);
        }

        List<ClaimKPIResponse> results = claimKPIService.getKPIsByMetricName(ClaimKPI.MetricName.LOSS_RATIO);
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(r -> r.getMetricName() == ClaimKPI.MetricName.LOSS_RATIO));
    }

    @Test
    @DisplayName("Should retrieve KPIs by date range from database")
    void testQueryByDateRange() {
        LocalDate baseDate = LocalDate.of(2024, 2, 15);
        for (int i = 0; i < 3; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-DATE-" + i)
                    .metricName(ClaimKPI.MetricName.TAT)
                    .metricValue(new BigDecimal(10 + i))
                    .metricDate(baseDate.plusDays(i))
                    .unit("days")
                    .lineOfBusiness("AUTO")
                    .build();
            claimKPIService.createKPI(request);
        }

        LocalDate from = LocalDate.of(2024, 2, 14);
        LocalDate to = LocalDate.of(2024, 2, 18);
        List<ClaimKPIResponse> results = claimKPIService.getKPIsByDateRange(from, to);
        assertEquals(3, results.size());
    }

    @Test
    @DisplayName("Should retrieve KPIs by line of business from database")
    void testQueryByLineOfBusiness() {
        ClaimKPIRequest request1 = ClaimKPIRequest.builder()
                .claimId("CLM-LOB-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("12.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIService.createKPI(request1);

        ClaimKPIRequest request2 = ClaimKPIRequest.builder()
                .claimId("CLM-LOB-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("18.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("PROPERTY")
                .build();
        claimKPIService.createKPI(request2);

        List<ClaimKPIResponse> autoResults = claimKPIService.getKPIsByLineOfBusiness("AUTO");
        assertEquals(1, autoResults.size());
        assertEquals("AUTO", autoResults.get(0).getLineOfBusiness());

        List<ClaimKPIResponse> propResults = claimKPIService.getKPIsByLineOfBusiness("PROPERTY");
        assertEquals(1, propResults.size());
        assertEquals("PROPERTY", propResults.get(0).getLineOfBusiness());
    }

    @Test
    @DisplayName("Should retrieve KPIs by region from database")
    void testQueryByRegion() {
        for (int i = 0; i < 2; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-REGION-" + i)
                    .metricName(ClaimKPI.MetricName.TAT)
                    .metricValue(new BigDecimal(10 + i))
                    .metricDate(LocalDate.now())
                    .unit("days")
                    .lineOfBusiness("AUTO")
                    .region("NORTH")
                    .build();
            claimKPIService.createKPI(request);
        }

        List<ClaimKPIResponse> results = claimKPIService.getKPIsByRegion("NORTH");
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(r -> r.getRegion().equals("NORTH")));
    }

    // ─────────────────────────── UPDATE & DELETE ───────────────────────────

    @Test
    @DisplayName("Should update KPI in database")
    void testUpdateKPI() {
        ClaimKPIRequest request = ClaimKPIRequest.builder()
                .claimId("CLM-UPDATE-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("10.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();

        ClaimKPIResponse created = claimKPIService.createKPI(request);
        Long kpiId = created.getKpiId();

        ClaimKPIRequest updateRequest = ClaimKPIRequest.builder()
                .claimId("CLM-UPDATE-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.50"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();

        ClaimKPIResponse updated = claimKPIService.updateKPI(kpiId, updateRequest);
        assertEquals(new BigDecimal("15.50"), updated.getMetricValue());

        // Verify in database
        ClaimKPIResponse retrieved = claimKPIService.getKPIById(kpiId);
        assertEquals(new BigDecimal("15.50"), retrieved.getMetricValue());
    }

    @Test
    @DisplayName("Should delete KPI from database")
    void testDeleteKPI() {
        ClaimKPIRequest request = ClaimKPIRequest.builder()
                .claimId("CLM-DELETE-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("10.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();

        ClaimKPIResponse created = claimKPIService.createKPI(request);
        Long kpiId = created.getKpiId();

        claimKPIService.deleteKPI(kpiId);

        assertThrows(Exception.class, () -> claimKPIService.getKPIById(kpiId));
    }

    // ─────────────────────────── COMPUTE TESTS ─────────────────────────────

    @Test
    @DisplayName("Should compute and persist all KPIs to database")
    void testComputeAndSaveKPIs() {
        ComputeKPIRequest request = ComputeKPIRequest.builder()
                .claimId("CLM-COMPUTE-001")
                .reportedDate(LocalDate.of(2024, 1, 5))
                .openDate(LocalDate.of(2024, 1, 10))
                .closedDate(LocalDate.of(2024, 1, 25))
                .incurredAmount(new BigDecimal("5000.00"))
                .earnedPremium(new BigDecimal("3000.00"))
                .policiesInForce(500)
                .assignedDate(LocalDate.of(2024, 1, 12))
                .settledDate(LocalDate.of(2024, 1, 23))
                .reopened(false)
                .lineOfBusiness("AUTO")
                .region("SOUTH")
                .claimType("COLLISION")
                .build();

        List<ClaimKPIResponse> responses = claimKPIService.computeAndSaveKPIs(request);
        assertEquals(8, responses.size());

        // Verify all KPIs exist in database
        List<ClaimKPIResponse> retrieved = claimKPIService.getKPIsByClaimId("CLM-COMPUTE-001");
        assertEquals(8, retrieved.size());

        // Verify specific metrics
        assertTrue(retrieved.stream().anyMatch(r -> r.getMetricName() == ClaimKPI.MetricName.TAT));
        assertTrue(retrieved.stream().anyMatch(r -> r.getMetricName() == ClaimKPI.MetricName.CYCLE_TIME));
        assertTrue(retrieved.stream().anyMatch(r -> r.getMetricName() == ClaimKPI.MetricName.SEVERITY));
        assertTrue(retrieved.stream().anyMatch(r -> r.getMetricName() == ClaimKPI.MetricName.LOSS_RATIO));
    }

    // ─────────────────────────── AGGREGATION TESTS ──────────────────────────

    @Test
    @DisplayName("Should compute summary aggregations across database")
    void testGetSummaryByMetric() {
        for (int i = 0; i < 4; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-SUMMARY-" + i)
                    .metricName(ClaimKPI.MetricName.SEVERITY)
                    .metricValue(new BigDecimal(1000 + (i * 500)))
                    .metricDate(LocalDate.of(2024, 2, 15))
                    .unit("amount")
                    .lineOfBusiness("AUTO")
                    .build();
            claimKPIService.createKPI(request);
        }

        var summary = claimKPIService.getSummaryByMetric(
                ClaimKPI.MetricName.SEVERITY,
                LocalDate.of(2024, 2, 1),
                LocalDate.of(2024, 2, 28)
        );

        assertEquals(4L, summary.getCount());
        assertEquals(new BigDecimal("2250.00"), summary.getAverage()); // (1000+1500+2000+2500)/4
        assertTrue(summary.getMin().compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(summary.getMax().compareTo(summary.getMin()) >= 0);
    }

    @Test
    @DisplayName("Should compute summary for specific claim")
    void testGetSummaryForClaim() {
        for (int i = 0; i < 3; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-SPECIFIC-001")
                    .metricName(ClaimKPI.MetricName.TAT)
                    .metricValue(new BigDecimal(10 + (i * 5)))
                    .metricDate(LocalDate.now())
                    .unit("days")
                    .lineOfBusiness("AUTO")
                    .build();
            claimKPIService.createKPI(request);
        }

        var summary = claimKPIService.getSummaryForClaim(
                "CLM-SPECIFIC-001",
                ClaimKPI.MetricName.TAT
        );

        assertEquals("CLM-SPECIFIC-001", summary.getClaimId());
        assertEquals(3L, summary.getCount());
        assertEquals(new BigDecimal("15.00"), summary.getAverage()); // (10+15+20)/3
    }

    // ─────────────────────────── DATA CONSISTENCY ──────────────────────────

    @Test
    @DisplayName("Should maintain data consistency across operations")
    void testDataConsistency() {
        // Create multiple records
        for (int i = 1; i <= 5; i++) {
            ClaimKPIRequest request = ClaimKPIRequest.builder()
                    .claimId("CLM-CONSISTENCY-" + (i % 2 == 0 ? "A" : "B"))
                    .metricName(i % 2 == 0 ? ClaimKPI.MetricName.TAT : ClaimKPI.MetricName.SEVERITY)
                    .metricValue(new BigDecimal(100 * i))
                    .metricDate(LocalDate.now())
                    .unit("days")
                    .lineOfBusiness("AUTO")
                    .region("TEST")
                    .build();
            claimKPIService.createKPI(request);
        }

        assertEquals(5, claimKPIService.getAllKPIs().size());
        assertEquals(3, claimKPIService.getKPIsByClaimId("CLM-CONSISTENCY-A").size());
        assertEquals(2, claimKPIService.getKPIsByClaimId("CLM-CONSISTENCY-B").size());
        assertEquals(5, claimKPIService.getKPIsByRegion("TEST").size());
    }
}

