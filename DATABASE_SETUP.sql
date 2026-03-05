// MySQL Setup Script for Claims Metrics Service

// 1. CREATE DATABASE
CREATE DATABASE IF NOT EXISTS claiminsight_metrics CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

// 2. CREATE DATABASE USER (Optional, for security)
CREATE USER 'claiminsight_user'@'localhost' IDENTIFIED BY 'secure_password_123';
GRANT ALL PRIVILEGES ON claiminsight_metrics.* TO 'claiminsight_user'@'localhost';
FLUSH PRIVILEGES;

// 3. USE THE DATABASE
USE claiminsight_metrics;

// 4. CREATE CLAIM_KPI TABLE
CREATE TABLE claim_kpi (
    kpi_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    claim_id VARCHAR(50) NOT NULL,
    metric_name VARCHAR(50) NOT NULL,
    metric_value DECIMAL(18, 4) NOT NULL,
    metric_date DATE NOT NULL,
    unit VARCHAR(50),
    notes VARCHAR(500),
    line_of_business VARCHAR(50),
    region VARCHAR(50),
    claim_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    // Indexes for query performance
    INDEX idx_claim_id (claim_id),
    INDEX idx_metric_name (metric_name),
    INDEX idx_metric_date (metric_date),
    INDEX idx_lob (line_of_business),
    INDEX idx_region (region),
    INDEX idx_claim_type (claim_type),
    INDEX idx_metric_date_range (metric_date),

    // Composite index for common queries
    UNIQUE INDEX idx_claim_metric_date (claim_id, metric_name, metric_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

// 5. VERIFY TABLE CREATION
DESC claim_kpi;
SHOW INDEXES FROM claim_kpi;

// 6. TEST DATA INSERTION (Optional)
INSERT INTO claim_kpi (claim_id, metric_name, metric_value, metric_date, unit, notes, line_of_business, region, claim_type)
VALUES
    ('CLM-2024-001', 'TAT', 12.50, '2024-01-15', 'days', 'Turnaround time', 'AUTO', 'NORTH_EAST', 'COLLISION'),
    ('CLM-2024-001', 'SEVERITY', 5000.00, '2024-01-15', 'amount', 'Claim severity', 'AUTO', 'NORTH_EAST', 'COLLISION'),
    ('CLM-2024-002', 'TAT', 18.75, '2024-01-20', 'days', 'Turnaround time', 'PROPERTY', 'SOUTH_WEST', 'FIRE'),
    ('CLM-2024-002', 'LOSS_RATIO', 0.85, '2024-01-20', 'percent', 'Loss ratio', 'PROPERTY', 'SOUTH_WEST', 'FIRE');

// 7. VERIFY DATA
SELECT * FROM claim_kpi;
SELECT COUNT(*) as total_kpis FROM claim_kpi;

// 8. SAMPLE QUERIES FOR VALIDATION
// Get all KPIs for a specific claim
SELECT * FROM claim_kpi WHERE claim_id = 'CLM-2024-001';

// Get KPIs by metric name
SELECT * FROM claim_kpi WHERE metric_name = 'TAT';

// Get KPIs in a date range
SELECT * FROM claim_kpi WHERE metric_date BETWEEN '2024-01-01' AND '2024-01-31';

// Get statistics by metric
SELECT
    metric_name,
    COUNT(*) as count,
    AVG(metric_value) as average,
    MIN(metric_value) as minimum,
    MAX(metric_value) as maximum,
    SUM(metric_value) as total
FROM claim_kpi
GROUP BY metric_name;

// Get KPIs by line of business
SELECT
    line_of_business,
    COUNT(*) as count,
    AVG(metric_value) as avg_value
FROM claim_kpi
GROUP BY line_of_business;

// Get KPIs by region
SELECT
    region,
    metric_name,
    COUNT(*) as count
FROM claim_kpi
GROUP BY region, metric_name;

