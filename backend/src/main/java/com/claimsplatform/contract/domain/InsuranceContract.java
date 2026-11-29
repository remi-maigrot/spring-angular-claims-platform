package com.claimsplatform.contract.domain;

import com.claimsplatform.user.domain.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "insurance_contract")
public class InsuranceContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contract_number", nullable = false, unique = true)
    private String contractNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "holder_id")
    private AppUser holder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractType type;

    @Column(name = "insured_object", nullable = false)
    private String insuredObject;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "terminated_on")
    private LocalDate terminatedOn;

    @Column(name = "coverage_ceiling", nullable = false)
    private BigDecimal coverageCeiling;

    @Column(nullable = false)
    private BigDecimal deductible;

    protected InsuranceContract() {}

    public InsuranceContract(
            String contractNumber,
            AppUser holder,
            ContractType type,
            String insuredObject,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal coverageCeiling,
            BigDecimal deductible) {
        this.contractNumber = contractNumber;
        this.holder = holder;
        this.type = type;
        this.insuredObject = insuredObject;
        this.startDate = startDate;
        this.endDate = endDate;
        this.coverageCeiling = coverageCeiling;
        this.deductible = deductible;
    }

    public void terminate(LocalDate effectiveDate) {
        this.terminatedOn = effectiveDate;
    }

    public ContractStatus statusOn(LocalDate date) {
        if (isTerminatedOn(date)) {
            return ContractStatus.TERMINATED;
        }
        if (date.isBefore(startDate)) {
            return ContractStatus.NOT_STARTED;
        }
        return date.isAfter(endDate) ? ContractStatus.EXPIRED : ContractStatus.ACTIVE;
    }

    public boolean isTerminatedOn(LocalDate date) {
        return terminatedOn != null && !terminatedOn.isAfter(date);
    }

    /** Last covered day: a scheduled termination shortens the coverage period. */
    public LocalDate coverageEnd() {
        return terminatedOn != null && terminatedOn.isBefore(endDate) ? terminatedOn : endDate;
    }

    public boolean covers(LocalDate incidentDate) {
        return !incidentDate.isBefore(startDate) && !incidentDate.isAfter(coverageEnd());
    }

    public boolean isHeldBy(long userId) {
        return holder.getId() == userId;
    }

    public Long getId() {
        return id;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public AppUser getHolder() {
        return holder;
    }

    public ContractType getType() {
        return type;
    }

    public String getInsuredObject() {
        return insuredObject;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getTerminatedOn() {
        return terminatedOn;
    }

    public BigDecimal getCoverageCeiling() {
        return coverageCeiling;
    }

    public BigDecimal getDeductible() {
        return deductible;
    }
}
