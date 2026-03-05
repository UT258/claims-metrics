package com.claiminsight.metrics.repository;

import com.claiminsight.metrics.entity.ClaimKPI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ClaimKPIRepository extends JpaRepository<ClaimKPI, Long> {

    List<ClaimKPI> findByClaimId(String claimId);

    List<ClaimKPI> findByMetricName(ClaimKPI.MetricName metricName);

    List<ClaimKPI> findByClaimIdAndMetricName(String claimId, ClaimKPI.MetricName metricName);

    List<ClaimKPI> findByMetricDateBetween(LocalDate from, LocalDate to);

    List<ClaimKPI> findByMetricNameAndMetricDateBetween(ClaimKPI.MetricName metricName, LocalDate from, LocalDate to);

    List<ClaimKPI> findByLineOfBusiness(String lineOfBusiness);

    List<ClaimKPI> findByRegion(String region);

    List<ClaimKPI> findByClaimType(String claimType);

    // Average of a metric across all claims in a date range
    @Query("SELECT AVG(k.metricValue) FROM ClaimKPI k WHERE k.metricName = :metricName " +
           "AND k.metricDate BETWEEN :from AND :to")
    Double findAverageByMetricAndDateRange(
            @Param("metricName") ClaimKPI.MetricName metricName,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    // Average of a metric for one specific claim
    @Query("SELECT AVG(k.metricValue) FROM ClaimKPI k WHERE k.claimId = :claimId " +
           "AND k.metricName = :metricName")
    Double findAverageByClaimIdAndMetric(
            @Param("claimId") String claimId,
            @Param("metricName") ClaimKPI.MetricName metricName);

    // All KPIs grouped by metric for a claim
    @Query("SELECT k FROM ClaimKPI k WHERE k.claimId = :claimId ORDER BY k.metricName, k.metricDate DESC")
    List<ClaimKPI> findAllKPIsForClaim(@Param("claimId") String claimId);

    // Line of business + metric filter
    @Query("SELECT k FROM ClaimKPI k WHERE k.lineOfBusiness = :lob AND k.metricName = :metricName")
    List<ClaimKPI> findByLobAndMetric(
            @Param("lob") String lineOfBusiness,
            @Param("metricName") ClaimKPI.MetricName metricName);
}
