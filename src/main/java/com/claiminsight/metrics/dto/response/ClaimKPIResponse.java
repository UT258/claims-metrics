package com.claiminsight.metrics.dto.response;

import com.claiminsight.metrics.entity.ClaimKPI;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "KPI metric record for a claim")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClaimKPIResponse {
    private Long kpiId;
    private String claimId;
    private ClaimKPI.MetricName metricName;
    private BigDecimal metricValue;
    private LocalDate metricDate;
    private String unit;
    private String notes;
    private String lineOfBusiness;
    private String region;
    private String claimType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
