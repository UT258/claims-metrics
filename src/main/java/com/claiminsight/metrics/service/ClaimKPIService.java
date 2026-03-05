package com.claiminsight.metrics.service;

import com.claiminsight.metrics.dto.request.ClaimKPIRequest;
import com.claiminsight.metrics.dto.request.ComputeKPIRequest;
import com.claiminsight.metrics.dto.response.ClaimKPIResponse;
import com.claiminsight.metrics.dto.response.KPISummaryResponse;
import com.claiminsight.metrics.entity.ClaimKPI;

import java.time.LocalDate;
import java.util.List;

public interface ClaimKPIService {

    // CRUD
    ClaimKPIResponse createKPI(ClaimKPIRequest request);
    ClaimKPIResponse getKPIById(Long kpiId);
    List<ClaimKPIResponse> getAllKPIs();
    ClaimKPIResponse updateKPI(Long kpiId, ClaimKPIRequest request);
    void deleteKPI(Long kpiId);

    // Query
    List<ClaimKPIResponse> getKPIsByClaimId(String claimId);
    List<ClaimKPIResponse> getKPIsByMetricName(ClaimKPI.MetricName metricName);
    List<ClaimKPIResponse> getKPIsByClaimAndMetric(String claimId, ClaimKPI.MetricName metricName);
    List<ClaimKPIResponse> getKPIsByDateRange(LocalDate from, LocalDate to);
    List<ClaimKPIResponse> getKPIsByLineOfBusiness(String lineOfBusiness);
    List<ClaimKPIResponse> getKPIsByRegion(String region);

    // Aggregation / Summary
    KPISummaryResponse getSummaryByMetric(ClaimKPI.MetricName metricName, LocalDate from, LocalDate to);
    KPISummaryResponse getSummaryForClaim(String claimId, ClaimKPI.MetricName metricName);

    // Auto-compute all KPIs from raw claim data and save them
    List<ClaimKPIResponse> computeAndSaveKPIs(ComputeKPIRequest request);
}
