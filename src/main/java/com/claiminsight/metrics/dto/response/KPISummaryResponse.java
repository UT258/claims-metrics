package com.claiminsight.metrics.dto.response;

import com.claiminsight.metrics.entity.ClaimKPI;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Aggregated KPI summary for a claim or portfolio")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KPISummaryResponse {

    @Schema(description = "Claim ID (null if portfolio-level summary)")
    private String claimId;

    @Schema(description = "Metric being summarised", example = "TAT")
    private ClaimKPI.MetricName metricName;

    @Schema(description = "Average value across the period", example = "14.5")
    private BigDecimal average;

    @Schema(description = "Minimum value in the period", example = "3.0")
    private BigDecimal min;

    @Schema(description = "Maximum value in the period", example = "45.0")
    private BigDecimal max;

    @Schema(description = "Total count of records included", example = "120")
    private Long count;

    @Schema(description = "Sum of all values (useful for frequency/loss ratio)", example = "1740.0")
    private BigDecimal sum;

    @Schema(description = "Unit of the metric", example = "days")
    private String unit;
}
