package com.claiminsight.metrics.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Request to compute KPIs from raw claim data fields")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ComputeKPIRequest {

    @Schema(description = "Claim ID", example = "CLM-2024-001")
    @NotBlank(message = "Claim ID is required")
    private String claimId;

    @Schema(description = "Date claim was reported", example = "2024-01-10")
    @NotNull(message = "Reported date is required")
    private LocalDate reportedDate;

    @Schema(description = "Date claim was closed (null if still open)", example = "2024-01-22")
    private LocalDate closedDate;

    @Schema(description = "Date claim was opened", example = "2024-01-10")
    @NotNull(message = "Open date is required")
    private LocalDate openDate;

    @Schema(description = "Date claim was assigned to adjuster", example = "2024-01-11")
    private LocalDate assignedDate;

    @Schema(description = "Date claim was settled", example = "2024-01-21")
    private LocalDate settledDate;

    @Schema(description = "Total incurred loss amount", example = "15000.00")
    @NotNull(message = "Incurred amount is required")
    private BigDecimal incurredAmount;

    @Schema(description = "Earned premium for this policy period", example = "1200.00")
    @NotNull(message = "Earned premium is required")
    private BigDecimal earnedPremium;

    @Schema(description = "Number of policies in force during period", example = "500")
    private Integer policiesInForce;

    @Schema(description = "Was this claim reopened?", example = "false")
    @Builder.Default
    private Boolean reopened = false;

    @Schema(description = "Line of business", example = "PERSONAL_AUTO")
    private String lineOfBusiness;

    @Schema(description = "Region", example = "NORTH_EAST")
    private String region;

    @Schema(description = "Claim type", example = "AUTO_COLLISION")
    private String claimType;
}
