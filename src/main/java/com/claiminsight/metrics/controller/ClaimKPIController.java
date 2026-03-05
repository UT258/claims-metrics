package com.claiminsight.metrics.controller;

import com.claiminsight.metrics.dto.request.ClaimKPIRequest;
import com.claiminsight.metrics.dto.request.ComputeKPIRequest;
import com.claiminsight.metrics.dto.response.ApiResponse;
import com.claiminsight.metrics.dto.response.ClaimKPIResponse;
import com.claiminsight.metrics.dto.response.KPISummaryResponse;
import com.claiminsight.metrics.entity.ClaimKPI;
import com.claiminsight.metrics.service.ClaimKPIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/kpi")
@RequiredArgsConstructor
@Tag(name = "Claims KPI Metrics", description = "Compute, store and query claim KPI metrics: TAT, Cycle Time, Severity, Frequency, Loss Ratio, Settlement Time")
public class ClaimKPIController {

    private final ClaimKPIService claimKPIService;

    // ─── CRUD ──────────────────────────────────────────────────────────────

    @Operation(summary = "Create a KPI record manually",
               description = "Use this to manually record a single KPI value for a claim. Use /compute to auto-calculate all KPIs at once.")
    @PostMapping
    public ResponseEntity<ApiResponse<ClaimKPIResponse>> createKPI(@Valid @RequestBody ClaimKPIRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(claimKPIService.createKPI(request), "KPI created successfully"));
    }

    @Operation(summary = "Get all KPI records")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> getAllKPIs() {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.getAllKPIs(), "KPIs fetched successfully"));
    }

    @Operation(summary = "Get KPI record by ID")
    @GetMapping("/{kpiId}")
    public ResponseEntity<ApiResponse<ClaimKPIResponse>> getKPIById(@PathVariable Long kpiId) {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.getKPIById(kpiId), "KPI fetched successfully"));
    }

    @Operation(summary = "Update a KPI record")
    @PutMapping("/{kpiId}")
    public ResponseEntity<ApiResponse<ClaimKPIResponse>> updateKPI(
            @PathVariable Long kpiId, @Valid @RequestBody ClaimKPIRequest request) {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.updateKPI(kpiId, request), "KPI updated successfully"));
    }

    @Operation(summary = "Delete a KPI record")
    @DeleteMapping("/{kpiId}")
    public ResponseEntity<Void> deleteKPI(@PathVariable Long kpiId) {
        claimKPIService.deleteKPI(kpiId);
        return ResponseEntity.noContent().build();  // ✅ Returns 204 No Content (RESTful standard)
    }

    // ─── QUERIES ───────────────────────────────────────────────────────────

    @Operation(summary = "Get all KPIs for a specific claim")
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> getByClaimId(@PathVariable String claimId) {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.getKPIsByClaimId(claimId), "KPIs fetched"));
    }

    @Operation(summary = "Get all KPIs by metric name (e.g. TAT, LOSS_RATIO)")
    @GetMapping("/metric/{metricName}")
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> getByMetric(
            @PathVariable ClaimKPI.MetricName metricName) {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.getKPIsByMetricName(metricName), "KPIs fetched"));
    }

    @Operation(summary = "Get a specific metric for a specific claim")
    @GetMapping("/claim/{claimId}/metric/{metricName}")
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> getByClaimAndMetric(
            @PathVariable String claimId,
            @PathVariable ClaimKPI.MetricName metricName) {
        return ResponseEntity.ok(ApiResponse.success(
                claimKPIService.getKPIsByClaimAndMetric(claimId, metricName), "KPIs fetched"));
    }

    @Operation(summary = "Get KPIs within a date range",
               description = "Returns all KPIs where metricDate is between from and to (inclusive). Format: yyyy-MM-dd")
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> getByDateRange(
            @Parameter(description = "Start date", example = "2024-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date", example = "2024-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.getKPIsByDateRange(from, to), "KPIs fetched"));
    }

    @Operation(summary = "Get KPIs filtered by line of business")
    @GetMapping("/lob/{lineOfBusiness}")
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> getByLob(@PathVariable String lineOfBusiness) {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.getKPIsByLineOfBusiness(lineOfBusiness), "KPIs fetched"));
    }

    @Operation(summary = "Get KPIs filtered by region")
    @GetMapping("/region/{region}")
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> getByRegion(@PathVariable String region) {
        return ResponseEntity.ok(ApiResponse.success(claimKPIService.getKPIsByRegion(region), "KPIs fetched"));
    }

    // ─── SUMMARY / AGGREGATION ─────────────────────────────────────────────

    @Operation(summary = "Get portfolio-level KPI summary for a metric and date range",
               description = "Returns avg, min, max, sum, count for the chosen metric across all claims in the date range.")
    @GetMapping("/summary/metric/{metricName}")
    public ResponseEntity<ApiResponse<KPISummaryResponse>> getSummaryByMetric(
            @PathVariable ClaimKPI.MetricName metricName,
            @Parameter(description = "Start date", example = "2024-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date", example = "2024-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(
                claimKPIService.getSummaryByMetric(metricName, from, to), "Summary fetched"));
    }

    @Operation(summary = "Get KPI summary for a single claim",
               description = "Returns avg, min, max, sum, count for a specific metric on a specific claim.")
    @GetMapping("/summary/claim/{claimId}/metric/{metricName}")
    public ResponseEntity<ApiResponse<KPISummaryResponse>> getSummaryForClaim(
            @PathVariable String claimId,
            @PathVariable ClaimKPI.MetricName metricName) {
        return ResponseEntity.ok(ApiResponse.success(
                claimKPIService.getSummaryForClaim(claimId, metricName), "Summary fetched"));
    }

    // ─── COMPUTE ───────────────────────────────────────────────────────────

    @Operation(
        summary = "Auto-compute and save all KPIs for a claim",
        description = """
            Provide raw claim data fields and this endpoint will automatically calculate
            and persist ALL of the following KPIs in one call:

            - **TAT** (Turnaround Time): Days from reported date to closed date
            - **CYCLE_TIME**: Days from open date to closed date
            - **SEVERITY**: Total incurred loss amount
            - **FREQUENCY**: Claims per 100 policies in force
            - **LOSS_RATIO**: (Incurred / Earned Premium) × 100
            - **SETTLEMENT_TIME**: Days from adjuster assignment to settlement
            - **REOPEN_RATE**: 1 if reopened, 0 if not
            - **DAYS_OPEN**: Days from open date to today

            Returns list of all KPI records created.
            """
    )
    @PostMapping("/compute")
    public ResponseEntity<ApiResponse<List<ClaimKPIResponse>>> computeAndSave(
            @Valid @RequestBody ComputeKPIRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(claimKPIService.computeAndSaveKPIs(request), "KPIs computed and saved successfully"));
    }
}
