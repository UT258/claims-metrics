package com.claiminsight.metrics.service.impl;

import com.claiminsight.metrics.dto.request.ClaimKPIRequest;
import com.claiminsight.metrics.dto.request.ComputeKPIRequest;
import com.claiminsight.metrics.dto.response.ClaimKPIResponse;
import com.claiminsight.metrics.dto.response.KPISummaryResponse;
import com.claiminsight.metrics.entity.ClaimKPI;
import com.claiminsight.metrics.exception.ResourceNotFoundException;
import com.claiminsight.metrics.repository.ClaimKPIRepository;
import com.claiminsight.metrics.service.ClaimKPIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing Claim KPI (Key Performance Indicators) metrics.
 *
 * This service handles:
 * - CRUD operations (Create, Read, Update, Delete) for KPI records
 * - Complex queries (by claim, metric, date range, region, line of business)
 * - KPI computation from raw claim data
 * - Statistical aggregations (average, min, max, sum)
 *
 * All database operations are delegated to {@link ClaimKPIRepository}.
 *
 * @author Claims Metrics Team
 * @version 1.0.0
 * @see ClaimKPIService
 * @see ClaimKPIRepository
 */
@Service
@RequiredArgsConstructor
public class ClaimKPIServiceImpl implements ClaimKPIService {

    private final ClaimKPIRepository claimKPIRepository;

    // ─── CRUD ──────────────────────────────────────────────────────────────

    /**
     * Creates a new KPI record from the provided request data.
     *
     * Persists the KPI to the database and returns the created record with ID.
     *
     * @param request the request containing KPI details (claim ID, metric name, value, date, etc.)
     * @return the created KPI response with auto-generated ID and timestamps
     * @throws IllegalArgumentException if required fields are missing or invalid
     */
    @Override
    public ClaimKPIResponse createKPI(ClaimKPIRequest request) {
        ClaimKPI kpi = ClaimKPI.builder()
                .claimId(request.getClaimId())
                .metricName(request.getMetricName())
                .metricValue(request.getMetricValue())
                .metricDate(request.getMetricDate())
                .unit(request.getUnit())
                .notes(request.getNotes())
                .lineOfBusiness(request.getLineOfBusiness())
                .region(request.getRegion())
                .claimType(request.getClaimType())
                .build();
        return mapToResponse(claimKPIRepository.save(kpi));
    }

    /**
     * Retrieves a KPI record by its ID.
     *
     * @param kpiId the ID of the KPI to retrieve
     * @return the KPI response
     * @throws ResourceNotFoundException if no KPI with the given ID exists
     */
    @Override
    public ClaimKPIResponse getKPIById(Long kpiId) {
        ClaimKPI kpi = claimKPIRepository.findById(kpiId)
                .orElseThrow(() -> new ResourceNotFoundException("KPI not found with id: " + kpiId));
        return mapToResponse(kpi);
    }

    /**
     * Retrieves all KPI records from the database.
     *
     * @return list of all KPI responses (empty list if no KPIs exist)
     */
    @Override
    public List<ClaimKPIResponse> getAllKPIs() {
        return claimKPIRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Updates an existing KPI record with new values from the request.
     *
     * Only the provided non-null fields will be updated.
     * Required fields (metricValue, metricDate) must always be provided.
     * Optional fields (unit, notes, lineOfBusiness, region, claimType) are only updated if provided.
     *
     * @param kpiId the ID of the KPI to update
     * @param request the update request containing new values
     * @return the updated KPI response
     * @throws ResourceNotFoundException if the KPI with given ID does not exist
     */
    @Override
    public ClaimKPIResponse updateKPI(Long kpiId, ClaimKPIRequest request) {
        ClaimKPI kpi = claimKPIRepository.findById(kpiId)
                .orElseThrow(() -> new ResourceNotFoundException("KPI not found with id: " + kpiId));

        // Always update required fields
        kpi.setMetricValue(request.getMetricValue());
        kpi.setMetricDate(request.getMetricDate());

        // Only update optional fields if they are provided (non-null)
        // This prevents accidentally clearing existing values with null
        if (request.getUnit() != null) {
            kpi.setUnit(request.getUnit());
        }
        if (request.getNotes() != null) {
            kpi.setNotes(request.getNotes());
        }
        if (request.getLineOfBusiness() != null) {
            kpi.setLineOfBusiness(request.getLineOfBusiness());
        }
        if (request.getRegion() != null) {
            kpi.setRegion(request.getRegion());
        }
        if (request.getClaimType() != null) {
            kpi.setClaimType(request.getClaimType());
        }

        return mapToResponse(claimKPIRepository.save(kpi));
    }

    /**
     * Deletes a KPI record by ID.
     *
     * @param kpiId the ID of the KPI to delete
     * @throws ResourceNotFoundException if the KPI with given ID does not exist
     */
    @Override
    public void deleteKPI(Long kpiId) {
        ClaimKPI kpi = claimKPIRepository.findById(kpiId)
                .orElseThrow(() -> new ResourceNotFoundException("KPI not found with id: " + kpiId));
        claimKPIRepository.delete(kpi);
    }

    // ─── QUERIES ───────────────────────────────────────────────────────────

    @Override
    public List<ClaimKPIResponse> getKPIsByClaimId(String claimId) {
        return claimKPIRepository.findByClaimId(claimId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ClaimKPIResponse> getKPIsByMetricName(ClaimKPI.MetricName metricName) {
        return claimKPIRepository.findByMetricName(metricName)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ClaimKPIResponse> getKPIsByClaimAndMetric(String claimId, ClaimKPI.MetricName metricName) {
        return claimKPIRepository.findByClaimIdAndMetricName(claimId, metricName)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ClaimKPIResponse> getKPIsByDateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' date must be before 'to' date");
        }
        return claimKPIRepository.findByMetricDateBetween(from, to)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ClaimKPIResponse> getKPIsByLineOfBusiness(String lineOfBusiness) {
        return claimKPIRepository.findByLineOfBusiness(lineOfBusiness)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ClaimKPIResponse> getKPIsByRegion(String region) {
        return claimKPIRepository.findByRegion(region)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── AGGREGATION ───────────────────────────────────────────────────────

    @Override
    public KPISummaryResponse getSummaryByMetric(ClaimKPI.MetricName metricName, LocalDate from, LocalDate to) {
        List<ClaimKPI> records = claimKPIRepository.findByMetricNameAndMetricDateBetween(metricName, from, to);
        return buildSummary(null, metricName, records);
    }

    @Override
    public KPISummaryResponse getSummaryForClaim(String claimId, ClaimKPI.MetricName metricName) {
        List<ClaimKPI> records = claimKPIRepository.findByClaimIdAndMetricName(claimId, metricName);
        return buildSummary(claimId, metricName, records);
    }

    // ─── COMPUTE & SAVE ────────────────────────────────────────────────────

    @Override
    public List<ClaimKPIResponse> computeAndSaveKPIs(ComputeKPIRequest request) {
        List<ClaimKPI> kpis = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 1. TAT — Turnaround Time: reportedDate to closedDate (or today if still open)
        LocalDate tatEnd = request.getClosedDate() != null ? request.getClosedDate() : today;
        long tat = ChronoUnit.DAYS.between(request.getReportedDate(), tatEnd);
        kpis.add(buildKPI(request, ClaimKPI.MetricName.TAT, BigDecimal.valueOf(tat), "days",
                "Days from reported date to close date"));

        // 2. CYCLE TIME — openDate to closedDate (or today)
        LocalDate cycleEnd = request.getClosedDate() != null ? request.getClosedDate() : today;
        long cycleTime = ChronoUnit.DAYS.between(request.getOpenDate(), cycleEnd);
        kpis.add(buildKPI(request, ClaimKPI.MetricName.CYCLE_TIME, BigDecimal.valueOf(cycleTime), "days",
                "Days from open to close"));

        // 3. SEVERITY — total incurred loss amount
        kpis.add(buildKPI(request, ClaimKPI.MetricName.SEVERITY, request.getIncurredAmount(), "amount",
                "Total incurred loss amount"));

        // 4. FREQUENCY — claims per 100 policies (if policiesInForce provided)
        if (request.getPoliciesInForce() != null && request.getPoliciesInForce() > 0) {
            BigDecimal frequency = BigDecimal.valueOf(100.0 / request.getPoliciesInForce())
                    .setScale(4, RoundingMode.HALF_UP);
            kpis.add(buildKPI(request, ClaimKPI.MetricName.FREQUENCY, frequency, "claims per 100 policies",
                    "Frequency = 1 claim / policies in force * 100"));
        }

        // 5. LOSS RATIO — (incurred / earned premium) * 100
        if (request.getEarnedPremium() != null && request.getEarnedPremium().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal lossRatio = request.getIncurredAmount()
                    .divide(request.getEarnedPremium(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
            kpis.add(buildKPI(request, ClaimKPI.MetricName.LOSS_RATIO, lossRatio, "percent",
                    "Loss Ratio = (Incurred / Earned Premium) * 100"));
        }

        // 6. SETTLEMENT TIME — assignedDate to settledDate
        if (request.getAssignedDate() != null && request.getSettledDate() != null) {
            long settlementTime = ChronoUnit.DAYS.between(request.getAssignedDate(), request.getSettledDate());
            kpis.add(buildKPI(request, ClaimKPI.MetricName.SETTLEMENT_TIME, BigDecimal.valueOf(settlementTime), "days",
                    "Days from adjuster assignment to settlement"));
        }

        // 7. REOPEN RATE — 1 if reopened, 0 if not
        BigDecimal reopenRate = Boolean.TRUE.equals(request.getReopened()) ? BigDecimal.ONE : BigDecimal.ZERO;
        kpis.add(buildKPI(request, ClaimKPI.MetricName.REOPEN_RATE, reopenRate, "binary",
                "1 = reopened, 0 = not reopened"));

        // 8. DAYS OPEN — how many days the claim has been open as of today
        long daysOpen = ChronoUnit.DAYS.between(request.getOpenDate(), today);
        kpis.add(buildKPI(request, ClaimKPI.MetricName.DAYS_OPEN, BigDecimal.valueOf(daysOpen), "days",
                "Days from open date to today"));

        List<ClaimKPI> saved = claimKPIRepository.saveAll(kpis);
        return saved.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── HELPERS ───────────────────────────────────────────────────────────

    private ClaimKPI buildKPI(ComputeKPIRequest req, ClaimKPI.MetricName metric,
                               BigDecimal value, String unit, String notes) {
        return ClaimKPI.builder()
                .claimId(req.getClaimId())
                .metricName(metric)
                .metricValue(value)
                .metricDate(LocalDate.now())
                .unit(unit)
                .notes(notes)
                .lineOfBusiness(req.getLineOfBusiness())
                .region(req.getRegion())
                .claimType(req.getClaimType())
                .build();
    }

    private KPISummaryResponse buildSummary(String claimId, ClaimKPI.MetricName metricName,
                                             List<ClaimKPI> records) {
        if (records.isEmpty()) {
            return KPISummaryResponse.builder()
                    .claimId(claimId)
                    .metricName(metricName)
                    .count(0L)
                    .average(BigDecimal.ZERO)
                    .min(BigDecimal.ZERO)
                    .max(BigDecimal.ZERO)
                    .sum(BigDecimal.ZERO)
                    .build();
        }

        BigDecimal sum = records.stream()
                .map(ClaimKPI::getMetricValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal min = records.stream()
                .map(ClaimKPI::getMetricValue)
                .min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

        BigDecimal max = records.stream()
                .map(ClaimKPI::getMetricValue)
                .max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

        BigDecimal average = sum.divide(BigDecimal.valueOf(records.size()), 2, RoundingMode.HALF_UP);

        return KPISummaryResponse.builder()
                .claimId(claimId)
                .metricName(metricName)
                .count((long) records.size())
                .sum(sum)
                .min(min)
                .max(max)
                .average(average)
                .unit(records.get(0).getUnit())
                .build();
    }

    private ClaimKPIResponse mapToResponse(ClaimKPI kpi) {
        return ClaimKPIResponse.builder()
                .kpiId(kpi.getKpiId())
                .claimId(kpi.getClaimId())
                .metricName(kpi.getMetricName())
                .metricValue(kpi.getMetricValue())
                .metricDate(kpi.getMetricDate())
                .unit(kpi.getUnit())
                .notes(kpi.getNotes())
                .lineOfBusiness(kpi.getLineOfBusiness())
                .region(kpi.getRegion())
                .claimType(kpi.getClaimType())
                .createdAt(kpi.getCreatedAt())
                .updatedAt(kpi.getUpdatedAt())
                .build();
    }
}
