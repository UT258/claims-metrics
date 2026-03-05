package com.claiminsight.metrics.dto.request;

import com.claiminsight.metrics.entity.ClaimKPI;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Request to create or record a KPI metric for a claim")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClaimKPIRequest {

    @Schema(description = "Claim ID", example = "CLM-2024-001")
    @NotBlank(message = "Claim ID is required")
    private String claimId;

    @Schema(description = "KPI metric name", example = "TAT")
    @NotNull(message = "Metric name is required")
    private ClaimKPI.MetricName metricName;

    @Schema(description = "Value of the metric", example = "12.50")
    @NotNull(message = "Metric value is required")
    private BigDecimal metricValue;

    @Schema(description = "Date this metric applies to", example = "2024-01-15")
    @NotNull(message = "Metric date is required")
    private LocalDate metricDate;

    @Schema(description = "Unit of measurement", example = "days")
    private String unit;

    @Schema(description = "Additional notes", example = "Calculated from report date to close date")
    private String notes;

    @Schema(description = "Line of business", example = "PERSONAL_AUTO")
    private String lineOfBusiness;

    @Schema(description = "Region", example = "NORTH_EAST")
    private String region;

    @Schema(description = "Claim type", example = "AUTO_COLLISION")
    private String claimType;
}
