package com.claiminsight.metrics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim_kpi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClaimKPI {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long kpiId;

    @Column(nullable = false)
    private String claimId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetricName metricName;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal metricValue;

    @Column(nullable = false)
    private LocalDate metricDate;

    private String unit;          // days / amount / ratio / count
    private String notes;
    private String lineOfBusiness;
    private String region;
    private String claimType;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum MetricName {
        // Turnaround Time: how many days from report to close
        TAT,

        // Cycle Time: days from open to resolution
        CYCLE_TIME,

        // Claim Severity: total incurred loss amount
        SEVERITY,

        // Frequency: number of claims per policy period
        FREQUENCY,

        // Loss Ratio: (losses / earned premium) * 100
        LOSS_RATIO,

        // Settlement Time: days from assignment to settlement
        SETTLEMENT_TIME,

        // Re-open Rate: 1 = reopened, 0 = not
        REOPEN_RATE,

        // Days open so far (for aging)
        DAYS_OPEN
    }
}
