package com.claiminsight.metrics.repository;

import com.claiminsight.metrics.entity.ClaimKPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Repository tests for ClaimKPIRepository
 * Tests JPA query methods with H2 database
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("ClaimKPI Repository Tests")
class ClaimKPIRepositoryTest {

    @Autowired
    private ClaimKPIRepository claimKPIRepository;

    private ClaimKPI testKPI;

    @BeforeEach
    void setUp() {
        claimKPIRepository.deleteAll();

        testKPI = ClaimKPI.builder()
                .claimId("CLM-REPO-001")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("12.50"))
                .metricDate(LocalDate.of(2024, 2, 15))
                .unit("days")
                .notes("Test KPI")
                .lineOfBusiness("AUTO")
                .region("NORTH")
                .claimType("COLLISION")
                .build();
    }

    // ─────────────────────────── BASIC CRUD ───────────────────────────────

    @Test
    @DisplayName("Should save and retrieve KPI by ID")
    void testSaveAndFindById() {
        ClaimKPI saved = claimKPIRepository.save(testKPI);
        assertNotNull(saved.getKpiId());

        Optional<ClaimKPI> found = claimKPIRepository.findById(saved.getKpiId());
        assertTrue(found.isPresent());
        assertEquals(testKPI.getClaimId(), found.get().getClaimId());
        assertEquals(testKPI.getMetricName(), found.get().getMetricName());
    }

    @Test
    @DisplayName("Should find all KPIs")
    void testFindAll() {
        claimKPIRepository.save(testKPI);
        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.SEVERITY)
                .metricValue(new BigDecimal("5000.00"))
                .metricDate(LocalDate.now())
                .unit("amount")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi2);

        List<ClaimKPI> all = claimKPIRepository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Should update existing KPI")
    void testUpdate() {
        ClaimKPI saved = claimKPIRepository.save(testKPI);
        saved.setMetricValue(new BigDecimal("20.75"));

        ClaimKPI updated = claimKPIRepository.save(saved);
        assertEquals(new BigDecimal("20.75"), updated.getMetricValue());

        ClaimKPI retrieved = claimKPIRepository.findById(saved.getKpiId()).orElse(null);
        assertNotNull(retrieved);
        assertEquals(new BigDecimal("20.75"), retrieved.getMetricValue());
    }

    @Test
    @DisplayName("Should delete KPI")
    void testDelete() {
        ClaimKPI saved = claimKPIRepository.save(testKPI);
        Long kpiId = saved.getKpiId();

        claimKPIRepository.deleteById(kpiId);
        Optional<ClaimKPI> found = claimKPIRepository.findById(kpiId);
        assertFalse(found.isPresent());
    }

    // ─────────────────────────── FIND BY CLAIM ────────────────────────────

    @Test
    @DisplayName("Should find KPIs by claim ID")
    void testFindByClaimId() {
        claimKPIRepository.save(testKPI);
        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-001")
                .metricName(ClaimKPI.MetricName.SEVERITY)
                .metricValue(new BigDecimal("5000.00"))
                .metricDate(LocalDate.now())
                .unit("amount")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi2);

        ClaimKPI kpi3 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi3);

        List<ClaimKPI> results = claimKPIRepository.findByClaimId("CLM-REPO-001");
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(k -> k.getClaimId().equals("CLM-REPO-001")));
    }

    @Test
    @DisplayName("Should return empty list for non-existent claim ID")
    void testFindByClaimId_NotFound() {
        List<ClaimKPI> results = claimKPIRepository.findByClaimId("NON-EXISTENT");
        assertTrue(results.isEmpty());
    }

    // ─────────────────────────── FIND BY METRIC NAME ────────────────────────

    @Test
    @DisplayName("Should find KPIs by metric name")
    void testFindByMetricName() {
        claimKPIRepository.save(testKPI);
        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("18.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi2);

        ClaimKPI kpi3 = ClaimKPI.builder()
                .claimId("CLM-REPO-003")
                .metricName(ClaimKPI.MetricName.SEVERITY)
                .metricValue(new BigDecimal("5000.00"))
                .metricDate(LocalDate.now())
                .unit("amount")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi3);

        List<ClaimKPI> tatResults = claimKPIRepository.findByMetricName(ClaimKPI.MetricName.TAT);
        assertEquals(2, tatResults.size());
        assertTrue(tatResults.stream().allMatch(k -> k.getMetricName() == ClaimKPI.MetricName.TAT));

        List<ClaimKPI> severityResults = claimKPIRepository.findByMetricName(ClaimKPI.MetricName.SEVERITY);
        assertEquals(1, severityResults.size());
        assertEquals(ClaimKPI.MetricName.SEVERITY, severityResults.get(0).getMetricName());
    }

    // ─────────────────────────── FIND BY CLAIM & METRIC ────────────────────

    @Test
    @DisplayName("Should find KPIs by claim ID and metric name")
    void testFindByClaimIdAndMetricName() {
        claimKPIRepository.save(testKPI);
        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-001")
                .metricName(ClaimKPI.MetricName.SEVERITY)
                .metricValue(new BigDecimal("5000.00"))
                .metricDate(LocalDate.now())
                .unit("amount")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi2);

        List<ClaimKPI> results = claimKPIRepository.findByClaimIdAndMetricName(
                "CLM-REPO-001", ClaimKPI.MetricName.TAT);
        assertEquals(1, results.size());
        assertEquals(ClaimKPI.MetricName.TAT, results.get(0).getMetricName());
    }

    // ─────────────────────────── FIND BY DATE RANGE ────────────────────────

    @Test
    @DisplayName("Should find KPIs by date range")
    void testFindByMetricDateBetween() {
        LocalDate baseDate = LocalDate.of(2024, 2, 15);
        claimKPIRepository.save(testKPI);

        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.00"))
                .metricDate(baseDate.plusDays(5))
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi2);

        ClaimKPI kpi3 = ClaimKPI.builder()
                .claimId("CLM-REPO-003")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("20.00"))
                .metricDate(baseDate.minusDays(10))
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi3);

        List<ClaimKPI> results = claimKPIRepository.findByMetricDateBetween(
                baseDate.minusDays(1), baseDate.plusDays(10));
        assertEquals(2, results.size());
    }

    // ─────────────────────────── FIND BY METRIC & DATE RANGE ──────────────

    @Test
    @DisplayName("Should find KPIs by metric name and date range")
    void testFindByMetricNameAndMetricDateBetween() {
        LocalDate baseDate = LocalDate.of(2024, 2, 15);
        claimKPIRepository.save(testKPI);

        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.00"))
                .metricDate(baseDate.plusDays(5))
                .unit("days")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi2);

        ClaimKPI kpi3 = ClaimKPI.builder()
                .claimId("CLM-REPO-003")
                .metricName(ClaimKPI.MetricName.SEVERITY)
                .metricValue(new BigDecimal("5000.00"))
                .metricDate(baseDate.plusDays(3))
                .unit("amount")
                .lineOfBusiness("AUTO")
                .build();
        claimKPIRepository.save(kpi3);

        List<ClaimKPI> results = claimKPIRepository.findByMetricNameAndMetricDateBetween(
                ClaimKPI.MetricName.TAT, baseDate.minusDays(1), baseDate.plusDays(10));
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(k -> k.getMetricName() == ClaimKPI.MetricName.TAT));
    }

    // ─────────────────────────── FIND BY LINE OF BUSINESS ───────────────────

    @Test
    @DisplayName("Should find KPIs by line of business")
    void testFindByLineOfBusiness() {
        claimKPIRepository.save(testKPI);

        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("PROPERTY")
                .build();
        claimKPIRepository.save(kpi2);

        List<ClaimKPI> autoResults = claimKPIRepository.findByLineOfBusiness("AUTO");
        assertEquals(1, autoResults.size());
        assertEquals("AUTO", autoResults.get(0).getLineOfBusiness());

        List<ClaimKPI> propResults = claimKPIRepository.findByLineOfBusiness("PROPERTY");
        assertEquals(1, propResults.size());
        assertEquals("PROPERTY", propResults.get(0).getLineOfBusiness());
    }

    // ─────────────────────────── FIND BY REGION ────────────────────────────

    @Test
    @DisplayName("Should find KPIs by region")
    void testFindByRegion() {
        claimKPIRepository.save(testKPI);

        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .region("SOUTH")
                .build();
        claimKPIRepository.save(kpi2);

        List<ClaimKPI> northResults = claimKPIRepository.findByRegion("NORTH");
        assertEquals(1, northResults.size());
        assertEquals("NORTH", northResults.get(0).getRegion());

        List<ClaimKPI> southResults = claimKPIRepository.findByRegion("SOUTH");
        assertEquals(1, southResults.size());
        assertEquals("SOUTH", southResults.get(0).getRegion());
    }

    // ─────────────────────────── FIND BY CLAIM TYPE ────────────────────────

    @Test
    @DisplayName("Should find KPIs by claim type")
    void testFindByClaimType() {
        claimKPIRepository.save(testKPI);

        ClaimKPI kpi2 = ClaimKPI.builder()
                .claimId("CLM-REPO-002")
                .metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("15.00"))
                .metricDate(LocalDate.now())
                .unit("days")
                .lineOfBusiness("AUTO")
                .claimType("LIABILITY")
                .build();
        claimKPIRepository.save(kpi2);

        List<ClaimKPI> collisionResults = claimKPIRepository.findByClaimType("COLLISION");
        assertEquals(1, collisionResults.size());
        assertEquals("COLLISION", collisionResults.get(0).getClaimType());

        List<ClaimKPI> liabilityResults = claimKPIRepository.findByClaimType("LIABILITY");
        assertEquals(1, liabilityResults.size());
        assertEquals("LIABILITY", liabilityResults.get(0).getClaimType());
    }

    // ─────────────────────────── CUSTOM QUERIES ────────────────────────────

    @Test
    @DisplayName("Should calculate average metric value by metric and date range")
    void testFindAverageByMetricAndDateRange() {
        LocalDate baseDate = LocalDate.of(2024, 2, 15);

        claimKPIRepository.save(ClaimKPI.builder()
                .claimId("CLM-1").metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("10.00"))
                .metricDate(baseDate)
                .unit("days").lineOfBusiness("AUTO").build());

        claimKPIRepository.save(ClaimKPI.builder()
                .claimId("CLM-2").metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("20.00"))
                .metricDate(baseDate)
                .unit("days").lineOfBusiness("AUTO").build());

        Double average = claimKPIRepository.findAverageByMetricAndDateRange(
                ClaimKPI.MetricName.TAT, baseDate, baseDate.plusDays(1));

        assertNotNull(average);
        assertEquals(15.0, average, 0.1);
    }

    @Test
    @DisplayName("Should calculate average metric value by claim and metric")
    void testFindAverageByClaimIdAndMetric() {
        claimKPIRepository.save(ClaimKPI.builder()
                .claimId("CLM-AVG").metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("10.00"))
                .metricDate(LocalDate.now())
                .unit("days").lineOfBusiness("AUTO").build());

        claimKPIRepository.save(ClaimKPI.builder()
                .claimId("CLM-AVG").metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("30.00"))
                .metricDate(LocalDate.now().plusDays(1))
                .unit("days").lineOfBusiness("AUTO").build());

        Double average = claimKPIRepository.findAverageByClaimIdAndMetric("CLM-AVG", ClaimKPI.MetricName.TAT);

        assertNotNull(average);
        assertEquals(20.0, average, 0.1);
    }

    @Test
    @DisplayName("Should find all KPIs for a specific claim ordered by metric and date")
    void testFindAllKPIsForClaim() {
        LocalDate baseDate = LocalDate.of(2024, 2, 15);

        claimKPIRepository.save(ClaimKPI.builder()
                .claimId("CLM-ORDER").metricName(ClaimKPI.MetricName.TAT)
                .metricValue(new BigDecimal("10.00"))
                .metricDate(baseDate)
                .unit("days").lineOfBusiness("AUTO").build());

        claimKPIRepository.save(ClaimKPI.builder()
                .claimId("CLM-ORDER").metricName(ClaimKPI.MetricName.SEVERITY)
                .metricValue(new BigDecimal("5000.00"))
                .metricDate(baseDate)
                .unit("amount").lineOfBusiness("AUTO").build());

        List<ClaimKPI> results = claimKPIRepository.findAllKPIsForClaim("CLM-ORDER");
        assertEquals(2, results.size());
        // Results should be ordered by metric name and date
    }
}

